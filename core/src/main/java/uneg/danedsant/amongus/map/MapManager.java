package uneg.danedsant.amongus.map;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class MapManager {
   
    private TiledMap map;
    private OrthogonalTiledMapRenderer renderer;

    private Array<Rectangle> collisionRects;  // Las colisiones del mapa
    private Array<TaskDefinition> allTasks; //  Las Tareas del mapa
    
    private Rectangle tempRect = new Rectangle();

    public MapManager() {
        //Cargar el mapa .tmx
        try {
            map = new TmxMapLoader().load("levels/mapazo3.tmx");
            renderer = new OrthogonalTiledMapRenderer(map);
            collisionRects = new Array<>();
            allTasks = new Array<>();
            
            parseCollisionLayer();
            parseTaskLayer();
            
        } catch (Exception e) {
            System.err.println("Error: No se pudo cargar el mapa");
            e.printStackTrace();
        }
    }

    // Metodo que obtiene la capa de colisiones del mapa .tmx
    private void parseCollisionLayer() {
        MapLayer layer = map.getLayers().get("Colisiones");

        // Si no existe la capa de colisiones
        if (layer == null) {
            System.out.println("Aviso: No se encontro la capa 'Colisiones' en TMX del mapa");
            return;
        }

        for (RectangleMapObject obj : layer.getObjects().getByType(RectangleMapObject.class)) {
            collisionRects.add(obj.getRectangle());
        }
        System.out.println("Colisiones cargadas: El mapa tiene " + collisionRects.size + " zonas de colision.");
    }

    // Metodo que obtiene las tareas de la capa de tareas del mapa TMX
    private void parseTaskLayer() {
        MapLayer layer = map.getLayers().get("Tareas");
        if (layer == null) {
            System.out.println("Aviso: No se encontro la capa de 'Tareas' en el TMX del mapa");
            return;
        }
        
        // crear un objeto para almacenar las tareas del mapa
        MapObjects objects = layer.getObjects();
        
        for (RectangleMapObject obj : objects.getByType(RectangleMapObject.class)) {
            Rectangle rect = obj.getRectangle();
            
            // Leer las propiedades de la capa de tarea, su id, nombre, tipo, duracion y colision
            int id = obj.getProperties().get("id", -1, Integer.class);
            String name = obj.getProperties().get("nombre", "Tarea Desconocida", String.class);
            String type = obj.getProperties().get("tipo", "generica", String.class);
            float duration = obj.getProperties().get("duracion", 3.0f, Float.class);
            
            // Crear Tarea
            TaskDefinition task = new TaskDefinition(id, name, type, duration, rect);

            //añadirla a la lista
            allTasks.add(task);
        }
        
        System.out.println("Aviso: se han cargado " + allTasks.size + " tareas disponibles.");
    }


    // Obtiene 4 Tareas aleatorias de la lista total
    public Array<TaskDefinition> getRandomTasks(int count) {

        // crear una copia de las tareas para mezclarlas
        Array<TaskDefinition> copy = new Array<>(allTasks);
        copy.shuffle(); // Mezclar aleatoriamente
        
        // arreglo de tareas selecionadas
        Array<TaskDefinition> selected = new Array<>();
        
        // establecer el limite de tareas, count sera de 4 
        int limit = Math.min(count, copy.size);
        
        // añade tareas mezcladas de las lista y las devuelve
        for (int i = 0; i < limit; i++) {
            selected.add(copy.get(i));
        }
        return selected;
    }

    // Verificar si el jugador colisiona con una tarea
    public TaskDefinition checkTaskCollision(Rectangle playerRect, Array<TaskDefinition> myTasks) {
        for (TaskDefinition task : myTasks) {
            if (playerRect.overlaps(task.bounds)) {
                return task;
            }
        }
        return null;
    }

    // Activa la Camara
    public void render(OrthographicCamera camera) {
        if (renderer != null) {
            renderer.setView(camera);
            renderer.render();
        }
    }
    
    // Verifica colisiones
    public boolean checkCollision(float x, float y, float width, float height) {
        tempRect.set(x, y, width, height);
        for (Rectangle wall : collisionRects) {
            if (tempRect.overlaps(wall)) {
                return true;
            }
        }
        return false;
    }

    public void dispose() {
        if (map != null) map.dispose();
        if (renderer != null) renderer.dispose();

    }
}
