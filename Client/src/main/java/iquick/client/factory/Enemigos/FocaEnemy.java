// ===== FocaEnemy.java =====
package iquick.client.factory.Enemigos;
import iquick.client.Client;
import iquick.client.Platform;
import iquick.client.factory.Enemy;
import iquick.client.factory.EnemyType;
import java.awt.*;

/**
 * Enemigo tipo foca que se mueve horizontalmente sobre plataformas
 * Cambia de dirección al chocar con obstáculos o detectar bordes
 */
public class FocaEnemy extends Enemy {
    
    /**
     * Constructor del enemigo foca
     * @param x posición inicial en X
     * @param y posición inicial en Y
     */
    public FocaEnemy(int x, int y) {
        super(x, y, EnemyType.FOCA);
    }
    
    /**
     * Inicializa el comportamiento específico de la foca
     * Determina dirección inicial hacia el centro de la pantalla
     */
    @Override
    protected void initializeSpecificBehavior() {
        // Velocidad normal (sin modificadores)
        this.speed = baseSpeed * speedMultiplier;
        
        // Calcula el centro horizontal de la pantalla
        double centerX = Client.getMatrixWidth() * Client.getCellSize() / 2.0;
        
        // Se dirige hacia el centro desde su posición inicial
        if (x < centerX) {
            direction = 1;  // Hacia la derecha
        } else {
            direction = -1; // Hacia la izquierda
        }
    }
    
    /**
     * Actualiza la velocidad de la foca
     */
    @Override
    protected void updateSpeed() {
        this.speed = baseSpeed * speedMultiplier;
    }
    
    /**
     * Actualiza el movimiento de la foca
     * Incluye detección de colisiones y bordes para cambiar dirección
     */
    @Override
    public void updateMovement(Platform[][] platforms) {
        // Calcula nueva posición horizontal
        velX = direction * speed;
        double newX = x + velX;
        
        // === VERIFICACIÓN DE BORDES DE PANTALLA ===
        if (newX < 0 || newX > (Client.getMatrixWidth() * Client.getCellSize() - size)) {
            direction *= -1; // Cambia dirección
            return;          // Sale sin mover
        }
        
        // === VERIFICACIÓN DE COLISIÓN CON PLATAFORMAS ===
        if (checkCollision(newX, y, platforms)) {
            direction *= -1; // Cambia dirección al chocar
            return;          // Sale sin mover
        }
        
        // === DETECCIÓN DE BORDES (EVITA CAERSE) ===
        // Verifica si hay suelo en la siguiente celda hacia adelante
        double futureX = newX + (direction * Client.getCellSize());
        if (!checkCollision(futureX, y + Client.getCellSize(), platforms) && 
            y + Client.getCellSize() < Client.getMatrixHeight() * Client.getCellSize()) {
            direction *= -1; // Cambia dirección para no caerse
            return;          // Sale sin mover
        }
        
        // Si todas las verificaciones pasan, actualiza la posición
        x = newX;
    }
    
    /**
     * La foca no tiene efectos especiales visuales
     */
    @Override
    public void drawSpecial(Graphics2D g) {
        // Foca no tiene efectos especiales
    }
    
    /**
     * @return Color rojo para identificar a la foca
     */
    @Override
    public Color getEnemyColor() {
        return Color.RED;
    }
    
    /**
     * @return Indicador "B" (Basic/Básico) para la foca
     */
    @Override
    public String getTypeIndicator() {
        return "B";
    }
}