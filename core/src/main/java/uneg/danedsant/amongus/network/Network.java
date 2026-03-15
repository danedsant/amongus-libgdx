package uneg.danedsant.amongus.network;

import java.util.ArrayList;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryonet.EndPoint;

public class Network {
    // Puertos
    public static final int TCP_PORT = 54555;
    public static final int UDP_PORT = 54777;
    public static final int DISCOVERY_PORT = 54779;

    // Registro de clases interenas de la red
    public static void register(EndPoint endPoint) {
        Kryo kryo = endPoint.getKryo();
        kryo.register(LoginRequest.class); // Solicitud de ingreso
        kryo.register(LoginResponse.class); // Respuesta del servidor
        kryo.register(PlayerList.class);    // Lista de Jugadores
        kryo.register(PlayerInfo.class);    // Info del jugador
        kryo.register(ArrayList.class); 
        kryo.register(PlayerMovement.class); // Movimiento del jugador
        kryo.register(PacketGameStart.class); // El servidor indica iniciar al cliente
        kryo.register(StartGameRequest.class); // El host pide iniciar al servidor
        kryo.register(PacketPlayerKilled.class); //Informa el asesinato de un jugador
        kryo.register(PacketReportBody.class); // Informa el reporte de un cuerpo
        kryo.register(PacketTaskCompleted.class); // Informa que se completo una tarea
        kryo.register(PacketChatMessage.class); // Informa un mensaje de chat
        kryo.register(PacketCastVote.class);    // Informa envia el voto
        kryo.register(PacketPlayerVoted.class); // Informa que un jugador hizo un voto
        kryo.register(PacketVotingResults.class); // Informa los resultados de la votación
        kryo.register(PacketSyncTasks.class); // Informa la sincronización de tareas 
        kryo.register(PacketGameOver.class); // Informa el final de la partida
    }

    //CLASES Internas para envio de mensajes

    // paquete para enviar Solicitud de Ingreso
    static public class LoginRequest {
        public String playerName;
        public String roomCode;
    }

    // Paquete para enviar respuesta del servidor
    static public class LoginResponse {
        public boolean accepted;
        public int id;
        public int order;
        public String assignedName;
    }

    // paquete para enviar lista de jugadores
    static public class PlayerList {
        public ArrayList<PlayerInfo> players = new ArrayList<>();
    }

    // paquete para enviar informacion de los jugadores
    static public class PlayerInfo {
        public int id;
        public String name;
        public String color;
        public boolean isDead;
    }

    // paquete para enviar movieentos
    static public class PlayerMovement {
        public int id;
        public float x, y;
        public boolean isMoving;
    }

    // Paquete para iniciar la partida 
    static public class StartGameRequest {
    }

    // Paquete paquete que envia el rol y total de impostores del servidor a clientes
    static public class PacketGameStart {
        public String assignedRole; // "IMPOSTOR" o "TRIPULANTE"
        public int totalImpostors;
    }

    // Paquete para informar que alguien fue asesinado
    static public class PacketPlayerKilled {
        public int victimId;
    }

    // Paquete para informar que se reportó un cuerpo
    static public class PacketReportBody {
        public int reporterId; // Quin hizo el reporte
    }

    // Paquete para informar que un tripulante completo una tarea
    static public class PacketTaskCompleted {
    }

    // Paquete para enviar mensajes de chat
    static public class PacketChatMessage {
        public int senderId;
        public String message;
    }

    // Paquete para enviar el voto de un jugador
    static public class PacketCastVote {
        public int voterId; // Quien voto
        public int votedId; // Por quien
    }

    // Paquete para informar que un jugador emitio el voto
    static public class PacketPlayerVoted {
        public int voterId; 
    }

    // Paquete para informar dar los resultados de la votacion
    static public class PacketVotingResults {
        public int ejectedPlayerId; // El ID del expulsado o -1 si fue empate
        public boolean isTie;       // true si hubo empate
        public boolean eraImpostor;   // true si el expulsado era impostor
    }

    // paquete para enviar el porcentaje de la barra de tareas
    static public class PacketSyncTasks {
        public float progressPercentage;
    }

    // paquete para enviar anuncio de que el juego acabo
    static public class PacketGameOver {
        public String winMessage; // mensaje para el ganador 
    }
}
