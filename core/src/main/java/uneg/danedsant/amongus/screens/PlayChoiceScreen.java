package uneg.danedsant.amongus.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import uneg.danedsant.amongus.AmongUsGame;
import uneg.danedsant.amongus.network.GameServer;

public class PlayChoiceScreen extends ScreenAdapter {
    private AmongUsGame game;
    private Stage stage;
    private Skin skin;
    private Sound clickSound;
    private Texture background;
    private Image imagenFondo;
    

    public PlayChoiceScreen(AmongUsGame game) {
        this.game = game;
        this.clickSound = Gdx.audio.newSound(Gdx.files.internal("sounds/sonidoClick.mp3"));
        this.background = new Texture(Gdx.files.internal("fondo_espacio.png"));
        
        // Crear Escenario
        stage = new Stage(new ScreenViewport());
        
        // Fondo de Espacio
        this.imagenFondo = new Image(background);
        imagenFondo.setFillParent(true);
        stage.addActor(imagenFondo);
        
        //Metodo que permite que los botones funcionen
        Gdx.input.setInputProcessor(stage);

        // Estilos de fuentes, botones, texto
        skin = new Skin();
        BitmapFont font = new BitmapFont();
        font.getData().setScale(1.1f); 
        skin.add("default-font", font);

        // Crear textura de boton blanco 1x1
        Pixmap pix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pix.setColor(Color.WHITE);
        pix.fill();
        skin.add("white", new Texture(pix));
        pix.dispose();

        // Estilo de Boton
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = skin.newDrawable("white", Color.DARK_GRAY);
        textButtonStyle.down = skin.newDrawable("white", Color.GRAY);
        textButtonStyle.over = skin.newDrawable("white", Color.LIGHT_GRAY);
        textButtonStyle.font = skin.getFont("default-font");
        skin.add("default", textButtonStyle);

        // Estilo del Campo de Texto de ip
        TextField.TextFieldStyle textFieldStyle = new TextField.TextFieldStyle();
        textFieldStyle.font = skin.getFont("default-font");
        textFieldStyle.fontColor = Color.WHITE;
        textFieldStyle.background = skin.newDrawable("white", Color.BLUE);
        textFieldStyle.cursor = skin.newDrawable("white", Color.RED);
        textFieldStyle.selection = skin.newDrawable("white", Color.SKY);
        skin.add("default", textFieldStyle);

        // Tabla
        Table table = new Table();
        table.setFillParent(true);
        table.center();

        // Crear botones y Estilos
        TextButton btnHost = new TextButton("CREAR PARTIDA (HOST)", skin);
        btnHost.setColor(Color.SKY);
        final TextField txtCode = new TextField("Ingresa IP", skin);
        txtCode.setAlignment(Align.center);
        TextButton btnJoin = new TextButton("UNIRSE", skin);
        btnJoin.setColor(Color.SKY);
        TextButton btnBack = new TextButton("VOLVER", skin);

        // Añadir botones a la tabla
        table.add(btnHost).width(400).height(60).pad(10).row();
        table.add(txtCode).width(400).height(50).pad(10).row();
        table.add(btnJoin).width(400).height(60).pad(10).row();
        table.add(btnBack).width(400).height(60).pad(10).row();

        // Añadir la tabla al escenario
        stage.addActor(table);

        
        // Botones con sus listeners
        // Listener del Boton de Crear
        btnHost.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                clickSound.play();
                try {
                    // Iniciar Servidor y guardarlo
                    if (game.server == null) {
                        game.server = new GameServer();
                    }
                    
                    // Conectarse a si mismo como cliente
                    boolean connected = game.client.connect("localhost");
                    
                    // si se conecta cambia a pantalla de lobby
                    if (connected) {
                        game.setScreen(new LobbyScreen(game));
                    } else {  // Si no se conecta
                        System.out.println("Error: Servidor creado pero no pudo conectarse.");
                    }
                } catch (Exception e) { // Si no se puede crear el servidor, por puerto ocupados quizas
                    System.out.println("Error al Crear Partida" + e.getMessage());
                    e.printStackTrace();
                }
            }
        });

        // Listener del boton de unirse
        btnJoin.addListener(new ClickListener() {

            @Override
            public void clicked(InputEvent event, float x, float y) {
                clickSound.play(); 

                // Obtener el ip ingresado
                String ipOrCode = txtCode.getText().trim();
                
                // Si el ip esta vacio mostrarlo en la consola
                if (ipOrCode.isEmpty()) {
                    System.out.println("Debes escribir una IP");
                    return;
                }

                // Unirse al servidor
                boolean connected = game.client.connect(ipOrCode);
                
                // si se conecta cambia al pantalla de lobby
                if (connected) {
                    game.setScreen(new LobbyScreen(game));
                } else {
                    System.out.println("Fallo la conexion a: " + ipOrCode);
                }
            }
        });

        // Listener del boton de volver al menu
        btnBack.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                clickSound.play();
                game.setScreen(new MainMenuScreen(game));
            }
        });
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
    }
}
