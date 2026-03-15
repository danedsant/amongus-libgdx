package uneg.danedsant.amongus.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

import uneg.danedsant.amongus.AmongUsGame;
import uneg.danedsant.amongus.network.Network;

public class ExpulsionScreen extends ScreenAdapter {
    private AmongUsGame game;
    private Stage stage;
    private Skin skin;
    private int ejectedId;
    private boolean eraImpostor;
    private Texture background;
    private Image imagenFondo;

    public ExpulsionScreen(AmongUsGame game, int ejectedId, boolean wasImpostor) {
        this.game = game;
        this.ejectedId = ejectedId;
        this.eraImpostor = wasImpostor;
        this.background = new Texture(Gdx.files.internal("fondo_espacio.png"));

    }

    @Override
    public void show() {
        stage = new Stage(new FitViewport(800, 600));

        // Fondo 
        this.imagenFondo = new Image(background);
        imagenFondo.setFillParent(true);
        stage.addActor(imagenFondo);

        // Skin 
        skin = new Skin();
        BitmapFont font = new BitmapFont();
        font.getData().setScale(1.5f);
        skin.add("default-font", font);
        Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.WHITE);
        skin.add("default", labelStyle);

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        String mainText;
        String subText = "";
        Image playerImage = null;

        // Validar si alguien fue expulsado
        if (ejectedId == -1) {
            mainText = "Nadie fue expulsado";
        } else {
            String playerName = "Desconocido";
            String colorName = "Blanco";

            if (game.latestPlayerList != null) {
                for (Network.PlayerInfo p : game.latestPlayerList.players) {
                    if (p.id == ejectedId) {
                        playerName = p.name;
                        colorName = p.color;
                        break;
                    }
                }
            }

            mainText = playerName + " fue expulsado.";
            subText = playerName + (eraImpostor ? " era un Impostor." : " no era un Impostor.");
            playerImage = new Image(game.getPlayerTexture(colorName));
        }

        // Título principal
        Label lblMain = new Label(mainText, skin);
        lblMain.setAlignment(Align.center);
        table.add(lblMain).padBottom(30).row();

        // Subtitulo del resultado
        if (!subText.isEmpty()) {
            Label lblSub = new Label(subText, skin);
            lblSub.setColor(eraImpostor ? Color.RED : Color.CYAN);
            lblSub.setAlignment(Align.center);
            table.add(lblSub).row();
        }

        // Mostrar la imagen del expulsado
        if (playerImage != null) {
            playerImage.setOrigin(Align.center); // en el centro
            playerImage.setScale(2.0f); // aumentar el tamaño
            table.add(playerImage).size(50, 50).padBottom(30).row();
        }

        // secuencia de expulsion que dura 5 segundos
        stage.getRoot().getColor().a = 0; 
        stage.addAction(Actions.sequence(
            Actions.fadeIn(1f), // entrada
            Actions.delay(4f),    // Se queda por 4 segundos
            Actions.fadeOut(1f),//  desaparece

            // Conjunto de acciones al finalizar la pantalla de expulsion
            Actions.run(() -> {

                // Marcar al jugador asesinado como ejectado para no dibujarlo
                if (game.activeGameScreen != null) {
                    game.activeGameScreen.cleanDeadBodies();
                }    

                // Desaparecer jugadores expulsados para los demas clientes
                if (ejectedId != -1 && game.activeGameScreen != null) {
                    game.activeGameScreen.playerEjected(ejectedId);
                }

                // Volver a la partida despues de la expulsion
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

    @Override public void dispose() { 
        if (stage != null) stage.dispose(); 
    }
}