package uneg.danedsant.amongus.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;

import uneg.danedsant.amongus.AmongUsGame;
import uneg.danedsant.amongus.network.Network;

public class ReunionScreen extends ScreenAdapter {
    private AmongUsGame game;
    private Stage stage;
    private Skin skin;
    //fondo
    private Texture background;
    private Image imagenFondo;
    
    
    private Label timerLabel;
    private Label chatHistory;
    private TextField chatInput;
    private ScrollPane chatScroll;
    private TextButton btnSkip;
    
    // Textura de Boton de Expulsar
    private Texture btnExpulsarTexture;
    
    // Logica
    private float timeLeft = 15f; 
    private boolean hasVoted = false; 
    private int reporterId;
    
    // Lista para controlar todos los botones de voto y opacarlos juntos
    private Array<ImageButton> voteButtonsList = new Array<>();

    public ReunionScreen(AmongUsGame game, int reporterId) {
        this.game = game;
        this.reporterId = reporterId;
        this.background = new Texture(Gdx.files.internal("fondo_espacio.png"));
    }

    @Override
    public void show() {
        stage = new Stage(new FitViewport(800, 600));
        Gdx.input.setInputProcessor(stage);

        // Fondo 
        this.imagenFondo = new Image(background);
        imagenFondo.setFillParent(true);
        stage.addActor(imagenFondo);
        
        // Estilos de texto
        skin = new Skin();
        BitmapFont font = new BitmapFont();
        skin.add("default-font", font);

        
        Pixmap pix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pix.setColor(Color.WHITE);
        pix.fill();
        skin.add("white", new Texture(pix));
        pix.dispose();

        // Estilos para los textos
        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        labelStyle.fontColor = Color.WHITE;
        skin.add("default", labelStyle);

        //Estilo para los botones de texto
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = skin.newDrawable("white", Color.DARK_GRAY);
        textButtonStyle.down = skin.newDrawable("white", Color.GRAY);
        textButtonStyle.font = font;
        skin.add("default", textButtonStyle);

        // Estilo del campo de texto del chat
        TextField.TextFieldStyle textFieldStyle = new TextField.TextFieldStyle();
        textFieldStyle.font = font;
        textFieldStyle.fontColor = Color.WHITE;
        textFieldStyle.background = skin.newDrawable("white", Color.NAVY);
        textFieldStyle.cursor = skin.newDrawable("white", Color.RED);
        skin.add("default", textFieldStyle);

        // Estilos para el ScrollPane
        ScrollPane.ScrollPaneStyle scrollStyle = new ScrollPane.ScrollPaneStyle();
        scrollStyle.background = skin.newDrawable("white", new Color(0.1f, 0.1f, 0.1f, 0.8f));
        skin.add("default", scrollStyle);
        

        // Cargar textura del boton de expulsar
        String rutaBtn = "ui/boton_expulsar.png";
        try {
            btnExpulsarTexture = new Texture(Gdx.files.internal(rutaBtn));
        } catch (Exception e) {
            // cargar textura de prueba por si no encuentra la imagen en la ruta
            System.err.println("ERROR: No se encontro " + rutaBtn);
            btnExpulsarTexture = createDebugTexture(Color.RED);
        }
        // Tabla del contador
        Table rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.pad(20);
        stage.addActor(rootTable);

        // Texto del Contador
        timerLabel = new Label("Tiempo: 15", skin);
        timerLabel.setFontScale(1.5f);
        timerLabel.setColor(Color.RED);
        // añadir contador a la tabla
        rootTable.add(timerLabel).top().center().padBottom(20).row();

        // Tabla de Personajes
        Table gridTable = new Table();
        int columns = 4; 
        int count = 0;
        
        // Ver si un jugador esta muerto
        boolean estoyMuerto = false;
        if (game.latestPlayerList != null) {
            for (Network.PlayerInfo p : game.latestPlayerList.players) {
                if (p.id == game.myId && p.isDead) estoyMuerto = true;
            }
        }
        
        if (estoyMuerto) hasVoted = true; // Si el cliente esta muerto, se le desactiva el voto
        
        if (game.latestPlayerList != null) {
            for (final Network.PlayerInfo player : game.latestPlayerList.players) {
                
                // tabla para representar a un jugador en la pantalla de votacion
                Table playerCard = new Table();
                Image playerIcon = new Image(game.getPlayerTexture(player.color)); 
                Label nameLabel = new Label(player.name, skin);
                
                // añadir textura del jugador y nombre a la tabla
                playerCard.add(playerIcon).size(50, 50).row();
                playerCard.add(nameLabel).padBottom(5).row();
                
                // Si el jugador esta muerto muestra texto 
                if (player.isDead) {
                    Label deadLabel = new Label("[ Muerto ]", skin);
                    deadLabel.setColor(Color.RED);
                    playerCard.add(deadLabel).height(32);
                } else {
                    // si esta vivo se coloca el boton para votar
                    ImageButton btnVote = new ImageButton(new TextureRegionDrawable(new TextureRegion(btnExpulsarTexture)));
                    voteButtonsList.add(btnVote); 
                    
                    // Si esta muerto no permite votar
                    if (estoyMuerto) {
                        btnVote.setColor(1, 1, 1, 0.4f);
                        btnVote.setTouchable(Touchable.disabled);
                    }
                    // Listener del Boton
                    btnVote.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            if (hasVoted) return; 
                            enviarVoto(player.id);
                        }
                    });
                    playerCard.add(btnVote).size(120, 45); 
                }
                
                gridTable.add(playerCard).pad(10);
                count++;
                if (count % columns == 0) gridTable.row();
            }
        }
        
        rootTable.add(gridTable).top().center().row();
        
        // Boton de omitir
        btnSkip = new TextButton("Omitir Voto", skin);
        if (estoyMuerto) {
            btnSkip.setColor(1, 1, 1, 0.4f);
            btnSkip.setTouchable(Touchable.disabled);
        }
        // añadir boton a la tabla
        rootTable.add(gridTable).expand().center().row();
        
        // Listener del boton omitir
        btnSkip = new TextButton("Omitir Voto", skin);
        btnSkip.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (hasVoted) return;
                enviarVoto(-1); // -1 para el voto omitido
            }
        });
        rootTable.add(btnSkip).padBottom(20).row();

        // Chat
        Table chatTable = new Table();
        
        chatHistory = new Label("REUNION\n", skin);
        chatHistory.setWrap(true);
        chatHistory.setAlignment(Align.topLeft);
        
        chatScroll = new ScrollPane(chatHistory, skin);

        chatInput = new TextField("", skin);
        chatInput.setMessageText("Escribe y pulsa Enter para enviar...");
        
        // Listener para detectar la tecla Enter
        chatInput.setTextFieldListener(new TextField.TextFieldListener() {
            @Override
            public void keyTyped(TextField textField, char c) {
                //  Si el jugador apreta enter, envia el mensaje
                if (c == '\r' || c == '\n') {
                    String texto = chatInput.getText().trim();
                    if (!texto.isEmpty()) {
                        Network.PacketChatMessage msg = new Network.PacketChatMessage();
                        msg.senderId = game.myId;
                        msg.message = texto;
                        game.client.sendTCP(msg);
                        
                        chatInput.setText(""); // Limpiar la caja de texto
                    }
                }
            }
        });
        
        // Agregamos a la tabla del chat
        chatTable.add(chatScroll).width(600).height(120).padBottom(10).row();
        chatTable.add(chatInput).width(600); // anchura de caja de texto
        
        rootTable.add(chatTable).bottom().center();
    }

    // Metodo para enviar el voto al servidor y actualizar la interfaz
    private void enviarVoto(int votedId) {
        hasVoted = true;
        System.out.println("Voto registrado por ID: " + votedId);
        
        // Enviar paquete al servidor
        Network.PacketCastVote pkt = new Network.PacketCastVote();
        pkt.voterId = game.myId;
        pkt.votedId = votedId;
        game.client.sendTCP(pkt);
        
        // Bajar la opacidad todos los botones
        for (ImageButton btn : voteButtonsList) {
            btn.setColor(1, 1, 1, 0.4f); // Opacidad al 40%
            btn.setTouchable(Touchable.disabled); // Desactiva los clics
        }
        
        // Apagar visualmente el botón de Saltar
        btnSkip.setColor(1, 1, 1, 0.4f);
        btnSkip.setTouchable(Touchable.disabled);
    }

    // Textura temporal
    private Texture createDebugTexture(Color color) {
        Pixmap p = new Pixmap(64, 32, Pixmap.Format.RGBA8888);
        p.setColor(color); p.fill();
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    // Metodo para agregar texto al historial del chat
    public void recibirMensaje(String senderName, String message) {
        String textoActual = chatHistory.getText().toString();
        String nuevoMensaje = "\n[" + senderName + "]: " + message;
        
        chatHistory.setText(textoActual + nuevoMensaje);
        
        // Bajar al ultimo mensaje
        chatScroll.layout();
        chatScroll.scrollTo(0, 0, 0, 0); 
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1); 
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (timeLeft > 0) {
            timeLeft -= delta;
            timerLabel.setText("Tiempo: " + (int)Math.max(0, timeLeft));
            
            // Si el tiempo llega a 0 cuenta votos
            if (timeLeft <= 0 && game.server != null) {
                game.server.tallyVotes();
                timeLeft = 0;
            }
        }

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
        if (btnExpulsarTexture != null) btnExpulsarTexture.dispose();
    }
}