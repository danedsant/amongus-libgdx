package uneg.danedsant.amongus;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import uneg.danedsant.amongus.network.GameClient;
import uneg.danedsant.amongus.network.GameServer; 
import uneg.danedsant.amongus.network.Network;
import uneg.danedsant.amongus.screens.GameScreen;
import uneg.danedsant.amongus.screens.LobbyScreen;
import uneg.danedsant.amongus.screens.MainMenuScreen;


public class AmongUsGame extends Game {
    
    // Recursos graficos
    public SpriteBatch batch;
    public AssetManager assets; 
    
    // Red
    public GameClient client;
    public GameServer server;
    public uneg.danedsant.amongus.screens.GameScreen activeGameScreen;
    
    // Estado del jugador local
    public int myId = -1;
    public Network.PlayerList latestPlayerList;
    public String myRole = "TRIPULANTE";
    
    // Contador de impostores, para logica de barra de tareas
    public int totalImpostors = 0;


    @Override
    public void create() {
        batch = new SpriteBatch();
        assets = new AssetManager();
        
        // Iniciar el Cliente
        client = new GameClient(this);
        
        // Pasar al menu principal
        this.setScreen(new MainMenuScreen(this));
    }

    // Metodo para obtener la textura del personaje segun el color 
    public TextureRegion getPlayerTexture(String colorName) {
        String folder = "personajes/";
        
        // variantes de ruta del png
        String[] variants = new String[]{
            colorName, 
            capitalize(colorName), 
            colorName.toLowerCase()
        };

        for (String name : variants) {
            String path = folder + name + ".png";
            
            // Obtener textura del AssetManager
            if (assets != null && assets.isLoaded(path, Texture.class)) {
                return new TextureRegion(assets.get(path, Texture.class));
            }
            
            // Carga Directa
            try {
                if (Gdx.files.internal(path).exists()) {
                    Texture t = new Texture(Gdx.files.internal(path));
                    return new TextureRegion(t);
                }
            } catch (Exception e) {
                
            }
        }
        
        System.out.println("Error: No se encontro textura para: " + colorName);
        return null; 
    }

    private String capitalize(String s) {
        if (s == null || s.length() == 0) return s;
        return s.substring(0,1).toUpperCase() + s.substring(1);
    }

    
    // Método para actualizar la posición de un jugador remoto
    public void updateRemotePlayer(int id, float x, float y, boolean isMoving) {
        if (getScreen() instanceof GameScreen) {
            ((GameScreen) getScreen()).updatePlayer(id, x, y, isMoving);
        }
    }

    // Método para actualizar la lista de jugadores en el lobby
    public void updateLobbyPlayers(Network.PlayerList list) {
        this.latestPlayerList = list;
        if (getScreen() instanceof LobbyScreen) {
            ((LobbyScreen) getScreen()).updatePlayerList(list);
        }
    }
   
    // Método para asignar el rol al jugador 
    public void setPlayerRole(String role) {
        this.myRole = role;
        System.out.println("Rol asignado: " + role);
    }

    @Override
    public void render() {
        super.render(); 
    }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (assets != null) assets.dispose();
        if (client != null) client.close();
        
        // Parar el servidor si fuimos el host para liberar el puerto
        if (server != null) {
            server.stopServer();
        }
    }
}
