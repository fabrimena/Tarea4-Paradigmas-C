package iquick.client;
import java.awt.*;

/**
 * Clase que representa una plataforma en el juego.
 * Las plataformas pueden ser de diferentes tipos (normal o especial) y tienen
 * funcionalidades como romperse temporalmente y regenerarse.
 */
public class Platform {
    // Coordenadas de la plataforma en la grilla del juego
    private int x, y;
    
    // Estado de la plataforma (rota o no)
    private boolean isBroken = false;
    
    // Tiempo en que se rompió la plataforma (en millisegundos)
    private long brokenTime = 0;
    
    // Tiempo que tarda en regenerarse una plataforma rota (3 segundos)
    private static final long REGENERATION_TIME = 3000;
    
    // Tipo de plataforma (normal o especial)
    private PlatformType type;
    
    /**
     * Constructor principal que acepta coordenadas y tipo de plataforma.
     * @param x Coordenada X en la grilla
     * @param y Coordenada Y en la grilla  
     * @param type Tipo de plataforma (NORMAL o SPECIAL)
     */
    public Platform(int x, int y, PlatformType type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }
    
    /**
     * Constructor de compatibilidad que crea una plataforma normal por defecto.
     * @param x Coordenada X en la grilla
     * @param y Coordenada Y en la grilla
     */
    public Platform(int x, int y) {
        this(x, y, PlatformType.NORMAL);
    }
    
    /**
     * Obtiene el tipo de plataforma.
     * @return El tipo de plataforma (NORMAL o SPECIAL)
     */
    public PlatformType getType() {
        return type;
    }
    
    /**
     * Verifica si la plataforma es especial.
     * @return true si es una plataforma especial, false si es normal
     */
    public boolean isSpecial() {
        return type == PlatformType.SPECIAL;
    }
    
    /**
     * Obtiene la coordenada X en la grilla.
     * @return Coordenada X
     */
    public int getGridX() {
        return x;
    }
    
    /**
     * Obtiene la coordenada Y en la grilla.
     * @return Coordenada Y
     */
    public int getGridY() {
        return y;
    }
    
    /**
     * Convierte la coordenada X de grilla a píxeles.
     * @return Posición X en píxeles
     */
    public int getPixelX() {
        return x * Client.getCellSize();
    }
    
    /**
     * Convierte la coordenada Y de grilla a píxeles.
     * @return Posición Y en píxeles
     */
    public int getPixelY() {
        return y * Client.getCellSize();
    }
    
    /**
     * Marca la plataforma como rota y registra el tiempo actual.
     * La plataforma se regenerará automáticamente después del tiempo establecido.
     */
    public void breakPlatform() {
        isBroken = true;
        brokenTime = System.currentTimeMillis();
    }
    
    /**
     * Verifica si la plataforma está rota.
     * @return true si está rota, false si está intacta
     */
    public boolean isBroken() {
        return isBroken;
    }
    
    /**
     * Actualiza el estado de la plataforma.
     * Si está rota y ha pasado el tiempo de regeneración, la restaura.
     */
    public void update() {
        if (isBroken && System.currentTimeMillis() - brokenTime >= REGENERATION_TIME) {
            isBroken = false;
        }
    }
    
    /**
     * Verifica si esta plataforma intersecta con otro objeto.
     * @param otherX Coordenada X del otro objeto
     * @param otherY Coordenada Y del otro objeto
     * @param otherSize Tamaño del otro objeto
     * @return true si hay intersección, false en caso contrario
     */
    public boolean intersects(double otherX, double otherY, int otherSize) {
        int pixelX = getPixelX();
        int pixelY = getPixelY();
        int cellSize = Client.getCellSize();
        
        // Algoritmo estándar de detección de colisiones AABB (Axis-Aligned Bounding Box)
        return otherX < pixelX + cellSize &&
               otherX + otherSize > pixelX &&
               otherY < pixelY + cellSize &&
               otherY + otherSize > pixelY;
    }
    
    /**
     * Dibuja la plataforma en pantalla según su tipo y estado.
     * @param g Contexto gráfico para dibujar
     */
    public void draw(Graphics2D g) {
        if (!isBroken) {
            // Dibujar según el tipo de plataforma
            switch (type) {
                case NORMAL:
                    // Plataforma normal con color marrón
                    g.setColor(new Color(101, 67, 33));
                    g.fillRect(x * Client.getCellSize(), y * Client.getCellSize(), 
                               Client.getCellSize(), Client.getCellSize());
                    break;
                    
                case SPECIAL:
                    // Plataforma especial con color dorado
                    g.setColor(new Color(255, 215, 0)); // Dorado base
                    g.fillRect(x * Client.getCellSize(), y * Client.getCellSize(), 
                               Client.getCellSize(), Client.getCellSize());
                    
                    // Efecto de brillo interno con transparencia
                    g.setColor(new Color(255, 255, 255, 100));
                    g.fillRect(x * Client.getCellSize() + 2, y * Client.getCellSize() + 2, 
                               Client.getCellSize() - 4, Client.getCellSize() - 4);
                    
                    // Borde especial con color naranja oscuro
                    g.setColor(new Color(255, 140, 0));
                    g.setStroke(new BasicStroke(2));
                    g.drawRect(x * Client.getCellSize(), y * Client.getCellSize(), 
                               Client.getCellSize(), Client.getCellSize());
                    break;
            }
        } else {
            // Dibujar plataforma rota con efecto visual de transparencia
            
            // Color base transparente según el tipo
            Color brokenColor = (type == PlatformType.SPECIAL) ? 
                new Color(255, 215, 0, 100) : new Color(101, 67, 33, 100);
            
            // Contorno de la plataforma rota
            g.setColor(brokenColor);
            g.drawRect(x * Client.getCellSize(), y * Client.getCellSize(), 
                       Client.getCellSize(), Client.getCellSize());
            
            // Overlay rojo semitransparente para indicar que está rota
            g.setColor(new Color(255, 0, 0, 50));
            g.fillRect(x * Client.getCellSize(), y * Client.getCellSize(), 
                       Client.getCellSize(), Client.getCellSize());
        }
    }
}