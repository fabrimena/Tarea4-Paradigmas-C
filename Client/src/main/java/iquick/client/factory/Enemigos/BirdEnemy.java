// ===== BirdEnemy.java =====
package iquick.client.factory.Enemigos;
import iquick.client.Client;
import iquick.client.Platform;
import iquick.client.factory.Enemy;
import iquick.client.factory.EnemyType;
import java.awt.*;

/**
 * Enemigo tipo pájaro que vuela libremente por la pantalla
 * Se mueve tanto horizontal como verticalmente con cambios aleatorios de dirección
 */
public class BirdEnemy extends Enemy {
    private double verticalDirection; // Dirección vertical: 1 = abajo, -1 = arriba
    private int movementTimer;        // Temporizador para cambios de dirección aleatorios
    
    /**
     * Constructor del enemigo pájaro
     * @param x posición inicial en X
     * @param y posición inicial en Y
     */
    public BirdEnemy(int x, int y) {
        super(x, y, EnemyType.BIRD);
        this.verticalDirection = 1;  // Inicialmente se mueve hacia abajo
        this.movementTimer = 0;      // Sin temporizador al inicio
    }
    
    /**
     * Inicializa el comportamiento específico del pájaro
     * Define velocidad aumentada y dirección inicial aleatoria
     */
    @Override
    protected void initializeSpecificBehavior() {
        // El pájaro es 50% más rápido que la velocidad base
        this.speed = (baseSpeed * 1.5) * speedMultiplier;
        
        // Dirección vertical aleatoria al inicio
        verticalDirection = Math.random() < 0.5 ? 1 : -1;
        
        // Siempre inicia en el borde izquierdo
        this.x = 0;
        direction = 1; // Se mueve hacia la derecha inicialmente
        
        // Determina dirección horizontal según posición inicial
        if (x < Client.getMatrixWidth() * Client.getCellSize() / 2) {
            direction = 1;  // Hacia la derecha
        } else {
            direction = -1; // Hacia la izquierda
        }
    }
    
    /**
     * Actualiza la velocidad del pájaro basada en el multiplicador actual
     */
    @Override
    protected void updateSpeed() {
        this.speed = (baseSpeed * 1.5) * speedMultiplier;
    }
    
    /**
     * Actualiza el movimiento del pájaro
     * Incluye movimiento horizontal y vertical con cambios aleatorios
     */
    @Override
    public void updateMovement(Platform[][] platforms) {
        movementTimer++; // Incrementa el temporizador
        
        // Cada 60-120 frames, posibilidad de cambiar dirección
        if (movementTimer > 60 + (int)(Math.random() * 60)) {
            // 30% probabilidad de cambiar dirección horizontal
            if (Math.random() < 0.3) {
                direction *= -1;
            }
            // 30% probabilidad de cambiar dirección vertical
            if (Math.random() < 0.3) {
                verticalDirection *= -1;
            }
            movementTimer = 0; // Reinicia el temporizador
        }
        
        // === MOVIMIENTO HORIZONTAL ===
        velX = direction * speed;
        double newX = x + velX;
        
        // Rebota en los bordes de la pantalla
        if (newX < 0 || newX > (Client.getMatrixWidth() * Client.getCellSize() - size)) {
            direction *= -1; // Cambia dirección
            newX = x;        // Mantiene posición actual
        }
        
        x = newX; // Actualiza posición X
        
        // === MOVIMIENTO VERTICAL ===
        velY = verticalDirection * speed * 0.7; // Velocidad vertical reducida (70%)
        double newY = y + velY;
        
        // Rebota en los bordes superior e inferior
        if (newY < 0 || newY > (Client.getMatrixHeight() * Client.getCellSize() - size)) {
            verticalDirection *= -1; // Cambia dirección vertical
            newY = y;                // Mantiene posición actual
        }
        
        y = newY; // Actualiza posición Y
    }
    
    /**
     * Dibuja efectos especiales del pájaro (aura dorada)
     */
    @Override
    public void drawSpecial(Graphics2D g) {
        // Efecto de aura dorada semitransparente alrededor del pájaro
        g.setColor(new Color(255, 200, 0, 100)); // Amarillo dorado con transparencia
        g.fillOval((int)x - 2, (int)y - 2, size + 4, size + 4);
    }
    
    /**
     * @return Color naranja para identificar al pájaro
     */
    @Override
    public Color getEnemyColor() {
        return Color.ORANGE;
    }
    
    /**
     * @return Indicador "F" (Flying/Volador) para el pájaro
     */
    @Override
    public String getTypeIndicator() {
        return "F";
    }
}