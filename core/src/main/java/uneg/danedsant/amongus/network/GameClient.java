package uneg.danedsant.amongus.network;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;

import uneg.danedsant.amongus.screens.GameOverScreen;
import uneg.danedsant.amongus.screens.MainMenuScreen;
import uneg.danedsant.amongus.screens.RoleRevealScreen;

public class GameClient {
    public Client client;
    private uneg.danedsant.amongus.AmongUsGame game; 

    public GameClient(uneg.danedsant.amongus.AmongUsGame game) {
        this.game = game; 
        client = new Client();
        Network.register(client);

        client.addListener(new Listener() {
            @Override
            public void received(Connection connection, Object object) {
                
                // Ingreso de Jugador
                if (object instanceof Network.LoginResponse) {
                    Network.LoginResponse response = (Network.LoginResponse) object;
                    if (response.accepted) {
                        System.out.println("Conectado, ID: " + response.id + "; Nombre: " + response.assignedName);
                        try { 
                            game.myId = response.id; 
                        } catch (Exception e) {}

                    } else{
                        System.out.println("Servidor Lleno, regresando al menu");
                        Gdx.app.postRunnable(() -> {
                            // si el servidor esta lleno devuelve al menu principal
                            game.setScreen(new MainMenuScreen(game));
                            
                        });
                    }
                }
                
                // Movimientos
                if (object instanceof Network.PlayerMovement) {
                    final Network.PlayerMovement move = (Network.PlayerMovement) object;
                    Gdx.app.postRunnable(new Runnable() {
                        @Override
                        public void run() {
                            game.updateRemotePlayer(move.id, move.x, move.y, move.isMoving);
                        }
                    });
                }
                
                // Lobby
                if (object instanceof Network.PlayerList) {
                    final Network.PlayerList list = (Network.PlayerList) object;
                    Gdx.app.postRunnable(new Runnable() {
                        @Override
                        public void run() {
                            game.latestPlayerList = list;
                            game.updateLobbyPlayers(list);
                        }
                    });
                }

                // Inicio de Partida,  pasa a la pantalla de revelación de rol
                if (object instanceof Network.PacketGameStart) {
                    final Network.PacketGameStart msg = (Network.PacketGameStart) object;
                    
                    Gdx.app.postRunnable(new Runnable() {
                        @Override
                        public void run() {

                            game.setPlayerRole(msg.assignedRole);
                            game.totalImpostors = msg.totalImpostors;

                            String myColorName = "Blanco"; 
                            if (game.latestPlayerList != null) {
                                for (Network.PlayerInfo info : game.latestPlayerList.players) {
                                    if (info.id == game.myId) {
                                        myColorName = info.color;
                                        break;
                                    }
                                }
                            }
                            
                           
                            // Asignar la textura al jugador de su color
                            TextureRegion myTexture = game.getPlayerTexture(myColorName);

                            // Cambiar a pantalla de revelación de rol, pasandole el rol del jugador y la textura de su color
                            game.setScreen(new RoleRevealScreen(game, msg.assignedRole, myTexture));
                        }
                    });
                }
                // Informacion de asesinato
                if (object instanceof Network.PacketPlayerKilled) {
                    final Network.PacketPlayerKilled pkt = (Network.PacketPlayerKilled) object;
                    Gdx.app.postRunnable(new Runnable() {
                        @Override
                        public void run() {
                            if (game.getScreen() instanceof uneg.danedsant.amongus.screens.GameScreen) {
                                ((uneg.danedsant.amongus.screens.GameScreen) game.getScreen()).playerKilled(pkt.victimId);
                            }
                        }
                    });
                }

                // Reporte
                if (object instanceof Network.PacketReportBody) {
                    final Network.PacketReportBody pkt = (Network.PacketReportBody) object;
                    Gdx.app.postRunnable(new Runnable() {
                        @Override
                        public void run() {
                            if (game.getScreen() instanceof uneg.danedsant.amongus.screens.GameScreen) {
                                ((uneg.danedsant.amongus.screens.GameScreen) game.getScreen()).onBodyReported(pkt.reporterId);
                            }
                        }
                    });
                }

                
                
                // Mensaje de chat recibido
                if (object instanceof Network.PacketChatMessage) {
                    final Network.PacketChatMessage msg = (Network.PacketChatMessage) object;
                    Gdx.app.postRunnable(new Runnable() {
                        @Override
                        public void run() {
                            if (game.getScreen() instanceof uneg.danedsant.amongus.screens.ReunionScreen) {
                                // Buscar el nombre de quien envio el mensaje
                                String senderName = "Desconocido";
                                if (game.latestPlayerList != null) {
                                    for (Network.PlayerInfo p : game.latestPlayerList.players) {
                                        if (p.id == msg.senderId) { 
                                            senderName = p.name; 
                                            break; 
                                        }
                                    }
                                }
                                ((uneg.danedsant.amongus.screens.ReunionScreen) game.getScreen()).recibirMensaje(senderName, msg.message);
                            }
                        }
                    });
                }

                // Resultados de Votacion
                if (object instanceof Network.PacketVotingResults) {
                    final Network.PacketVotingResults results = (Network.PacketVotingResults) object;
                    Gdx.app.postRunnable(new Runnable() {
                        @Override
                        public void run() {
                            // Cambia a la pantalla de expulsion
                            game.setScreen(new uneg.danedsant.amongus.screens.ExpulsionScreen(game, results.ejectedPlayerId, results.eraImpostor));
                        }
                    });
                }

                // Actualizacion de Barra de Tarea
                if (object instanceof Network.PacketSyncTasks) {
                    final Network.PacketSyncTasks sync = (Network.PacketSyncTasks) object;
                    Gdx.app.postRunnable(() -> {
                        if (game.getScreen() instanceof uneg.danedsant.amongus.screens.GameScreen) {
                            ((uneg.danedsant.amongus.screens.GameScreen) game.getScreen()).syncTaskProgress(sync.progressPercentage);
                        }
                    });
                }
                
                // Game Over
                if (object instanceof Network.PacketGameOver) {
                    final Network.PacketGameOver go = (Network.PacketGameOver) object;
                    Gdx.app.postRunnable(() -> {
                        System.out.println("EL JUEGO TERMINO: " + go.winMessage);
                        game.setScreen(new GameOverScreen(game, go.winMessage));
                    });
                }

                
            }
        });
        client.start();
    }

    // Metodo para conectar al servidor
    public boolean connect(String ip) {
        try {
            // ip del servidor
            String target = ip;
            if (ip != null && ip.matches("\\d{4}")) {
                
                String code = ip;
                String foundIp = null;
                DatagramSocket ds = null;
                
                try {
                    
                    ds = new DatagramSocket();
                    ds.setSoTimeout(2000);
                    ds.setBroadcast(true);
                    String msg = "DISCOVER:" + code;
                    byte[] out = msg.getBytes();
                    DatagramPacket packet = new DatagramPacket(out, out.length, InetAddress.getByName("255.255.255.255"), Network.DISCOVERY_PORT);
                    ds.send(packet);
                    byte[] buf = new byte[256];
                    DatagramPacket resp = new DatagramPacket(buf, buf.length);
                    ds.receive(resp);
                    String r = new String(resp.getData(), 0, resp.getLength()).trim();
                    if (r.startsWith("RESPONSE:")) {
                        String[] parts = r.split(":");
                        if (parts.length >= 3 && parts[1].equals(code)) foundIp = parts[2];
                    }
                } catch (Exception e) { } finally { if (ds != null) ds.close(); }
                if (foundIp != null) target = foundIp;
                else return false;
            } else if (ip != null && ip.equalsIgnoreCase("localhost")) {
                target = "localhost";
            }
            
            // Conectar al servidor
            client.connect(5000, target, Network.TCP_PORT, Network.UDP_PORT);
            // eniar solicitud de ingreso
            Network.LoginRequest login = new Network.LoginRequest();
            login.playerName = "Jugador"; 
            if (ip != null && ip.matches("\\d{4}")) login.roomCode = ip;
            client.sendTCP(login);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
    
    // Metodo para cerrar la conexion al salir del juego
    public void close() { 
        client.close(); 
    }
    // Método para enviar paquetes al servidor
    public void sendTCP(Object object) {
         client.sendTCP(object); 
        }
}
