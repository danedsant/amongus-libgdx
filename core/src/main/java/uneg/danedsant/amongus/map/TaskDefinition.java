package uneg.danedsant.amongus.map;

import com.badlogic.gdx.math.Rectangle;

public class TaskDefinition {
    public int id;           // Identificador de la Tarea
    public String name;      // Nombre de la tarea
    public String type;      // Indica el tipo de propiedad tarea
    public float duration;   // Duracion en segundos que tarda en completarse la tarea
    public Rectangle bounds; // La zona en el mapa donde se encuentra la tarea

    public TaskDefinition(int id, String name, String type, float duration, Rectangle bounds) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.duration = duration;
        this.bounds = bounds;
    }
}

