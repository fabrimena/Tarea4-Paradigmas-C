// =============================================================================
// CLASE BASE ABSTRACTA PARA ENEMIGOS
// =============================================================================
package iquick.client.factory;

import iquick.client.Client;
import iquick.client.Platform;
import java.awt.*;

/**
 * Clase abstracta base que define la estructura común para todos los enemigos del juego.
 * Implementa el patrón Template Method para actualización y renderizado, y utiliza
 * el patrón Strategy para permitir diferentes comportamientos de movimiento y apariencia.
 * 
 * Proporciona funcionalidad básica compartida como física de movimiento, detección de
 * colisiones, gestión de estado y sistema de velocidad con multiplicadores.
 */
public abstract class Enemy {
    // Constante de velocidad base para todos los enemigos
    protected static final double ENEMY_SPEED = 1.5;
    
    // Propiedades de posición y movimiento
    protected double x, y;              // Coordenadas en píxeles (posición real)
    protected int gridX, gridY;         // Coordenadas en el grid del juego
    protected double velX, velY;        // Velocidades en X e Y
    protected EnemyType type;           // Tipo específico de enemigo
    protected boolean active;           // Estado de activación
    protected int direction;            // Dirección de movimiento (1 o -1)
    protected int size;                 // Tamaño del enemigo en píxeles
    
    // Sistema de velocidad con multiplicadores
    protected double baseSpeed;         // Velocidad base del enemigo
    protected double speedMultiplier = 1.0;  // Multiplicador de velocidad (para power-ups, etc.)
    protected double speed;             // Velocidad efectiva actual
    protected boolean initialized = false;   // Control de inicialización
    
    /**
     * Constructor base para inicializar un enemigo.
     * Convierte coordenadas de grid a píxeles y establece valores por defecto.
     * 
     * @param x Posición X en el grid
     * @param y Posición Y en el grid
     * @param type Tipo de enemigo
     */
    public Enemy(int x, int y, EnemyType type) {
        this.gridX = x;
        this.gridY = y;
        // Convertir coordenadas de grid a píxeles
        this.x = x * Client.getCellSize();
        this.y = y * Client.getCellSize();
        this.type = type;
        this.active = false;            // Inactivo por defecto
        this.direction = 1;             // Dirección inicial hacia la derecha
        this.size = Client.getCellSize() - 8;  // Tamaño ligeramente menor que la celda
        this.baseSpeed = ENEMY_SPEED;   // Velocidad base estándar
        this.speed = this.baseSpeed;    // Velocidad inicial igual a la base
    }
    
    // =============================================================================
    // MÉTODOS ABSTRACTOS - PATRÓN STRATEGY
    // =============================================================================
    
    /**
     * Cada tipo de enemigo debe implementar su propio algoritmo de movimiento.
     * Permite comportamientos únicos: patrullaje, persecución, vuelo, etc.
     * 
     * @param platforms Matriz de plataformas para detección de colisiones
     */
    public abstract void updateMovement(Platform[][] platforms);
    
    /**
     * Cada enemigo puede tener efectos visuales especiales únicos.
     * Se llama antes de dibujar el cuerpo principal del enemigo.
     * 
     * @param g Contexto gráfico para renderizado
     */
    public abstract void drawSpecial(Graphics2D g);
    
    /**
     * Cada tipo de enemigo debe definir su color característico.
     * Permite identificación visual inmediata del tipo.
     */
    public abstract Color getEnemyColor();
    
    /**
     * Cada enemigo debe definir su indicador textual único.
     * Útil para debugging e interfaces de texto.
     */
    public abstract String getTypeIndicator();
    
    /**
     * Cada enemigo debe implementar su lógica de inicialización específica.
     * Se llama una vez cuando el enemigo se activa por primera vez.
     */
    protected abstract void initializeSpecificBehavior();
    
    /**
     * Cada enemigo debe definir cómo actualiza su velocidad efectiva.
     * Permite diferentes fórmulas de cálculo según el tipo.
     */
    protected abstract void updateSpeed();
    
    // =============================================================================
    // MÉTODOS DE GESTIÓN DE CICLO DE VIDA
    // =============================================================================
    
    /**
     * Activa el enemigo en una posición específica si no ha sido inicializado.
     * Patrón Lazy Initialization: solo inicializa cuando es necesario.
     * 
     * @param x Coordenada X de spawn
     * @param y Coordenada Y de spawn
     */
    public void spawn(double x, double y) {
        if (!initialized) {
            this.x = x;
            this.y = y;
            this.initialized = true;
            // Delegar inicialización específica a la subclase
            initializeSpecificBehavior();
        }
    }
    
    /**
     * Método template para actualización del enemigo.
     * Define el algoritmo general de actualización que siguen todos los enemigos.
     * 
     * @param platforms Matriz de plataformas para colisiones
     */
    public void update(Platform[][] platforms) {
        if (!active) return;  // No actualizar si está inactivo
        
        // Algoritmo de actualización en pasos definidos
        updateMovement(platforms);  // 1. Actualizar movimiento específico
        updateGridPosition();       // 2. Sincronizar posición en grid
    }
    
    /**
     * Sincroniza las coordenadas de grid con la posición en píxeles.
     * Importante para sistemas que trabajan con la matriz del juego.
     */
    public void updateGridPosition() {
        this.gridX = (int)(x / Client.getCellSize());
        this.gridY = (int)(y / Client.getCellSize());
    }
    
    // =============================================================================
    // SISTEMA DE VELOCIDAD CON MULTIPLICADORES
    // =============================================================================
    
    /**
     * Establece un multiplicador de velocidad y actualiza la velocidad efectiva.
     * Útil para power-ups, efectos temporales, cambios de dificultad, etc.
     * 
     * @param multiplier Multiplicador a aplicar (1.0 = velocidad normal)
     */
    public void setSpeedMultiplier(double multiplier) {
        this.speedMultiplier = multiplier;
        updateSpeed();  // Recalcular velocidad con el nuevo multiplicador
    }
    
    // =============================================================================
    // RENDERIZADO CON PATRÓN TEMPLATE METHOD
    // =============================================================================
    
    /**
     * Método template que define el algoritmo de renderizado para todos los enemigos.
     * Las subclases pueden personalizar efectos especiales sin cambiar la estructura.
     * 
     * @param g Contexto gráfico para renderizado
     */
    public void draw(Graphics2D g) {
        if (!active) return;  // No renderizar si está inactivo
        
        // Algoritmo de renderizado en capas
        drawSpecial(g);       // 1. Efectos especiales (implementado por subclase)
        
        // 2. Dibujar el cuerpo principal del enemigo
        g.setColor(getEnemyColor());
        g.fillOval((int)x, (int)y, size, size);
        
        // 3. Dibujar borde negro para definición
        g.setColor(Color.BLACK);
        g.drawOval((int)x, (int)y, size, size);
        
        // 4. Dibujar indicador de tipo
        g.setColor(Color.WHITE);
        g.drawString(getTypeIndicator(), (int)x + size/4, (int)y + size/2);
    }
    
    // =============================================================================
    // SISTEMA DE DETECCIÓN DE COLISIONES
    // =============================================================================
    
    /**
     * Verifica si una posición específica colisionaría con plataformas.
     * Utiliza detección de colisión basada en grid para optimización.
     * 
     * @param newX Nueva coordenada X a verificar
     * @param newY Nueva coordenada Y a verificar
     * @param platforms Matriz de plataformas
     * @return true si hay colisión, false en caso contrario
     */
    protected boolean checkCollision(double newX, double newY, Platform[][] platforms) {
        // Calcular rango de celdas que ocupa el enemigo en la nueva posición
        int left = (int) (newX / Client.getCellSize());
        int right = (int) ((newX + size) / Client.getCellSize());
        int top = (int) (newY / Client.getCellSize());
        int bottom = (int) ((newY + size) / Client.getCellSize());
        
        // Verificar todas las celdas que el enemigo ocuparía
        for (int i = top; i <= bottom && i < Client.getMatrixHeight(); i++) {
            for (int j = left; j <= right && j < Client.getMatrixWidth(); j++) {
                // Verificar límites y existencia de plataforma
                if (i >= 0 && j >= 0 && i < Client.getMatrixHeight() && 
                    j < Client.getMatrixWidth() && platforms[i][j] != null) {
                    return true;  // Colisión detectada
                }
            }
        }
        return false;  // No hay colisión
    }
    
    // =============================================================================
    // GESTIÓN DE ESTADO Y SINCRONIZACIÓN
    // =============================================================================
    
    /**
     * Copia el estado de otro enemigo a esta instancia.
     * Implementa sincronización de estado con lógica de reinicialización inteligente.
     * 
     * @param other Enemigo del cual copiar el estado
     */
    public void copyFrom(Enemy other) {
        if (other != null) {
            this.gridX = other.gridX;
            this.gridY = other.gridY;
            boolean wasActive = this.active;
            EnemyType previousType = this.type;
            this.type = other.type;
            this.active = other.active;
            
            // Reinicializar si se activa o cambia de tipo
            if (other.active && (!wasActive || previousType != other.type)) {
                this.initialized = false;
                spawn(other.gridX * Client.getCellSize(), other.gridY * Client.getCellSize());
            }
            
            // Resetear inicialización si se desactiva
            if (!other.active) {
                this.initialized = false;
            }
        }
    }
    
    /**
     * Establece el estado de activación del enemigo.
     * Resetea la inicialización cuando se desactiva para permitir re-spawn.
     * 
     * @param active Nuevo estado de activación
     */
    public void setActive(boolean active) {
        if (!active && this.active) {
            this.initialized = false;  // Permitir reinicialización en próxima activación
        }
        this.active = active;
    }
    
    /**
     * Fuerza el re-spawn del enemigo en una nueva posición.
     * Útil para teletransporte o reposicionamiento dinámico.
     * 
     * @param x Nueva coordenada X
     * @param y Nueva coordenada Y
     */
    public void forceRespawn(double x, double y) {
        this.initialized = false;
        spawn(x, y);
    }
    
    // =============================================================================
    // GETTERS Y SETTERS
    // =============================================================================
    
    public boolean isActive() { return active; }
    public EnemyType getType() { return type; }
    public int getGridX() { return gridX; }
    public int getGridY() { return gridY; }
    public double getX() { return x; }
    public double getY() { return y; }
    public int getSize() { return size; }
    public boolean isInitialized() { return initialized; }
    
    public void setGridPosition(int x, int y) {
        this.gridX = x;
        this.gridY = y;
    }
    
    public void setType(EnemyType type) {
        this.type = type;
    }
    
    /**
     * Verifica si este enemigo intersecta con otro objeto rectangular.
     * Utiliza detección de colisión AABB (Axis-Aligned Bounding Box).
     * 
     * @param otherX Coordenada X del otro objeto
     * @param otherY Coordenada Y del otro objeto
     * @param otherSize Tamaño del otro objeto
     * @return true si hay intersección, false en caso contrario
     */
    public boolean intersects(double otherX, double otherY, int otherSize) {
        return x < otherX + otherSize &&        // Borde izquierdo < borde derecho del otro
               x + size > otherX &&             // Borde derecho > borde izquierdo del otro
               y < otherY + otherSize &&        // Borde superior < borde inferior del otro
               y + size > otherY;               // Borde inferior > borde superior del otro
    }
}