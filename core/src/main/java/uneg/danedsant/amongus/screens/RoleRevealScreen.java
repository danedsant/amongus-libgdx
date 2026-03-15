package uneg.danedsant.amongus.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

import uneg.danedsant.amongus.AmongUsGame;

public class RoleRevealScreen extends ScreenAdapter {

    private AmongUsGame game;
    private Stage stage;
    private String role;
    private TextureRegion playerTexture;
    private Sound introSound;
    private BitmapFont font; 
    private static final Color COLOR_IMPOSTOR = Color.RED;
    private static final Color COLOR_TRIPULANTE = new Color(0.2f, 0.8f, 1f, 1f); // Color cyan

    public RoleRevealScreen(AmongUsGame game, String role, TextureRegion playerTexture) {
        this.game = game;
        this.role = role;
        this.playerTexture = playerTexture;
        this.introSound = Gdx.audio.newSound(Gdx.files.internal("sounds/rol_reveal.mp3"));
        
        // fuente y tamaño de fuente
        this.font = new BitmapFont(); 
        this.font.getData().setScale(3.0f);
    }

    // metodo que muestra elementos en pantalla
    @Override
    public void show() {
        stage = new Stage(new FitViewport(1280, 720)); // resolucion
        Gdx.input.setInputProcessor(stage);

        // Determinar color del texto según el Rol
        Color roleColor = role.equalsIgnoreCase("IMPOSTOR") ? COLOR_IMPOSTOR : COLOR_TRIPULANTE;

        // Tabla para organizar 
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        //Texto del Rol
        Label.LabelStyle labelStyle = new Label.LabelStyle(font, roleColor);
        Label roleLabel = new Label(role.toUpperCase(), labelStyle);
        roleLabel.setAlignment(Align.center);

        // Textura del Jugador centrado
        Image playerImage = new Image(playerTexture);
        float scale = 2.0f; // Escalar la imagen para que sea mas grande
        playerImage.setScale(scale);
        playerImage.setOrigin(Align.center); // Alinear y escalar desde el centro

        // Añadir a la tabla
        table.add(roleLabel).padTop(50).expandX().top().row();
        table.add(playerImage).expand().center().row();
        
        // añadir espacio inferior
        table.add().height(100);

        // Secuencia de revelacion del rol:

        // Inicia escena oscura
        stage.getRoot().getColor().a = 0;

        stage.addAction(Actions.sequence(
            // Reproducir sonido de revelacion de rol
            Actions.run(() -> {
                if (introSound != null) introSound.play();
            }),
            // Aparicion
            Actions.fadeIn(0.5f),
            // Espera un poco para que el jugador vea su rol
            Actions.delay(3.0f),
            // Desvanece la pantalla
            Actions.fadeOut(0.5f),
            
            // cambia a la pantalla de juego
            Actions.run(() -> {
                game.activeGameScreen = new GameScreen(game);
                game.setScreen(game.activeGameScreen);
                dispose();
            })
        ));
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
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        if (stage != null) stage.dispose();
        // borra el escenario
    }
}

