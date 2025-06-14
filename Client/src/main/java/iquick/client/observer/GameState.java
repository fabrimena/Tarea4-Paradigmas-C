// GameState.java - Clase que encapsula el estado del juego
package iquick.client.observer;

import iquick.client.EnemyManager;
import iquick.client.FruitManager;
import iquick.client.Platform;
import iquick.client.Player;

/**
 * Clase GameState - Encapsula todo el estado del juego
 * 
 * Esta clase actúa como un "snapshot" o instantánea del estado completo
 * del juego en un momento específico. Contiene toda la información
 * necesaria para que los observadores puedan renderizar o procesar
 * el estado actual del juego.
 * 
 * Ventajas de esta aproximación:
 * - Inmutabilidad: Una vez creado, el estado no cambia
 * - Consistencia: Todos los observadores ven exactamente el mismo estado
 * - Facilidad de debugging: Se puede inspeccionar el estado completo
 * - Thread-safety: Al ser inmutable, es seguro para concurrencia
 */
public class GameState {
    
    // === COMPONENTES DEL JUEGO ===
    
    /** Referencia al primer jugador (siempre presente) */
    private Player player1;
    
    /** Referencia al segundo jugador (puede ser null si no hay segundo jugador) */
    private Player player2;
    
    /** Indica si el segundo jugador está activo en la partida actual */
    private boolean player2Active;
    
    /** Matriz bidimensional que contiene todas las plataformas del nivel */
    private Platform[][] platforms;
    
    /** Gestor de enemigos que controla todos los enemigos activos */
    private EnemyManager enemyManager;
    
    /** Gestor de frutas que controla todas las frutas disponibles */
    private FruitManager fruitManager;
    
    /** Matriz numérica que representa la estructura lógica del juego
     *  (útil para algoritmos de pathfinding, detección de colisiones, etc.) */
    private int[][] gameMatrix;
    
    /** Mensaje de estado actual del juego (ej: "Jugando", "Pausa", "Game Over") */
    private String statusMessage;
    
    /**
     * Constructor completo para crear un estado de juego
     * 
     * @param player1 - Primer jugador (obligatorio)
     * @param player2 - Segundo jugador (puede ser null)
     * @param player2Active - Si el segundo jugador está participando
     * @param platforms - Matriz de plataformas del nivel
     * @param enemyManager - Gestor de todos los enemigos
     * @param fruitManager - Gestor de todas las frutas
     * @param gameMatrix - Matriz lógica del juego
     * @param statusMessage - Mensaje descriptivo del estado actual
     * 
     * Este constructor toma una "fotografía" de todos los componentes
     * del juego en el momento de la creación, creando un estado inmutable.
     */
    public GameState(Player player1, Player player2, boolean player2Active, 
                    Platform[][] platforms, EnemyManager enemyManager, 
                    FruitManager fruitManager, int[][] gameMatrix, String statusMessage) {
        this.player1 = player1;
        this.player2 = player2;
        this.player2Active = player2Active;
        this.platforms = platforms;
        this.enemyManager = enemyManager;
        this.fruitManager = fruitManager;
        this.gameMatrix = gameMatrix;
        this.statusMessage = statusMessage;
    }
    
    // === MÉTODOS GETTER ===
    // Todos los getters son de solo lectura para mantener la inmutabilidad
    
    /**
     * @return El primer jugador (nunca null)
     */
    public Player getPlayer1() { 
        return player1; 
    }
    
    /**
     * @return El segundo jugador (puede ser null si no hay segundo jugador)
     */
    public Player getPlayer2() { 
        return player2; 
    }
    
    /**
     * @return true si el segundo jugador está activo en la partida
     */
    public boolean isPlayer2Active() { 
        return player2Active; 
    }
    
    /**
     * @return Matriz bidimensional con todas las plataformas del nivel
     */
    public Platform[][] getPlatforms() { 
        return platforms; 
    }
    
    /**
     * @return Gestor que controla todos los enemigos activos
     */
    public EnemyManager getEnemyManager() { 
        return enemyManager; 
    }
    
    /**
     * @return Gestor que controla todas las frutas disponibles
     */
    public FruitManager getFruitManager() { 
        return fruitManager; 
    }
    
    /**
     * @return Matriz numérica que representa la estructura lógica del juego
     */
    public int[][] getGameMatrix() { 
        return gameMatrix; 
    }
    
    /**
     * @return Mensaje descriptivo del estado actual del juego
     */
    public String getStatusMessage() { 
        return statusMessage; 
    }
}