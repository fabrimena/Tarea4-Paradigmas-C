// =============================================================================
// CLASE BASE ABSTRACTA PARA FRUTAS
// =============================================================================
package iquick.client.factory;

import iquick.client.Client;
import java.awt.*;

/**
 * Clase abstracta base que define la estructura común para todas las frutas del juego.
 * Implementa el patrón Template Method para el renderizado y proporciona
 * funcionalidad básica compartida por todas las frutas.
 * 
 * Utiliza el patrón Strategy para permitir que cada tipo de fruta
 * implemente su propio comportamiento específico (color, puntaje, etc.).
 */
public abstract class Fruit {
    // Propiedades de posición y estado
    protected double x, y;          // Coordenadas en píxeles
    protected int gridX, gridY;     // Coordenadas en el grid del juego
    protected FruitType type;       // Tipo específico de fruta
    protected boolean active;       // Estado de activación
    protected int size;             // Tamaño de la fruta en píxeles
    
    /**
     * Constructor base para inicializar una fruta.
     * Convierte las coordenadas de grid a coordenadas de pantalla
     * y establece el tamaño basado en el tamaño de celda del cliente.
     * 
     * @param gridX Posición X en el grid
     * @param gridY Posición Y en el grid
     * @param type Tipo de fruta
     */
    public Fruit(int gridX, int gridY, FruitType type) {
        this.gridX = gridX;
        this.gridY = gridY;
        // Convertir coordenadas de grid a píxeles
        this.x = gridX * Client.getCellSize();
        this.y = gridY * Client.getCellSize();
        this.type = type;
        this.active = false;  // Inactiva por defecto
        // Tamaño ligeramente menor que la celda para mejor visualización
        this.size = Client.getCellSize() - 8;
    }
    
    /**
     * Reposiciona la fruta en coordenadas específicas de pantalla.
     * Útil para animaciones o cambios dinámicos de posición.
     */
    public void spawn(double x, double y) {
        this.x = x;
        this.y = y;
    }
    
    /**
     * Copia el estado de otra fruta a esta instancia.
     * Implementa el patrón Prototype de manera simple para sincronización
     * de estado entre diferentes representaciones de la misma fruta.
     * 
     * @param other Fruta de la cual copiar el estado
     */
    public void copyFrom(Fruit other) {
        if (other != null) {
            this.gridX = other.gridX;
            this.gridY = other.gridY;
            this.type = other.type;
            
            boolean wasActive = this.active;
            this.active = other.active;
            
            // Si la otra fruta está activa y esta no lo estaba, reposicionar
            if (other.active && !wasActive) {
                spawn(other.gridX * Client.getCellSize(), other.gridY * Client.getCellSize());
            }
        }
    }
    
    // =============================================================================
    // MÉTODOS ABSTRACTOS - PATRÓN STRATEGY
    // =============================================================================
    
    /**
     * Cada tipo de fruta debe definir su valor en puntos.
     * Permite diferentes sistemas de puntuación por tipo.
     */
    public abstract int getScore();
    
    /**
     * Cada tipo de fruta debe definir su color característico.
     * Permite identificación visual única de cada tipo.
     */
    public abstract Color getColor();
    
    /**
     * Cada tipo de fruta debe definir su indicador textual.
     * Útil para debugging o interfaces de texto.
     */
    public abstract String getTypeIndicator();
    
    // =============================================================================
    // PATRÓN TEMPLATE METHOD PARA RENDERIZADO
    // =============================================================================
    
    /**
     * Método template que define el algoritmo de renderizado.
     * Las subclases pueden sobrescribir pasos específicos sin cambiar
     * la estructura general del proceso de dibujado.
     * 
     * @param g Contexto gráfico para el renderizado
     */
    public void draw(Graphics2D g) {
        if (!active) return;  // No dibujar si está inactiva
        
        // Algoritmo de renderizado en pasos definidos
        drawGlowEffect(g);      // 1. Efecto de brillo
        drawFruitBody(g);       // 2. Cuerpo principal
        drawBorder(g);          // 3. Borde
        drawTypeIndicator(g);   // 4. Indicador de tipo
    }
    
    /**
     * Dibuja un efecto de brillo alrededor de la fruta.
     * Usa el color de la fruta con transparencia para crear el efecto.
     */
    protected void drawGlowEffect(Graphics2D g) {
        Color fruitColor = getColor();
        // Crear color semitransparente para el brillo
        g.setColor(new Color(fruitColor.getRed(), fruitColor.getGreen(), 
                           fruitColor.getBlue(), 100));
        // Dibujar óvalo ligeramente más grande
        g.fillOval((int)x - 2, (int)y - 2, size + 4, size + 4);
    }
    
    /**
     * Dibuja el cuerpo principal de la fruta.
     * Usa el color específico definido por cada subclase.
     */
    protected void drawFruitBody(Graphics2D g) {
        g.setColor(getColor());
        g.fillOval((int)x, (int)y, size, size);
    }
    
    /**
     * Dibuja el borde negro alrededor de la fruta.
     * Proporciona definición visual clara.
     */
    protected void drawBorder(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.drawOval((int)x, (int)y, size, size);
    }
    
    /**
     * Dibuja el indicador de tipo en blanco.
     * Útil para identificar rápidamente el tipo de fruta.
     */
    protected void drawTypeIndicator(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.drawString(getTypeIndicator(), (int)x + size/4, (int)y + size/2);
    }
    
    // =============================================================================
    // GETTERS Y SETTERS
    // =============================================================================
    
    public void setActive(boolean active) { this.active = active; }
    public void setType(FruitType type) { this.type = type; }
    public void setGridPosition(int x, int y) { this.gridX = x; this.gridY = y; }
    public boolean isActive() { return active; }
    public FruitType getType() { return type; }
    public int getGridX() { return gridX; }
    public int getGridY() { return gridY; }
    public double getX() { return x; }
    public double getY() { return y; }
    public int getSize() { return size; }
    
    /**
     * Verifica si esta fruta intersecta con otro objeto rectangular.
     * Utiliza detección de colisión AABB (Axis-Aligned Bounding Box).
     * 
     * @param otherX Coordenada X del otro objeto
     * @param otherY Coordenada Y del otro objeto
     * @param otherSize Tamaño del otro objeto
     * @return true si hay intersección, false en caso contrario
     */
    public boolean intersects(double otherX, double otherY, int otherSize) {
        return x < otherX + otherSize &&        // Borde izquierdo de this < borde derecho de other
               x + size > otherX &&             // Borde derecho de this > borde izquierdo de other
               y < otherY + otherSize &&        // Borde superior de this < borde inferior de other
               y + size > otherY;               // Borde inferior de this > borde superior de other
    }
}