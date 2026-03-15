
package uneg.danedsant.amongus.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import uneg.danedsant.amongus.AmongUsGame;

public class MainMenuScreen extends ScreenAdapter {
    AmongUsGame game;
    private Stage stage;
    private Skin skin;
    private Texture background;
    private Music mainMenuCancion;
    private Sound clickSound;

    public MainMenuScreen(AmongUsGame game) {
        this.game = game;
        this.mainMenuCancion = Gdx.audio.newMusic(Gdx.files.internal("sounds/menu_tema.mp3"));
        this.clickSound = Gdx.audio.newSound(Gdx.files.internal("sounds/sonidoClick.mp3"));

        // Crear Escenario
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        // Cargar imagen de fondo
        if (Gdx.files.internal("menu_bg.png").exists()) {
            background = new Texture(Gdx.files.internal("menu_bg.png"));
        } else if (Gdx.files.internal("libgdx.png").exists()) {
            background = new Texture(Gdx.files.internal("libgdx.png"));
        } else {
            Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            p.setColor(0.06f, 0.06f, 0.06f, 1);
            p.fill();
            background = new Texture(p);
            p.dispose();
        }

        // Crear Skin y estilos de Interfaz
        skin = new Skin();
        BitmapFont font = new BitmapFont();
        skin.add("default-font", font);

        // crear formato de boton
        Pixmap pix = new Pixmap(200, 50, Pixmap.Format.RGBA8888);
        pix.setColor(1, 1, 1, 1);
        pix.fill();
        skin.add("white", new Texture(pix));
        pix.dispose();

        // Crear Estilo para botones
        TextButton.TextButtonStyle tstyle = new TextButton.TextButtonStyle();
        tstyle.up = skin.newDrawable("white", Color.DARK_GRAY);
        tstyle.down = skin.newDrawable("white", Color.DARK_GRAY);
        tstyle.over = skin.newDrawable("white", Color.LIGHT_GRAY);
        tstyle.font = font;
        skin.add("default", tstyle);

        // Crear una tabla
        Table table = new Table();
        table.setFillParent(true);
        table.center();

        // Crear los botones del menu principal
        TextButton btnPlay = new TextButton("Jugar", skin);
        btnPlay.setColor(Color.BLUE);
        TextButton btnHow = new TextButton("Cómo jugar", skin);
        btnHow.setColor(Color.RED);
        TextButton btnAbout = new TextButton("Acerca de", skin);
        btnAbout.setColor(Color.YELLOW);
        TextButton btnExit = new TextButton("Salir", skin);
        
        // Añadirlos a la tabla
        table.add().expandY().row();
        table.add(btnPlay).width(220).pad(8).row();
        table.add(btnHow).width(220).pad(8).row();
        table.add(btnAbout).width(220).pad(8).row();
        table.add(btnExit).width(220).pad(8).row();
        
        // Añadir Tabla a la escena
        stage.addActor(table);

        // Listeners de botones Jugar, Como jugar, Acerca de y Salir
        btnPlay.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                clickSound.play();
                game.setScreen((Screen) new PlayChoiceScreen(game));
                dispose();
            }
        });

        btnHow.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                clickSound.play();
                showMessage("Como jugar:\nUsa WASD para moverte\nInteractuar: E      Eliminar Jugador: F\nReportar: R\nObjetivos: \n- Cumple las tareas y descubre al impostor\n- Elimina a los jugadores tacticamente como impostor");
            }
        });

        btnAbout.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                clickSound.play();
                showMessage("Among Us - Java 2.0.2.6\nAutores: Daniel Villalba Santamaria - David Ezagui\nRayc Yanez - Ruben Garcia - Felix Figuera\nLibrerias: libGDX 1.14 - Kryonet");
            }
        });

        btnExit.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                clickSound.play();
                Gdx.app.exit();

            }
        });
    }

    // Muestra el cuadro de dialogo para la instrucciones y acerca de 
    private void showMessage(String text) {

        // Crear la tabla
        Table dialog = new Table(skin);
        // Asignar Estilo
        dialog.setBackground(skin.newDrawable("white", Color.TEAL));
        dialog.setSize(420, 200);
        //Estilo del texto "Cerrar" en el cuadro de dialogo
        Label.LabelStyle ls = new Label.LabelStyle(skin.getFont("default-font"), Color.WHITE);
        Label lbl = new Label(text, ls);
        lbl.setWrap(true);

        // Crear el boton y su listener
        TextButton close = new TextButton("Cerrar", skin);
        close.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialog.remove();
            }
        });
        // añadir el boton de dialogo a la tabla
        dialog.add(lbl).width(380).pad(12).row();
        dialog.add(close).pad(8);
        dialog.setPosition((stage.getViewport().getWorldWidth() - dialog.getWidth()) / 2,
                (stage.getViewport().getWorldHeight() - dialog.getHeight()) / 2);
        
        // añadir el cuadro de dialogo a la escena        
        stage.addActor(dialog);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        // Dibujar Escena
        stage.getBatch().begin();
        stage.getBatch().draw(background, 0, 0, stage.getViewport().getWorldWidth(), stage.getViewport().getWorldHeight());
        stage.getBatch().end();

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
        if (background != null) background.dispose();
        if (mainMenuCancion != null) mainMenuCancion.dispose();
        // Borra los recurso al cambiar de pantalla
    }

    @Override
    public void show() {
        // reproduce la cancion del menu principal en bucle
        if (!mainMenuCancion.isPlaying()) {
            mainMenuCancion.setLooping(true);
            mainMenuCancion.play();
        }
    }
}
