package uneg.danedsant.amongus.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import uneg.danedsant.amongus.AmongUsGame;
import uneg.danedsant.amongus.network.Network;

public class LobbyScreen implements Screen {

    private AmongUsGame game;
    private Stage stage;
    private Table table;
    private Skin skin;
    private Sound clickSound;
    private Texture background;
    private Image imagenFondo;

    public LobbyScreen(AmongUsGame game) {
        this.game = game;
        this.clickSound = Gdx.audio.newSound(Gdx.files.internal("sounds/sonidoClick.mp3"));
        this.background = new Texture(Gdx.files.internal("fondo_espacio.png"));
        
        // Escenario
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        // Fondo
        this.imagenFondo = new Image(background);
        imagenFondo.setFillParent(true);
        stage.addActor(imagenFondo);

        // Estilo de Texto
        skin = new Skin();
        BitmapFont font = new BitmapFont();
        font.getData().setScale(1.1f); 
        skin.add("default-font", font);

        // Textura 
        Pixmap pix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pix.setColor(Color.WHITE);
        pix.fill();
        skin.add("white", new Texture(pix));
        pix.dispose();

        // Estilo texto
        Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.WHITE);
        skin.add("default", labelStyle);

        // Estilo de Boton
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = skin.newDrawable("white", Color.DARK_GRAY);
        textButtonStyle.down = skin.newDrawable("white", Color.GRAY);
        textButtonStyle.over = skin.newDrawable("white", Color.LIGHT_GRAY);
        textButtonStyle.font = font;
        skin.add("default", textButtonStyle);

        // Tabla
        table = new Table();
        table.setFillParent(true);
        table.top().padTop(50);
        stage.addActor(table);

        // Cargar lista inicial si ya existe
        if (game.latestPlayerList != null) {
            updatePlayerList(game.latestPlayerList);
        } else {
            rebuildUI(null);
        }
    }

    // Actualizar lista de jugadores y recon
    public void updatePlayerList(Network.PlayerList list) {
        // reconstruir la tabla con la lista nueva
        Gdx.app.postRunnable(() -> rebuildUI(list));
    }

    // Metodo que reconstruye la tabla de jugadores
    private void rebuildUI(Network.PlayerList list) {
        table.clearChildren(); //limpia la tabla actual
        
        // Titulo de la tabla
        table.add(new Label("SALA DE ESPERA", skin)).padBottom(30).row();

        // Lista de jugadores
        // si la lista contiene jugadores
        if (list != null && list.players != null) {

            // recorrer los jugadores de la lista
            for (Network.PlayerInfo info : list.players) {
                
                // Guardar el nombre, id y color del jugador
                String text = info.name + " [" + info.color + "]";
                if (info.id == game.myId) text += " (TU)";
                
                // crear texto con el nombre del jugador y ponerle su color
                Label l = new Label(text, skin);
                l.setColor(getColorFromString(info.color));

                // añadir jugador a la tabla
                table.add(l).padBottom(10).row();
            }
            // añadir texto a la tabla de los jugadores totales
            table.add(new Label("Total: " + list.players.size(), skin)).padTop(20).row();
        } else {
            // añadir texto de espera por otros jugadores
            table.add(new Label("Esperando conexión...", skin)).row();
        }

        // Crear el boton de inicio de partida solo si se es el Host de la partida
        if (game.server != null) {
            TextButton btnStart = new TextButton("INICIAR PARTIDA", skin);
            table.add(btnStart).width(300).height(60).padTop(50).row();

            // Listener del boton  de iniciar partida
            btnStart.addListener(new ClickListener() {

                @Override
                public void clicked(InputEvent event, float x, float y) {
                    clickSound.play();
                    System.out.println("Host solicitando inicio de partida...");
                    // Enviar petición al servidor
                    game.client.sendTCP(new Network.StartGameRequest());
                }
            });
        } else {
            // si se es cliente se espera a que inicie la partida el host
            Label wait = new Label("Esperando al anfitrion...", skin);
            wait.setFontScale(1.5f);
            table.add(wait).padTop(50).row();
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    //  obtiene el color asignado al jugador para asignarlo al texto
    private Color getColorFromString(String colorName) {
        if (colorName == null) return Color.WHITE;
        switch (colorName.toLowerCase()) {
            case "rojo": return Color.RED;
            case "azul": return Color.BLUE;
            case "verde": return Color.GREEN;
            case "amarillo": return Color.YELLOW;
            case "naranja": return Color.ORANGE;
            case "rosa": return Color.PINK;
            case "purpura": return Color.PURPLE;
            case "gris": return Color.GRAY;
            case "marron": return Color.BROWN;
            case "negro": return Color.DARK_GRAY; 
            default: return Color.WHITE;
        }
    }

    @Override 
    public void resize(int width, int height) {
         stage.getViewport().update(width, height, true); 
        }

    @Override 
    public void show() { 
        Gdx.input.setInputProcessor(stage); 
    }
    @Override 
    public void hide() { 
        Gdx.input.setInputProcessor(null); 
    }
    
    @Override public void pause() {}
    @Override public void resume() {}

    @Override 
    public void dispose() { 
        stage.dispose(); skin.dispose(); 
    }
}
