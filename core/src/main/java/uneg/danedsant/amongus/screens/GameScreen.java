package uneg.danedsant.amongus.screens;

import java.util.HashMap;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;

import uneg.danedsant.amongus.AmongUsGame;
import uneg.danedsant.amongus.entities.Player;
import uneg.danedsant.amongus.map.MapManager;
import uneg.danedsant.amongus.map.TaskDefinition;
import uneg.danedsant.amongus.network.Network;

public class GameScreen implements Screen {

    // Rutas de Imagenes
    private final String RUTA_BTN_USAR     = "ui/boton_usar.png"; 
    private final String RUTA_BTN_MATAR    = "ui/boton_eliminar.png";
    private final String RUTA_BTN_REPORTAR = "ui/boton_reportar.png";

    // Sonidos
    private Sound sonidoMatar;
    private Sound sonidoUsar;
    private Sound sonidoReportar;

    // Juego y camara
    private AmongUsGame game;
    private OrthographicCamera camera;
    private MapManager mapManager;
    
    // Jugadores
    private Player myPlayer;
    private Map<Integer, Player> otherPlayers = new HashMap<>();

    // Interfaz
    private Stage uiStage;
    private Skin skin;
    
    // Barra de tareas
    private ProgressBar totalProgressBar;
    private Label progressLabel;
    
    // Botones
    private ImageButton btnUse;
    private ImageButton btnKill;
    private ImageButton btnReport;
    
    // Textura de botones
    private Texture btnUseTexture;
    private Texture btnKillTexture;
    private Texture btnReportTexture;

    // Tareas
    private Array<TaskDefinition> myTasks; 
    private Map<Integer, Label> taskLabels = new HashMap<>(); 
    private TaskDefinition currentTask; 
    
    // objetivo de Asesinato y rango de accion
    private Player killTarget; 
    private float actionRange = 60f; 

    // actualizaciones
    private float timeSinceLastUpdate = 0;
    private static final float UPDATE_INTERVAL = 0.05f;

    public GameScreen(AmongUsGame game) {
        this.game = game;
        this.sonidoMatar = Gdx.audio.newSound(Gdx.files.internal("sounds/matar_sonido.mp3"));
        this.sonidoReportar = Gdx.audio.newSound(Gdx.files.internal("sounds/reportar_sonido.mp3"));
        this.sonidoUsar = Gdx.audio.newSound(Gdx.files.internal("sounds/tarea_sonido.mp3"));        
        
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 480);
        // limitar la cantidad de vision del mapa al jugador 
        camera.zoom = 0.5f;

        try {
            mapManager = new MapManager(); 
        } catch (Exception e) {
            System.out.println("Error cargando el mapa: " + e.getMessage());
        }

        // Obtener color del jugador 
        String myColor = "Blanco"; //seguridad por si el color no esta en la lista, aunque si deberia estar siempre por el servidor
        if (game.latestPlayerList != null) {
            for (Network.PlayerInfo info : game.latestPlayerList.players) {
                if (info.id == game.myId) {
                    myColor = info.color;
                    break;
                }
            }
        }
        if (myColor.equals("Blanco")) myColor = getColorById(game.myId);

        // Crear al jugador con su color asignado
        myPlayer = new Player(400, 300, myColor);
        
        // Metodo para obtener el rol asignado
        // el rol esta guardado en game de la clase AmongUsGame, asignado por el servidor
        if (game.myRole != null) {
            myPlayer.setRole(game.myRole);
            System.out.println("JUEGO INICIADO CON ROL: " + game.myRole);
        } else {
            myPlayer.setRole("TRIPULANTE");
        }

        // si se cargo un mapa 
        if (mapManager != null) {
            myTasks = mapManager.getRandomTasks(4);
        } else {
            myTasks = new Array<>();
        }

        // Dibujar la Interfaz
        setupUI();
    }

    // Vincula colores a un id
    private String getColorById(int id) {
        String[] colors = {"Rojo", "Azul", "Verde", "Rosa", "Naranja", "Amarillo", "Negro", "Blanco", "Morado", "Marron", "Cian", "Lima"};
        return colors[Math.abs(id) % colors.length];
    }

    // Dibuja la Interfaz
    private void setupUI() {

        // crear escena de la interfaz
        uiStage = new Stage(new FitViewport(800, 480));
        skin = new Skin();
        
        // Colores de la barra de tarea
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE); pixmap.fill();
        skin.add("white", new Texture(pixmap));
        pixmap.setColor(Color.GREEN); pixmap.fill();
        skin.add("green", new Texture(pixmap));
        pixmap.setColor(Color.DARK_GRAY); pixmap.fill();
        skin.add("gray", new Texture(pixmap));
        
        // Fuente del texto
        BitmapFont font = new BitmapFont();
        skin.add("default-font", font);

        // Estilo de texto
        Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.WHITE);
        
        // Estilo de la Barra de Tareas
        ProgressBar.ProgressBarStyle progressBarStyle = new ProgressBar.ProgressBarStyle();
        progressBarStyle.background = skin.newDrawable("gray");
        progressBarStyle.knobBefore = skin.newDrawable("green");
        progressBarStyle.background.setMinHeight(20);
        progressBarStyle.knobBefore.setMinHeight(20);

        // Intertaz de Barra y Tareas
        Table topTable = new Table();
        topTable.setFillParent(true);
        topTable.top().left().pad(10);

        // Texto de la Barra de Progreso
        progressLabel = new Label("Progreso Total:", labelStyle);

        // Crear la barra de tareas con su estilo
        totalProgressBar = new ProgressBar(0, 100, 1, false, progressBarStyle);
        totalProgressBar.setValue(0);
        
        // añadir la barra y su texto a la tabla
        topTable.add(progressLabel).left().row();
        topTable.add(totalProgressBar).width(300).padBottom(20).left().row();

        // Lista de tareas
        Label taskTitle = new Label("TAREAS:", labelStyle);
        taskTitle.setColor(Color.YELLOW);
        topTable.add(taskTitle).left().padBottom(5).row();

        // obtener las tareas del jugador y mostrarlas
        for (TaskDefinition task : myTasks) {
            Label l = new Label("- " + task.name, labelStyle);
            taskLabels.put(task.id, l);
            topTable.add(l).left().padBottom(2).row();
        }

        // añadir barra de tareas a la escena
        uiStage.addActor(topTable);

        // Cargar Texturas de Botones Usar, Matar y Reportar
        try {
            btnUseTexture = new Texture(Gdx.files.internal(RUTA_BTN_USAR));
        } catch (Exception e) {
            System.err.println("ERROR: No se encontro " + RUTA_BTN_USAR);
            btnUseTexture = createDebugTexture(Color.YELLOW);
        }

        try {
            btnKillTexture = new Texture(Gdx.files.internal(RUTA_BTN_MATAR));
        } catch (Exception e) {
            System.err.println("ERROR: No se encontro" + RUTA_BTN_MATAR);
            btnKillTexture = createDebugTexture(Color.RED);
        }

        try {
            btnReportTexture = new Texture(Gdx.files.internal(RUTA_BTN_REPORTAR));
        } catch (Exception e) {
            System.err.println("ERROR: No se encontro " + RUTA_BTN_REPORTAR);
            btnReportTexture = createDebugTexture(Color.ORANGE);
        }

        // Crear Botones y asignarles la textura
        btnUse = createActionButton(btnUseTexture);
        btnKill = createActionButton(btnKillTexture);
        btnReport = createActionButton(btnReportTexture);

        // Listeners de los botones de accion
        btnUse.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                 executeTask(); 
                }
        });
        btnKill.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                 executeKill(); 
                }
        });
        btnReport.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                 executeReport(); 
                }
        });

        // Tabla de botones de controles, 
        Table controlsTable = new Table();
        controlsTable.setFillParent(true);
        controlsTable.bottom().right().pad(20); 
        
        // añadir botones a la tabla
        controlsTable.add(btnReport).size(80, 80).padRight(10);
        controlsTable.add(btnUse).size(80, 80).padRight(10);
        controlsTable.add(btnKill).size(80, 80);

        // añadir controles de accion a la interfaz
        uiStage.addActor(controlsTable);
        
        pixmap.dispose();
    }

    // textura de prueba 
    private Texture createDebugTexture(Color color) {
        Pixmap p = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        p.setColor(color); p.fill();
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    // Crea el boton de la accion
    private ImageButton createActionButton(Texture tex) {
        ImageButton btn = new ImageButton(new TextureRegionDrawable(new TextureRegion(tex)));
        btn.setVisible(false); 
        return btn;
    }

    // Ejecutar Tarea
    private void executeTask() {
        sonidoUsar.play();
        // si no hay tarea no hace nada
        if (currentTask == null) return;
        // marcar la tarea como completada
        Label l = taskLabels.get(currentTask.id);
        if (l != null) {
            l.setColor(Color.GRAY);
            l.setText(l.getText() + " (Completado)");
        }
        
        // Si es TRIPULANTE, envia un paquete para que la barra suba para todos
        if ("TRIPULANTE".equals(myPlayer.getRole())) {
            game.client.sendTCP(new Network.PacketTaskCompleted());
        } else {
            // Si soy IMPOSTOR, completa la tarea pero no manda nada al servidor
            System.out.println("Tarea falsa completada");
        }

        myTasks.removeValue(currentTask, true);
        currentTask = null;
        btnUse.setVisible(false);
    }

    private void executeKill() {
        sonidoMatar.play();
        
        // Comprobar si el jugador objetivo se puede asesinar
        if (killTarget != null && !killTarget.isDead) {

            // ID del jugador para informar al servidor quien fue asesinado
            int targetId = -1; // el objetivo es -1 antes de ver si es posible asesinarlo

            // Buscar al jugador objetivo por su ID
            for (Map.Entry<Integer, Player> entry : otherPlayers.entrySet()) {
                if (entry.getValue() == killTarget) {
                    targetId = entry.getKey();
                    break;
                }
            }
            
            // Matar al jugador
            killTarget.kill();
            myPlayer.x = killTarget.x;
            myPlayer.y = killTarget.y;

            // Informar al servidor el asesinato

            // si hubo un objetivo asesinado
            if (targetId != -1) {
            Network.PacketPlayerKilled packet = new Network.PacketPlayerKilled();
            packet.victimId = targetId;
            // enviar el paquete
            game.client.sendTCP(packet);
        }   
            // limpiar objetivo
            killTarget = null;
            System.out.println("Asesinato realizado, informando al servidor");
        }
    }

    // Metodo para ejecutar el reporte
    private void executeReport() {
        sonidoReportar.play();
        System.out.println("Enviando reporte al servidor");
        
        // Ocultar el boton de reportar 
        btnReport.setVisible(false); 
        
        // enviar el paquete del reporte
        Network.PacketReportBody pkt = new Network.PacketReportBody();
        pkt.reporterId = game.myId;
        game.client.sendTCP(pkt);
    }

    // Metodo para activar la pantalla de votacion
    public void onBodyReported(int reporterId) {
        System.out.println("Aviso, el jugador " + reporterId + " reporto un cuerpo");
        
        // Detener al jugador para cambiar a la reunion
        myPlayer.setMovement(0, 0);
        
        // Cambio de pantalla a la Votacion VotacionScreen
        game.setScreen(new ReunionScreen(game, reporterId));
    }

    // Metodo actualizar el porcentaje de la barra de tareas
    public void syncTaskProgress(float percentage) {
        // actualizar el porcentaje de la barra
        totalProgressBar.setValue(percentage);
        
        // si la barra en la interfaz contiene un valor se actualiza
        if (progressLabel != null) {                    // casteo para mostrarlo como entero
            progressLabel.setText("Progreso Total: " + (int)percentage + "%");
        }
        System.out.println("El progreso es: " + percentage + "%");
    }

    //Metodo para actualizar al jugador expulsado
    public void playerEjected(int ejectedId) {

        // si el cliente es el jugador expulsado
        if (ejectedId == game.myId) {
            myPlayer.kill(); // matarlo
            myPlayer.isEjected = true; // marcarlo como expulsado

            // si otro jugador es el expulsado 
        } else if (otherPlayers.containsKey(ejectedId)) {
            Player p = otherPlayers.get(ejectedId);
            p.kill(); // Mata al jugador
            p.isEjected = true; // Marca como expulsado
        }
    }

    public void cleanDeadBodies() {
        // Si un jugador fue asesinado marcarlo como expulsado para poder borrar su textura
        // si se es el jugador asesinado
        if (myPlayer.isDead) {
            myPlayer.isEjected = true;
        }
        
        // Si otros jugadores son asesinados marcarlos
        for (Player p : otherPlayers.values()) {
            if (p.isDead) {
                p.isEjected = true;
            }
        }
        System.out.println("Borradas texturas de personajes muertos");
    }

    // Actualizar movimento de jugadores remotos
    public void updatePlayer(int id, float x, float y, boolean isMoving) {
        // si es el jugador local no hace nada
        if (id == game.myId) return;

        //  Si hay otros jugadores 
        if (otherPlayers.containsKey(id)) {
            // obtener su id
            Player p = otherPlayers.get(id);
            // si no esta muerto muestra sus movimientos
            if (!p.isDead) {
                p.setMovement(x - p.x, y - p.y);
                p.x = x;
                p.y = y;
            }
        } else { 
            // Si no hay jugadores en la lista
            String colorName = "Blanco";
            boolean found = false;
            
            // Obtener la lista actualizada y crear al nuevo Jugador 
            if (game.latestPlayerList != null) {
                for (Network.PlayerInfo info : game.latestPlayerList.players) {
                    if (info.id == id) {
                        colorName = info.color;
                        found = true;
                        break;
                    }
                }
            }
            if (!found) colorName = getColorById(id);
            Player newPlayer = new Player(x, y, colorName);
            otherPlayers.put(id, newPlayer);
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        handleInput(delta);
        checkInteractionLogic(); 
        
        myPlayer.update(delta);
        for (Player p : otherPlayers.values()) p.update(delta);

        camera.position.set(myPlayer.x + 16, myPlayer.y + 16, 0);
        camera.update();

        if (mapManager != null) mapManager.render(camera);

        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();
        for (Player p : otherPlayers.values()) if (p.isDead) p.draw(game.batch);
        for (Player p : otherPlayers.values()) if (!p.isDead) p.draw(game.batch);
        myPlayer.draw(game.batch);
        game.batch.end();

        uiStage.act(delta);
        uiStage.draw();

        sendMovementNetwork(delta);
    }

    // Comprobar Si se pueden realizar acciones
    private void checkInteractionLogic() {

        //  Completar Tareas
        // Si el mapa esta activo comprueba si las posiciones del personaje coinciden con la colision de la tarea
        if (mapManager != null) {
            Rectangle playerRect = new Rectangle(myPlayer.x, myPlayer.y, 32, 32);
            TaskDefinition nearbyTask = mapManager.checkTaskCollision(playerRect, myTasks);
            if (nearbyTask != null) {
                currentTask = nearbyTask;
                btnUse.setVisible(true);
            } else {
                currentTask = null;
                btnUse.setVisible(false);
            }
        }

        // Asesinar
        killTarget = null;
        boolean canKill = false;
        
        // Verificamos el rol del jugador
        if ("IMPOSTOR".equals(myPlayer.getRole()) && !myPlayer.isDead) {
            // hace visible boton de matar si se es impostor
            btnKill.setVisible(true); 
            
            // calcular  al jugador mas cercano para matar
            float closestDst = actionRange;
            for (Player p : otherPlayers.values()) {
                // si el jugador no esta muerto comparar su distancia
                if (!p.isDead) { 
                    float dst = Vector2.dst(myPlayer.x, myPlayer.y, p.x, p.y);
                    
                    // si la distancia entre ambos jugadores  es menor al rango de accion, marcar como objetivo
                    if (dst < closestDst) {
                        closestDst = dst;
                        killTarget = p;
                    }
                }
            }
            
            // Si hay objetivo, permitir asesinar
            if (killTarget != null) {
                canKill = true;
                btnKill.setColor(1, 1, 1, 1f); // Boton Visible
            } else { /// si no el boton no 
                btnKill.setColor(1, 1, 1, 0.2f); // Boton con la opacidad minima
            }
        } else {
            btnKill.setVisible(false); // Si no se es impostor el boton esta oculto
        }

        // Reportar
        boolean canReport = false;
        for (Player p : otherPlayers.values()) {
            if (p.isDead) {
                float dst = Vector2.dst(myPlayer.x, myPlayer.y, p.x, p.y);
                if (dst < actionRange) {
                    canReport = true;
                    btnReport.setColor(1, 1, 1, 1f); // colocar la opacidad del boton al 100%
                    break;
                }else {
                    btnReport.setColor(1, 1, 1, 0.2f); // Mantener el boton la con opacidad al 100%
                }
            }
            btnReport.setVisible(true); // Hacer el boton visible
        }
        // Si el jugador esta muerto, obviamente no puede reportar
        if (myPlayer.isDead) canReport = false;
        btnReport.setVisible(canReport);
    }

    // control de movieentos
    private void handleInput(float delta) {
        if (myPlayer.isDead) return; 

        float speed = 150f * delta;
        float dx = 0, dy = 0;

        // detecta teclas de movimiento
        if (Gdx.input.isKeyPressed(Input.Keys.W)) dy += speed;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) dy -= speed;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) dx -= speed;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) dx += speed;

        // detecta clicks en la pantalla
        if (Gdx.input.isTouched()) {
            Vector3 uiTouch = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            uiStage.getCamera().unproject(uiTouch);
            if (uiStage.hit(uiTouch.x, uiTouch.y, true) == null) {
                Vector3 worldTouch = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
                camera.unproject(worldTouch);
                if (worldTouch.x > myPlayer.x + 10) dx = speed;
                if (worldTouch.x < myPlayer.x - 10) dx = -speed;
                if (worldTouch.y > myPlayer.y + 10) dy = speed;
                if (worldTouch.y < myPlayer.y - 10) dy = -speed;
            }
        }

        // verifica colisiones
        if (mapManager != null) {
            if (!mapManager.checkCollision(myPlayer.x + dx + 8, myPlayer.y, 16, 10)) myPlayer.x += dx;
            if (!mapManager.checkCollision(myPlayer.x + 8, myPlayer.y + dy, 16, 10)) myPlayer.y += dy;
        } else {
            myPlayer.x += dx;
            myPlayer.y += dy;
        }
        // Mover al personaje
        myPlayer.setMovement(dx, dy);
        
        // Teclas de las Acciones, E tareas, F Matar y R Reportar
        if (Gdx.input.isKeyJustPressed(Input.Keys.F) && killTarget != null) executeKill();
        if (Gdx.input.isKeyJustPressed(Input.Keys.R) && btnReport.isVisible()) executeReport();
        if (Gdx.input.isKeyJustPressed(Input.Keys.E) && currentTask != null) executeTask();
    }

    // Envia movimientos al servidor constantemente
    private void sendMovementNetwork(float delta) {
    
        timeSinceLastUpdate += delta;
        if (timeSinceLastUpdate >= UPDATE_INTERVAL) {
            // Crear paquete con movimiento del jugador
            Network.PlayerMovement msg = new Network.PlayerMovement();
            msg.x = myPlayer.x;
            msg.y = myPlayer.y;
            msg.isMoving = myPlayer.isMoving();
            game.client.sendTCP(msg);
            timeSinceLastUpdate = 0;
        }
    }

    // actualiza a un jugador muerto
    public void playerKilled(int victimId) {
    // Si la victima es el cliente local
    if (victimId == game.myId) {
        myPlayer.kill(); // mata al jugador local
        System.out.println("Te han Matao :( ");
    } 
    // Si la victima es otro jugador
    else if (otherPlayers.containsKey(victimId)) {
        otherPlayers.get(victimId).kill(); // mata a jugadores remotos
        System.out.println("Mataron al jugador: " + victimId);
    }
}

    @Override
    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
        uiStage.getViewport().update(width, height, true);
    }

    @Override public void show() { 
        Gdx.input.setInputProcessor(uiStage); 
        
    }
    @Override public void pause() { }
    @Override public void resume() { }
    @Override public void hide() { }

    @Override
    public void dispose() {
        if (myPlayer != null) myPlayer.dispose();
        for (Player p : otherPlayers.values()) p.dispose();
        if (mapManager != null) mapManager.dispose();
        if (uiStage != null) uiStage.dispose();
        if (skin != null) skin.dispose();
        if (btnUseTexture != null) btnUseTexture.dispose();
        if (btnKillTexture != null) btnKillTexture.dispose();
        if (btnReportTexture != null) btnReportTexture.dispose();
    }
}
