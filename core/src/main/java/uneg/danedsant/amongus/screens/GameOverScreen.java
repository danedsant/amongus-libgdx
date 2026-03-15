package uneg.danedsant.amongus.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

import uneg.danedsant.amongus.AmongUsGame;

public class GameOverScreen extends ScreenAdapter {
    private AmongUsGame game;
    private Stage stage;
    private Skin skin;
    private String winMessage;
    private Texture background;
    private Image imagenFondo;

    public GameOverScreen(AmongUsGame game, String winMessage) {
        this.game = game;
        this.winMessage = winMessage;
        this.background = new Texture(Gdx.files.internal("fondo_espacio.png"));
    }

    @Override
    public void show() {

        // Escenario
        stage = new Stage(new FitViewport(800, 600));
        Gdx.input.setInputProcessor(stage);

        // Fondo 
        this.imagenFondo = new Image(background);
        imagenFondo.setFillParent(true);
        stage.addActor(imagenFondo);

        // Estilo fuente de Victoria
        skin = new Skin();
        BitmapFont font = new BitmapFont();
        font.getData().setScale(2.0f); 
        skin.add("default-font", font);

        Pixmap pix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pix.setColor(Color.WHITE);
        pix.fill();
        skin.add("white", new Texture(pix));
        pix.dispose();

        // Estilo de fuente
        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        
        // Color del texto segun el rol
        if (winMessage.toUpperCase().contains("IMPOSTOR")) {
            labelStyle.fontColor = Color.RED;
        } else {
            labelStyle.fontColor = Color.CYAN;
        }
        skin.add("default", labelStyle);

        // Estilo del boton
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = skin.newDrawable("white", Color.DARK_GRAY);
        textButtonStyle.down = skin.newDrawable("white", Color.GRAY);
        textButtonStyle.font = font;
        skin.add("default", textButtonStyle);

        // Tabla
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        // Texto de Victoria
        Label titleLabel = new Label(winMessage.toUpperCase(), skin);
        titleLabel.setAlignment(Align.center);
        table.add(titleLabel).padBottom(50).row();

        // Boton para volver al menu principal
        TextButton btnMenu = new TextButton("Volver al Menu Principal", skin);
        table.add(btnMenu).size(400, 60).row();

        // Listener del boton de volver al menu
        btnMenu.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // Desconectamos al cliente
                if (game.client != null) {
                    game.client.close(); 
                }
                
                // Si se es el Host, se apaga el servidor
                if (game.server != null) {
                    
                    try {
                        game.server.server.stop(); 
                    } catch (Exception e) {}
                    game.server = null;
                }

                // Limpiar la partida guardada
                game.latestPlayerList = null;
                game.activeGameScreen = null;
                game.myId = -1;
                game.myRole = "TRIPULANTE";
                game.totalImpostors = 0;

                // Volver al menu principal
                game.setScreen(new MainMenuScreen(game));
            }
        });

        // añadir una animacion de entrada a la pantalla
        stage.getRoot().getColor().a = 0;
        stage.addAction(Actions.fadeIn(0.5f));
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1);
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
        if (stage != null) stage.dispose();
    }
}
