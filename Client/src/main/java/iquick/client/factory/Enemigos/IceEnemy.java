// ===== IceEnemy.java =====
package iquick.client.factory.Enemigos;
import iquick.client.Client;
import iquick.client.Platform;
import iquick.client.factory.Enemy;
import iquick.client.factory.EnemyType;
import java.awt.*;

/**
 * Enemigo tipo hielo que cae verticalmente desde arriba
 * Acelera por gravedad hasta alcanzar velocidad máxima
 */
public class IceEnemy extends Enemy {
    private double fallSpeed; // Velocidad de caída actual
    
    /**
     * Constructor del enemigo hielo
     * @param x posición inicial en X
     * @param y posición inicial en Y
     */
    public IceEnemy(int x, int y) {
        super(x, y, EnemyType.ICE);
        this.fallSpeed = 0; // Inicia sin velocidad de caída
    }
    
    /**
     * Inicializa el comportamiento específico del hielo
     * Define velocidad reducida y velocidad de caída inicial
     */
    @Override
    protected void initializeSpecificBehavior() {
        // El hielo es 20% más lento que la velocidad base
        this.speed = (baseSpeed * 0.8) * speedMultiplier;
        
        // Velocidad de caída inicial
        fallSpeed = 2.0 * speedMultiplier;
        
        // Determina dirección horizontal inicial (no se usa mucho)
        if (x < Client.getMatrixWidth() * Client.getCellSize() / 2) {
            direction = 1;  // Hacia la derecha
        } else {
            direction = -1; // Hacia la izquierda
        }
    }
    
    /**
     * Actualiza la velocidad del hielo
     */
    @Override
    protected void updateSpeed() {
        this.speed = (baseSpeed * 0.8) * speedMultiplier;
    }
    
    /**
     * Actualiza el movimiento del hielo (solo caída vertical)
     * Simula gravedad con aceleración hasta velocidad máxima
     */
    @Override
    public void updateMovement(Platform[][] platforms) {
        // === ACELERACIÓN POR GRAVEDAD ===
        fallSpeed += 0.8 * speedMultiplier; // Incrementa velocidad de caída
        
        // Limita la velocidad máxima de caída
        if (fallSpeed > 8 * speedMultiplier) {
            fallSpeed = 8 * speedMultiplier;
        }
        
        // === MOVIMIENTO VERTICAL ===
        double newY = y + fallSpeed;
        y = newY; // Actualiza posición Y
        
        // Actualiza posición en la grilla
        gridY = (int)(y / Client.getCellSize());
        
        // === VERIFICACIÓN DE LÍMITES ===
        // Si sale por la parte inferior, desactiva el enemigo
        if (y > Client.getMatrixHeight() * Client.getCellSize()) {
            this.active = false;      // Marca como inactivo
            this.initialized = false; // Marca como no inicializado
        }
    }
    
    /**
     * Dibuja efectos especiales del hielo (múltiples anillos mágicos)
     */
    @Override
    public void drawSpecial(Graphics2D g) {
        // Efecto especial: múltiples círculos concéntricos magenta
        g.setColor(new Color(255, 0, 255, 150)); // Magenta semitransparente
        
        // Dibuja 3 anillos de diferentes tamaños
        for (int i = 0; i < 3; i++) {
            g.drawOval((int)x - i*2, (int)y - i*2, size + i*4, size + i*4);
        }
    }
    
    /**
     * @return Color magenta para identificar al hielo
     */
    @Override
    public Color getEnemyColor() {
        return Color.MAGENTA;
    }
    
    /**
     * @return Indicador "S" (Shard/Fragmento) para el hielo
     */
    @Override
    public String getTypeIndicator() {
        return "S";
    }
}