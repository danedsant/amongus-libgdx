package uneg.danedsant.amongus.network;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.esotericsoftware.kryonet.Server;

public class GameServer {
    public Server server;
    private String roomCode;
    private DatagramSocket discoSocket;
    private boolean running = false;
    private Map<Integer, String> players = new java.util.LinkedHashMap<>();
    private Map<Integer, String> playerColors = new java.util.HashMap<>();
    private boolean isMeetingActive = false; // manejar estado de la reunion
    private Map<Integer, Integer> currentVotes = new java.util.HashMap<>(); // guardar el voto de cada jugador en la reunión
    private Map<Integer, Boolean> playerDeadStatus = new java.util.HashMap<>(); // Guardar el estado de vida de cada jugador
    private Map<Integer, String> playerRoles = new java.util.HashMap<>(); // Guarda los roles de cada jugador para poder regresar a al jugador su rol después de una reunion
    
    private static final String[] COLORS = new String[]{"Amarillo","Azul","Beige","Blanco","Gris","Marron","Naranja","Purpura","Rojo","Rosa","Verde"};
    
    private int completedTasks = 0; // Conteo de tareas completadas

    public GameServer() {
        server = new Server();
        Network.register(server);
        

        server.addListener(new Listener() {
            // Cuando el servidor recibe un paquete del cliente verifica de que tipo es y actua en consecuencia
            @Override
            public void received(Connection connection, Object object) {
                
                // INGRESO DE JUGADOR
                if (object instanceof Network.LoginRequest) {
                    Network.LoginRequest request = (Network.LoginRequest) object;

                    // si hay 10 jugadores rechazar la conexion
                    if (players.size() >= 10) {
                        System.out.println("Servidor lleno. conexion rechazada");
                        Network.LoginResponse response = new Network.LoginResponse();
                        response.accepted = false;          
                        connection.sendTCP(response);       
                        connection.close();                  
                        return;                              
                    }
                    //si el ip no coincide, rechaza la conexion
                    if (request.roomCode != null && !request.roomCode.equals(roomCode)) {
                        Network.LoginResponse response = new Network.LoginResponse();
                        response.accepted = false;
                        connection.sendTCP(response);
                        return;
                    }

                    // Asigna el nombre y color al jugador que se conecta
                    int order = players.size() + 1;
                    String assignedName = "Jugador " + order;
                    
                    // verificar si hay un color disponible
                    List<String> available = new ArrayList<>();
                    for (String c : COLORS) {
                        if (!playerColors.containsValue(c)) available.add(c);
                    }
                    // Asignar Color aleatorio entre los restantes
                    String chosenColor = available.size() > 0 ? available.get((int)(Math.random() * available.size())) : COLORS[0];

                    // Guardar la información del jugador en el servidor
                    players.put(connection.getID(), assignedName);
                    playerColors.put(connection.getID(), chosenColor);
                    playerDeadStatus.put(connection.getID(), false);

                    Network.LoginResponse response = new Network.LoginResponse();
                    response.accepted = true;
                    response.id = connection.getID();
                    response.order = order;
                    response.assignedName = assignedName;
                    connection.sendTCP(response);

                    // enviar a los clientes la lista de jugadores actualizada
                    sendUpdatedPlayerList();
                }
                
                // MOVIMIENTO DE JUGADOR
                if (object instanceof Network.PlayerMovement) {
                    Network.PlayerMovement move = (Network.PlayerMovement) object;
                    move.id = connection.getID();
                    server.sendToAllExceptTCP(connection.getID(), move);
                }

                // INICIO DE PARTIDA
                if (object instanceof Network.StartGameRequest) {
                    System.out.println("Solicitud de inicio recibida. Asignando roles...");
                    assignRoles();
                }

                // ASESINATO
                if (object instanceof Network.PacketPlayerKilled) {
                    Network.PacketPlayerKilled pkt = (Network.PacketPlayerKilled) object;
                    
                    // Cambiar el estado del jugador a muerto
                    playerDeadStatus.put(pkt.victimId, true);
                    
                    // Informar la muerte del jugador a los clientes
                    server.sendToAllExceptTCP(connection.getID(), pkt);
                    sendUpdatedPlayerList();
                    
                    // Revisar si el impostor gano
                    checkWinConditions();
                }

                // REPORTE DE CUERPO
                if (object instanceof Network.PacketReportBody) {
                    Network.PacketReportBody pkt = (Network.PacketReportBody) object;
                    
                    isMeetingActive = true; // Cambiar a estado de reunion activo
                    currentVotes.clear();   // Limpiamos votos anteriores
                    
                    server.sendToAllTCP(pkt);
                }

                // TAREA COMPLETADA
                if (object instanceof Network.PacketTaskCompleted) {
                    // Buscamos el rol de quien envio el paquete
                    String rol = playerRoles.getOrDefault(connection.getID(), "TRIPULANTE");
                    
                    // Solo los tripulantes pueden sumar tareas reales
                    if ("TRIPULANTE".equals(rol)) {
                        completedTasks++;
                        System.out.println("Tarea completada por ID " + connection.getID() + ". Total: " + completedTasks);
                        
                        // Verificar Condicion de Victoria
                        checkWinConditions(); 
                    } else {
                        System.out.println("El impostor (ID " + connection.getID() + ") fingio una tarea.");
                    }
                }

                // MENSAJE DE CHAT
                if (object instanceof Network.PacketChatMessage) {
                    // recibe el mensaje y lo reenvia a todos
                    server.sendToAllTCP(object);
                }

                // RECIBIR VOTO
                if (object instanceof Network.PacketCastVote) {
                    Network.PacketCastVote vote = (Network.PacketCastVote) object;
                    
                    // Acepta voto si hay reunion activa y el jugador no ha votado
                    if (isMeetingActive && !currentVotes.containsKey(vote.voterId)) {
                        currentVotes.put(vote.voterId, vote.votedId);
                        
                        System.out.println("Voto recibido: Jugador " + vote.voterId + " voto por " + vote.votedId);

                        // Enviar a todos el voto que el jugador ha hecho
                        Network.PacketPlayerVoted badge = new Network.PacketPlayerVoted();
                        badge.voterId = vote.voterId;
                        server.sendToAllTCP(badge);

                        // Comprobar si ya votaron todos para terminar la reunion
                        checkIfVotingEnded();
                    }
                }

            }

            @Override
            public void disconnected(Connection connection) {
                players.remove(connection.getID());
                playerColors.remove(connection.getID());
                playerDeadStatus.remove(connection.getID());
                sendUpdatedPlayerList();
            }
        });

        try {
            server.bind(Network.TCP_PORT, Network.UDP_PORT);
            server.start();
            running = true;
            
            int code = 1000 + (int)(Math.random() * 9000);
            roomCode = String.valueOf(code);
            System.out.println("SERVIDOR INICIADO " + roomCode);
            
            startDiscoveryResponder();
        } catch (IOException e) {
            e.printStackTrace();
            running = false;
        }
    }

    // Método para enviar la lista actualizada de jugadores a todos los clientes
    private void sendUpdatedPlayerList() {
        Network.PlayerList list = new Network.PlayerList();
        for (Map.Entry<Integer, String> e : players.entrySet()) {
            Network.PlayerInfo info = new Network.PlayerInfo();
            info.id = e.getKey();
            info.name = e.getValue();
            info.color = playerColors.get(e.getKey());

            // Leemos si está muerto para informar a los clientes y que actualicen interfaz
            info.isDead = playerDeadStatus.getOrDefault(e.getKey(), false); 
            list.players.add(info);
        }
        server.sendToAllTCP(list);
    }

    public void assignRoles() {
        // Obtener arreglo de jugadores
        Connection[] connections = server.getConnections().toArray(new Connection[0]);

        // definir la cantidad de jugadores
        int totalPlayers = connections.length;
        
        if (totalPlayers < 1) return; 

        // Si hay 6 jugadores asigna 2 impostores, si hay menos solo 1
        int impostorCount = (totalPlayers >= 6) ? 2 : 1;

        // Mezclar el orden para asignar roles aleatoriamente
        ArrayList<Integer> indices = new ArrayList<>();
        for (int i = 0; i < totalPlayers; i++) indices.add(i);
        Collections.shuffle(indices);

        // recorre indices mezclados para asignar impostor
        for (int i = 0; i < totalPlayers; i++) {
            int connectionIndex = indices.get(i);
            Connection conn = connections[connectionIndex];
            
            Network.PacketGameStart packet = new Network.PacketGameStart();
            //cantidad de impostores
            packet.totalImpostors = impostorCount;

            //asignar rol segun el indice mezclado
            if (i < impostorCount) { 
                packet.assignedRole = "IMPOSTOR";
                playerRoles.put(conn.getID(), "IMPOSTOR");
            } else {
                packet.assignedRole = "TRIPULANTE";
                playerRoles.put(conn.getID(), "TRIPULANTE");
            }
            
            // enviar el rol asignado al jugador
            server.sendToTCP(conn.getID(), packet);
        }
    }

    private void checkIfVotingEnded() {
        // votos esperados de todos los jugadores vivos.
        int expectedVotes = 0;

        // aumenta el contador de votos esperados de los jugadores vivos
        for (Map.Entry<Integer, String> entry : players.entrySet()) {
            int id = entry.getKey();
            
            boolean isDead = playerDeadStatus.getOrDefault(id, false);
            if (!isDead) {
                expectedVotes++;
            }
        }
        // Comparar si la cantidad dde votos actuales son iguales a los votos esperados
        if (currentVotes.size() >= expectedVotes) {
            System.out.println("Todos Votaron, Realizando conteo...");
            tallyVotes(); // Cierra votacion y cuenta votos
        }
    }

    // Metodo para cerrar votaciones y contar votos
    public void tallyVotes() {
        if (!isMeetingActive) return;
        isMeetingActive = false; // Finaliza Votacion
        
        // Cuenta votos por jugador
        Map<Integer, Integer> voteCounts = new java.util.HashMap<>();
        
        // Contar cuantos votos tiene cada ID
        for (Integer votedId : currentVotes.values()) {
            // incrementar el contador del jugador por quien votaron + 1
            voteCounts.put(votedId, voteCounts.getOrDefault(votedId, 0) + 1);
        }
        
        int maxVotes = 0; // mayor cantidad de votos obtenida
        int ejectedId = -1; // id del jugador expulsado
        boolean isTie = false;
        
        // recorrer votos para ver quien tiene mas votos
        for (Map.Entry<Integer, Integer> entry : voteCounts.entrySet()) {
            // si se encuantra  nuevos votos maximos actualiza
            if (entry.getValue() > maxVotes) {
                maxVotes = entry.getValue(); // guarda los votos de ese jugador
                ejectedId = entry.getKey(); // guarda id del jugador
                isTie = false;
            } else if (entry.getValue() == maxVotes) {
                isTie = true; // Empate
            }
        }
        
        // Preparamos los resultados
        Network.PacketVotingResults results = new Network.PacketVotingResults();
        if (isTie || ejectedId == -1) {
            results.ejectedPlayerId = -1;
            results.isTie = true;
            results.eraImpostor = false; // No hay expulsado
            System.out.println("Resultado: EMPATE. Nadie es expulsado.");
        } else {
            results.ejectedPlayerId = ejectedId;
            results.isTie = false;
            // Verificamos si el expulsado era impostor para informar a los jugadores
            results.eraImpostor = "IMPOSTOR".equals(playerRoles.get(ejectedId));
                       

            // Matar al jugador en el servidor para que su estado se actualice al enviar la lista de jugadores
            playerDeadStatus.put(ejectedId, true);
            
            sendUpdatedPlayerList(); // Actualizamos la lista con el nuevo estado del jugador expulsado
            checkWinConditions(); // Verificar si la expulsión terminó el juego
            System.out.println("Resultados: El jugador " + ejectedId + " fue expulsado.");
        }
        
        // Mandamos el veredicto a todos los clientes
        server.sendToAllTCP(results);
        currentVotes.clear();
    }

    public void checkWinConditions() {
        if (!running) return;

        int vivosTripulantes = 0;
        int vivosImpostores = 0;

        // Contar a los jugadores vivos
        for (Map.Entry<Integer, String> entry : players.entrySet()) {
            int id = entry.getKey();
            boolean isDead = playerDeadStatus.getOrDefault(id, false);
            
            if (!isDead) {
                String rol = playerRoles.getOrDefault(id, "TRIPULANTE");
                if ("IMPOSTOR".equals(rol)) {
                    vivosImpostores++;
                } else {
                    vivosTripulantes++;
                }
            }

        }

        // Victoria de Impostores
        // Ganan si quedan igual o mas impostores que tripulantes
        if (vivosImpostores >= vivosTripulantes) {
            System.out.println("Ganan los Impostores");
            Network.PacketGameOver pkt = new Network.PacketGameOver();
            pkt.winMessage = "VICTORIA IMPOSTORES";
            server.sendToAllTCP(pkt);
            running = false; // Detener la logica del juego
            return;
        }
        
        // Victoria por Expulsion de tripulantes
        if(vivosImpostores == 0){
            System.out.println("Ganan los Tripulantes");
            Network.PacketGameOver pkt = new Network.PacketGameOver();
            pkt.winMessage = "VICTORIA TRIPULANTES";
            server.sendToAllTCP(pkt);
            running = false;
            return;

        }

        // Victoria de Tripulantes por cumplir Tareas
        int tripulantesParaTareas = Math.max(1, vivosTripulantes);
        int totalRequiredTasks = tripulantesParaTareas * 4; 
        
        float progress = ((float) completedTasks / totalRequiredTasks) * 100f;
        
        // Si el progreso supera el 100% ganan los tripulantes.
        if (progress >= 100f) {
            progress = 100f;
            System.out.println("Ganan los Tripulantes, tareas completadas");
            Network.PacketGameOver pkt = new Network.PacketGameOver();
            pkt.winMessage = "VICTORIA TRIPULANTES";
            server.sendToAllTCP(pkt);
            running = false;
        }

        // Enviar el  porcentaje de progreso a los clientes para actualizar la barra de tareas
        Network.PacketSyncTasks sync = new Network.PacketSyncTasks();
        sync.progressPercentage = progress;
        server.sendToAllTCP(sync);
    }
    
    public void stopServer() {
        try { if (discoSocket != null) discoSocket.close(); } catch (Exception e) {}
        try { if (server != null) server.stop(); } catch (Exception e) {}
        running = false;
    }

    // Metodo para responder a las solicitudes de descubrimiento en la red local
    private void startDiscoveryResponder() {
        new Thread(() -> {
            try {
                discoSocket = new DatagramSocket(Network.DISCOVERY_PORT);
                byte[] buf = new byte[256];
                while (true) {
                    DatagramPacket packet = new DatagramPacket(buf, buf.length);
                    discoSocket.receive(packet);
                    String msg = new String(packet.getData(), 0, packet.getLength()).trim();
                    if (msg.startsWith("DISCOVER:") && msg.substring(9).equals(roomCode)) {
                        String resp = "RESPONSE:" + roomCode + ":" + packet.getAddress().getHostAddress();
                        byte[] out = resp.getBytes();
                        discoSocket.send(new DatagramPacket(out, out.length, packet.getAddress(), packet.getPort()));
                    }
                }
            } catch (Exception e) {}
        }).start();
    }
}
