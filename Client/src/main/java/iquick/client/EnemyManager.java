package iquick.client;
import iquick.client.factory.ConcreteGameEntityFactory;
import iquick.client.factory.Enemy;
import iquick.client.factory.EnemyType;
import iquick.client.factory.GameEntityFactory;
import java.awt.Graphics2D;

/**
 * Gestor de enemigos del juego. Maneja la creación, actualización y renderizado
 * de hasta MAX_ENEMIES enemigos simultáneamente en el juego.
 */
public class EnemyManager {
    // Número máximo de enemigos que pueden estar activos simultáneamente
    private static final int MAX_ENEMIES = 10;
    
    // Array que almacena todos los enemigos del juego
    private Enemy[] enemies;
    
    // Referencia al jugador para cálculos de posicionamiento especiales (ej: enemigos FOCA)
    private Player playerReference;
    
    // Factory para crear diferentes tipos de enemigos
    private GameEntityFactory entityFactory;
    
    /**
     * Constructor que inicializa el gestor de enemigos.
     * Crea un pool de enemigos inactivos listos para ser utilizados.
     */
    public EnemyManager() {
        this.entityFactory = new ConcreteGameEntityFactory();
        enemies = new Enemy[MAX_ENEMIES];
        
        // Inicializar todos los enemigos como inactivos (patrón Object Pool)
        for (int i = 0; i < MAX_ENEMIES; i++) {
            enemies[i] = entityFactory.createEnemyFromGrid(0, 0, EnemyType.NONE);
            enemies[i].setActive(false); // Inicialmente inactivos
        }
    }
    
    /**
     * Establece la referencia al jugador para cálculos especiales de posicionamiento.
     * @param player Referencia al jugador
     */
    public void setPlayerReference(Player player) {
        this.playerReference = player;
    }
    
    /**
     * Actualiza el estado de los enemigos basándose en los datos recibidos del servidor.
     * Implementa lógica de spawning inteligente que reutiliza slots inactivos.
     * 
     * @param newEnemies Array de enemigos actualizado desde el servidor
     */
    public void updateEnemies(Enemy[] newEnemies) {
        // Validación de entrada
        if (newEnemies == null) {
            return;
        }

        // Solo procesar si no excedemos el límite máximo
        if (newEnemies.length <= MAX_ENEMIES) {
            // Iterar sobre cada enemigo nuevo
            for (int i = 0; i < newEnemies.length && i < MAX_ENEMIES; i++) {
                if (newEnemies[i] != null && newEnemies[i].isActive()) {
                    boolean spawned = false;
                    
                    // Buscar un slot libre en el pool de enemigos
                    for (int j = 0; j < MAX_ENEMIES; j++) {
                        if (!enemies[j].isActive()) {
                            // Crear nuevo enemigo del tipo correcto usando factory
                            enemies[j] = entityFactory.createEnemyFromGrid(
                                newEnemies[i].getGridX(), 
                                newEnemies[i].getGridY(), 
                                newEnemies[i].getType()
                            );

                            // Calcular posición de spawn en píxeles
                            double spawnX = newEnemies[i].getGridX() * Client.getCellSize();
                            double spawnY = newEnemies[i].getGridY() * Client.getCellSize();

                            // Lógica especial para enemigos tipo FOCA
                            // Los enemigos FOCA aparecen en la misma fila que el jugador
                            if (newEnemies[i].getType() == EnemyType.FOCA && playerReference != null) {
                                int playerRow = (int)(playerReference.getY() / Client.getCellSize());
                                spawnY = playerRow * Client.getCellSize();
                            }

                            // Forzar respawn del enemigo en la nueva posición
                            enemies[j].forceRespawn(spawnX, spawnY);
                            spawned = true;
                            break;
                        }
                    }

                    // Log si no hay slots disponibles
                    if (!spawned) {
                        System.out.println("No hay slots disponibles para nuevo enemigo");
                    }
                }
            }
        }
    }

    /**
     * Limpia enemigos que han salido de los límites del mapa.
     * Esto previene que los enemigos consuman recursos innecesariamente.
     */
    public void cleanupOutOfBounds() {
        for (Enemy enemy : enemies) {
            if (enemy.isActive()) {
                // Verificar si el enemigo está fuera de los límites del mapa
                if (enemy.getX() < -Client.getCellSize() || 
                    enemy.getX() > (Client.getMatrixWidth() + 1) * Client.getCellSize() ||
                    enemy.getY() > (Client.getMatrixHeight() + 1) * Client.getCellSize()) {
                    enemy.setActive(false);
                }
            }
        }
    }
    
    /**
     * Actualiza la lógica de todos los enemigos activos.
     * @param platforms Matriz de plataformas para detección de colisiones
     */
    public void updateAll(Platform[][] platforms) {
        for (Enemy enemy : enemies) {
            if (enemy.isActive()) {
                enemy.update(platforms);
            }
        }
    }
    
    /**
     * Renderiza todos los enemigos activos en pantalla.
     * @param g Contexto gráfico para dibujar
     */
    public void drawAll(Graphics2D g) {
        for (Enemy enemy : enemies) {
            if (enemy.isActive()) {
                enemy.draw(g);
            }
        }
    }
    
    /**
     * Obtiene un enemigo específico por índice.
     * @param index Índice del enemigo
     * @return Enemigo en el índice especificado o null si está fuera de rango
     */
    public Enemy getEnemy(int index) {
        if (index >= 0 && index < MAX_ENEMIES) {
            return enemies[index];
        }
        return null;
    }
    
    /**
     * @return Array completo de enemigos (activos e inactivos)
     */
    public Enemy[] getAllEnemies() {
        return enemies;
    }
    
    /**
     * Cuenta el número de enemigos actualmente activos.
     * @return Número de enemigos activos
     */
    public int getActiveEnemyCount() {
        int count = 0;
        for (Enemy enemy : enemies) {
            if (enemy.isActive()) {
                count++;
            }
        }
        return count;
    }
    
    /**
     * Desactiva todos los enemigos. Útil para limpiar el estado del juego.
     */
    public void clearAll() {
        for (Enemy enemy : enemies) {
            enemy.setActive(false);
        }
    }
    
    /**
     * Spawna un enemigo en una posición específica.
     * @param index Índice del slot donde spawnar
     * @param x Coordenada X en píxeles
     * @param y Coordenada Y en píxeles
     * @param type Tipo de enemigo a crear
     */
    public void spawnEnemy(int index, double x, double y, EnemyType type) {
        if (index >= 0 && index < MAX_ENEMIES) {
            // Lógica especial para enemigos FOCA
            if (type == EnemyType.FOCA && playerReference != null) {
                int playerRow = (int)(playerReference.getY() / Client.getCellSize());
                y = playerRow * Client.getCellSize();
            }
            
            // Crear nuevo enemigo usando factory
            enemies[index] = entityFactory.createEnemy(x, y, type);
            enemies[index].spawn(x, y);
        }
    }
    
    /**
     * Elimina (desactiva) un enemigo específico.
     * @param index Índice del enemigo a eliminar
     */
    public void removeEnemy(int index) {
        if (index >= 0 && index < MAX_ENEMIES) {
            enemies[index].setActive(false);
        }
    }
    
    /**
     * Verifica si el jugador está colisionando con algún enemigo.
     * @param playerX Coordenada X del jugador
     * @param playerY Coordenada Y del jugador
     * @param playerSize Tamaño del jugador
     * @return true si hay colisión, false en caso contrario
     */
    public boolean checkPlayerCollision(double playerX, double playerY, int playerSize) {
        for (Enemy enemy : enemies) {
            if (enemy.isActive()) {
                if (enemy.intersects(playerX, playerY, playerSize)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    /**
     * Verifica colisiones de ataque del jugador con enemigos en un rango específico.
     * Cuenta y elimina enemigos por tipo dentro del rango de ataque.
     * 
     * @param playerX Coordenada X del jugador
     * @param playerY Coordenada Y del jugador
     * @param playerSize Tamaño del jugador
     * @param attackRange Rango de ataque en píxeles
     * @return Resultado del ataque con contadores por tipo de enemigo
     */
    public AttackResult checkAttackCollision(double playerX, double playerY, int playerSize, int attackRange) {
        AttackResult result = new AttackResult();
        
        // Calcular centro del jugador para medición de distancia precisa
        double playerCenterX = playerX + playerSize / 2.0;
        double playerCenterY = playerY + playerSize / 2.0;
        
        for (Enemy enemy : enemies) {
            if (enemy.isActive()) {
                // Calcular centro del enemigo
                double enemyCenterX = enemy.getX() + enemy.getSize();
                double enemyCenterY = enemy.getY() + enemy.getSize();
                
                // Calcular distancia euclidiana entre centros
                double distance = Math.sqrt(Math.pow(playerCenterX - enemyCenterX, 2) + 
                                          Math.pow(playerCenterY - enemyCenterY, 2));
                
                // Si está dentro del rango de ataque
                if (distance <= attackRange) {
                    // Contar por tipo de enemigo eliminado
                    switch (enemy.getType()) {
                        case ICE:
                            result.addIceEnemy();
                            break;
                        case FOCA:
                            result.addFocaEnemy();
                            break;
                        case BIRD:
                            result.addBirdEnemy();
                            break;
                    }
                    // Eliminar enemigo después del ataque exitoso
                    enemy.setActive(false);
                }
            }
        }
        
        return result;
    }
    
    /**
     * Aumenta la velocidad de todos los enemigos activos.
     * @param speedMultiplier Multiplicador de velocidad a aplicar
     */
    public void increaseAllEnemySpeed(double speedMultiplier) {
        for (Enemy enemy : enemies) {
            if (enemy != null) {
                enemy.setSpeedMultiplier(speedMultiplier);
            }
        }
    }
    
    /**
     * Genera información de debug sobre el estado actual de los enemigos.
     * @return String con información detallada para debugging
     */
    public String getDebugInfo() {
        StringBuilder info = new StringBuilder();
        info.append("Enemigos activos: ").append(getActiveEnemyCount()).append("/").append(MAX_ENEMIES);
        
        // Listar detalles de cada enemigo activo
        for (int i = 0; i < MAX_ENEMIES; i++) {
            if (enemies[i].isActive()) {
                info.append("\n  Enemy ").append(i).append(": ")
                    .append(enemies[i].getType()).append(" en (")
                    .append(enemies[i].getGridX()).append(", ")
                    .append(enemies[i].getGridY()).append(")");
            }
        }
        
        return info.toString();
    }
}