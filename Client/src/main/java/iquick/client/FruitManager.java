package iquick.client;

import iquick.client.factory.ConcreteGameEntityFactory;
import iquick.client.factory.Fruit;
import iquick.client.factory.FruitType;
import iquick.client.factory.GameEntityFactory;
import java.awt.Graphics2D;

/**
 * Gestor de frutas del juego. Maneja la creación, actualización y renderizado
 * de hasta MAX_FRUITS frutas simultáneamente, así como la detección de colisiones
 * para recolección por parte del jugador.
 */
public class FruitManager {
    // Número máximo de frutas que pueden estar activas simultáneamente
    private static final int MAX_FRUITS = 4;
    
    // Array que almacena todas las frutas del juego (null = slot vacío)
    private Fruit[] fruits;
    
    // Factory para crear diferentes tipos de frutas
    private GameEntityFactory entityFactory;
    
    // Referencia a la matriz del juego para validar posiciones de spawn
    private int[][] currentGameMatrix;
    
    /**
     * Constructor que inicializa el gestor de frutas.
     * Inicializa todos los slots como null (inactivos).
     */
    public FruitManager() {
        this.entityFactory = new ConcreteGameEntityFactory();
        fruits = new Fruit[MAX_FRUITS];
        
        // Inicializar todas las frutas como null (inactivas)
        // A diferencia del EnemyManager, aquí usamos null para indicar slots vacíos
        for (int i = 0; i < MAX_FRUITS; i++) {
            fruits[i] = null;
        }
    }
    
    /**
     * Establece la matriz del juego para validación de posiciones de spawn.
     * @param gameMatrix Matriz 2D representando el estado del mapa
     */
    public void setGameMatrix(int[][] gameMatrix) {
        this.currentGameMatrix = gameMatrix;
    }
    
    /**
     * Actualiza el estado de las frutas basándose en los datos recibidos del servidor.
     * Implementa lógica anti-duplicación para evitar spawnar múltiples frutas
     * en la misma posición de grid.
     * 
     * @param newFruits Array de frutas actualizado desde el servidor
     */
    public void updateFruits(Fruit[] newFruits) {
        // Si no hay nuevas frutas, mantener las existentes
        if (newFruits == null) {
            return;
        }
        
        // Procesar cada fruta nueva del servidor
        for (int i = 0; i < newFruits.length && i < MAX_FRUITS; i++) {
            if (newFruits[i] != null && newFruits[i].isActive()) {
                // Obtener coordenadas de grid de la nueva fruta
                int gridX = newFruits[i].getGridX();
                int gridY = newFruits[i].getGridY();
                
                // Verificar si la posición es válida para spawn
                if (isValidSpawnPosition(gridX, gridY)) {
                    // Verificar si ya existe una fruta en esta posición de grid
                    boolean alreadyExists = false;
                    for (int j = 0; j < MAX_FRUITS; j++) {
                        if (fruits[j] != null && fruits[j].isActive() &&
                            fruits[j].getGridX() == gridX && fruits[j].getGridY() == gridY) {
                            // Fruta ya existe en esta posición, no hacer nada
                            alreadyExists = true;
                            break;
                        }
                    }
                    
                    // Solo agregar si no existe una fruta en esa posición
                    if (!alreadyExists) {
                        // Buscar un slot vacío para la nueva fruta
                        for (int j = 0; j < MAX_FRUITS; j++) {
                            if (fruits[j] == null || !fruits[j].isActive()) {
                                // Slot vacío encontrado, asignar nueva fruta
                                fruits[j] = newFruits[i];
                                
                                // Calcular posición de spawn en píxeles
                                double spawnX = gridX * Client.getCellSize();
                                double spawnY = gridY * Client.getCellSize();
                                fruits[j].spawn(spawnX, spawnY);
                                
                                break;
                            }
                        }
                    }
                }
            }
            // NOTA IMPORTANTE: Se eliminó el bloque que limpiaba frutas cuando 
            // newFruits[i] era null, ya que causaba eliminación prematura de frutas activas
        }
    }
    
    /**
     * Valida si una posición de grid es apropiada para spawnar una fruta.
     * Verifica límites del mapa y que la celda esté vacía (sin plataformas).
     * 
     * @param gridX Coordenada X en la grid
     * @param gridY Coordenada Y en la grid
     * @return true si la posición es válida, false en caso contrario
     */
    private boolean isValidSpawnPosition(int gridX, int gridY) {
        // Verificar límites de la matriz del juego
        if (gridX < 0 || gridX >= Client.getMatrixWidth() || 
            gridY < 0 || gridY >= Client.getMatrixHeight()) {
            return false;
        }
        
        // Si no tenemos referencia a la matriz, permitir spawn (comportamiento por defecto)
        if (currentGameMatrix == null) {
            return true;
        }
        
        // Verificar que la posición no tenga una plataforma
        // Valores 1 o 22 típicamente representan plataformas sólidas
        int cellValue = currentGameMatrix[gridY][gridX];
        return cellValue == 0; // Solo permitir spawn en celdas vacías
    }
    
    /**
     * Limpia frutas que han sido recolectadas por el jugador.
     * Este método maneja la detección de colisión directamente.
     * 
     * @param playerX Coordenada X del jugador
     * @param playerY Coordenada Y del jugador
     * @param playerSize Tamaño del jugador para detección de colisión
     */
    public void cleanupCollectedFruits(double playerX, double playerY, int playerSize) {
        for (int i = 0; i < MAX_FRUITS; i++) {
            if (fruits[i] != null && fruits[i].isActive() && 
                fruits[i].intersects(playerX, playerY, playerSize)) {
                // Fruta recolectada - desactivar y limpiar referencia
                fruits[i].setActive(false);
                fruits[i] = null; // Limpiar la referencia para liberar memoria
                // Aquí se podría agregar lógica para sumar puntos, efectos, etc.
            }
        }
    }
    
    /**
     * Renderiza todas las frutas activas en pantalla.
     * @param g Contexto gráfico para dibujar
     */
    public void drawAll(Graphics2D g) {
        for (Fruit fruit : fruits) {
            if (fruit != null && fruit.isActive()) {
                fruit.draw(g);
            }
        }
    }
    
    /**
     * Obtiene una fruta específica por índice.
     * @param index Índice de la fruta
     * @return Fruta en el índice especificado o null si está fuera de rango o vacío
     */
    public Fruit getFruit(int index) {
        if (index >= 0 && index < MAX_FRUITS) {
            return fruits[index];
        }
        return null;
    }
    
    /**
     * @return Array completo de frutas (incluye slots null)
     */
    public Fruit[] getAllFruits() {
        return fruits;
    }
    
    /**
     * Cuenta el número de frutas actualmente activas.
     * @return Número de frutas activas
     */
    public int getActiveFruitCount() {
        int count = 0;
        for (Fruit fruit : fruits) {
            if (fruit != null && fruit.isActive()) {
                count++;
            }
        }
        return count;
    }
    
    /**
     * Limpia todas las frutas del gestor.
     * Desactiva y elimina todas las referencias para liberar memoria.
     */
    public void clearAll() {
        for (int i = 0; i < MAX_FRUITS; i++) {
            if (fruits[i] != null) {
                fruits[i].setActive(false);
                fruits[i] = null; // Importante: limpiar referencia
            }
        }
    }
    
    /**
     * Spawna una fruta en una posición específica usando coordenadas de píxeles.
     * @param index Índice del slot donde spawnar
     * @param x Coordenada X en píxeles
     * @param y Coordenada Y en píxeles
     * @param type Tipo de fruta a crear
     */
    public void spawnFruit(int index, double x, double y, FruitType type) {
        if (index >= 0 && index < MAX_FRUITS) {
            fruits[index] = entityFactory.createFruit(x, y, type);
        }
    }
    
    /**
     * Método alternativo para spawn usando coordenadas de grid.
     * Incluye validación automática de posición antes del spawn.
     * 
     * @param index Índice del slot donde spawnar
     * @param gridX Coordenada X en la grid
     * @param gridY Coordenada Y en la grid
     * @param type Tipo de fruta a crear
     */
    public void spawnFruitFromGrid(int index, int gridX, int gridY, FruitType type) {
        if (index >= 0 && index < MAX_FRUITS) {
            if (isValidSpawnPosition(gridX, gridY)) {
                fruits[index] = entityFactory.createFruitFromGrid(gridX, gridY, type);
            } else {
                System.out.println("No se puede spawnear fruta en posición ocupada (" + gridX + ", " + gridY + ")");
            }
        }
    }
    
    /**
     * Verifica colisiones del jugador con frutas y calcula puntuación total.
     * Las frutas colisionadas se eliminan automáticamente.
     * 
     * @param playerX Coordenada X del jugador
     * @param playerY Coordenada Y del jugador
     * @param playerSize Tamaño del jugador
     * @return Puntuación total obtenida de las frutas recolectadas
     */
    public int checkPlayerCollision(double playerX, double playerY, int playerSize) {
        int totalScore = 0;
        
        for (int i = 0; i < MAX_FRUITS; i++) {
            if (fruits[i] != null && fruits[i].isActive()) {
                if (fruits[i].intersects(playerX, playerY, playerSize)) {
                    // Sumar puntos de la fruta recolectada
                    totalScore += fruits[i].getScore();
                    
                    // Eliminar fruta recolectada
                    fruits[i].setActive(false);
                    fruits[i] = null; // Limpiar la referencia
                }
            }
        }
        
        return totalScore;
    }
    
    /**
     * Genera información de debug sobre el estado actual de las frutas.
     * Incluye detalles de tipo, posición y puntuación de cada fruta activa.
     * 
     * @return String con información detallada para debugging
     */
    public String getDebugInfo() {
        StringBuilder info = new StringBuilder();
        info.append("Frutas activas: ").append(getActiveFruitCount()).append("/").append(MAX_FRUITS);
        
        // Listar detalles de cada fruta activa
        for (int i = 0; i < MAX_FRUITS; i++) {
            if (fruits[i] != null && fruits[i].isActive()) {
                info.append("\n  Fruit ").append(i).append(": ")
                    .append(fruits[i].getType()).append(" en (")
                    .append(fruits[i].getGridX()).append(", ")
                    .append(fruits[i].getGridY()).append(") - ")
                    .append(fruits[i].getScore()).append(" pts");
            }
        }
        
        return info.toString();
    }
}