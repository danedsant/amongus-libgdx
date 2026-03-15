package uneg.danedsant.amongus.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class Player {

    public float x, y; //posicion del jugador
    public int id;  // ID del jugador asignado por el servidor
    private String role = "TRIPULANTE";  // Rol del personaje, es cambiado luego por el servidor
    private String colorName; // color asignado

    // Texturas
    private Texture staticTex; // textura estatica 
    private Texture walkTex1; // textura de caminata 1
    private Texture walkTex2; // textura de caminata 2
    private Texture deadTex;  // textura de muerto
    
    // Animacion de caminar
    private Animation<TextureRegion> walkAnim;
    private float stateTime = 0f;
    
    // Estados
    private boolean moving = false;
    private boolean facingRight = true; 
    public boolean isDead = false; 
    public boolean isEjected = false; // para diferenciar muertos
    public Rectangle bounds; // Colision del personaje
    
    

    public Player(float startX, float startY, String colorName) {
        this.x = startX;
        this.y = startY;
        this.colorName = colorName;
        this.bounds = new Rectangle(x, y, 32, 32);

        String folder = "personajes/";
        
        // Cargar textura del personaje
        try {
            if (Gdx.files.internal(folder + colorName + ".png").exists()) {
                staticTex = new Texture(Gdx.files.internal(folder + colorName + ".png"));
            } 
        } catch (Exception e) {
            // si no consigue la textura del personaje poner un cuadro 
            com.badlogic.gdx.graphics.Pixmap pm = new com.badlogic.gdx.graphics.Pixmap(32, 32, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
            pm.setColor(1, 1, 1, 1); pm.fill();
            staticTex = new Texture(pm);
            pm.dispose();
        }

        // Cargar textura de la Animacion de caminar
        try {
            String path1 = folder + colorName + "_Camina.png";
            if (Gdx.files.internal(path1).exists()) walkTex1 = new Texture(Gdx.files.internal(path1));
            
            String path2 = folder + colorName + "_Camina2.png";
            if (Gdx.files.internal(path2).exists()) walkTex2 = new Texture(Gdx.files.internal(path2));
        } catch (Exception e) { }

        // Cargar Textura de Muerto
        try {
            String deadPath = folder + colorName + "_Muelto.png";
            if (Gdx.files.internal(deadPath).exists()) {
                deadTex = new Texture(Gdx.files.internal(deadPath));
            } else {
                deadTex = staticTex; // Si no hay muerto, usa la normal
            }
        } catch (Exception e) {
            deadTex = staticTex;
        }

        // Configuracion de la animacion de caminar
        Array<TextureRegion> frames = new Array<>();
        //añadir las texturas a la animacion
        frames.add(new TextureRegion(staticTex));
        if (walkTex1 != null) frames.add(new TextureRegion(walkTex1));
        if (walkTex2 != null) frames.add(new TextureRegion(walkTex2));
        
        // Asignar la animacion
        walkAnim = new Animation<>(0.15f, frames, Animation.PlayMode.LOOP);
    }

    // actualiza la posicion de la colision del personaje
    public void update(float delta) {
        if (isDead) return; // si esta muerto no hace nada

        bounds.setPosition(x, y);
        if (moving) {
            stateTime += delta;
        } else {
            stateTime = 0f;
        }
    }

    // Dibuja al jugador
    public void draw(SpriteBatch batch) {

        // Si el jugador ha sido expulsado, no dibujarlo
        if (this.isEjected == true) return; 

        // textura a dibujar
        TextureRegion regionToDraw;

        // Dibujar al personaje junto a su animacion de caminata
        if (isDead) { // si esta muerto no dibuja 
            regionToDraw = new TextureRegion(deadTex);
        } else {
            TextureRegion frame = walkAnim.getKeyFrame(stateTime, true);
            regionToDraw = new TextureRegion(frame);
        }

        // Voltear al personaje cuando cambia de direccion
        // Si mira a la izquierda, voltea horizontalmente la textura del jugador
        if (!facingRight && !regionToDraw.isFlipX()) {
            regionToDraw.flip(true, false);
        } 
        // si vuelve a mira a la derecha se voltea otra vez
        else if (facingRight && regionToDraw.isFlipX()) {
            regionToDraw.flip(true, false);
        }

        // Dibuja al personaje en la posicion
        batch.draw(regionToDraw, x, y, 32, 32);
    }

    // asigna movimiento
    public void setMovement(float dx, float dy) {
        
        // si esta muerto, no se mueve
        if (isDead) {
            this.moving = false;
            return;
        }
        boolean nowMoving = Math.abs(dx) > 0.0001f || Math.abs(dy) > 0.0001f;
        this.moving = nowMoving;
        
        // si la coordenada x es negativa cambia estado a mirando hacia la izquierda
        if (dx > 0.0001f) facingRight = true;
        else if (dx < -0.0001f) facingRight = false;
    }
    
    // cambia estado a muerto
    public void kill() {
        this.isDead = true;
        this.moving = false;
    }

    // Indica si el jugador se esta moviendo
    public boolean isMoving() { 
        return this.moving;
     }

    public void dispose() {
        try {
            if (staticTex != null) staticTex.dispose();
            if (walkTex1 != null) walkTex1.dispose();
            if (walkTex2 != null) walkTex2.dispose();
            if (deadTex != null && deadTex != staticTex) deadTex.dispose();
            // Borrar Texturas al cerrar
        } catch (Exception e) { }
    }

    // set del rol
    public void setRole(String role){ 
        this.role = role; 
    }

    // get del rol
    public String getRole(){ 
        return role; 
    }
    // get del color
    public String getColorName() {
         return colorName; 
        }
}
