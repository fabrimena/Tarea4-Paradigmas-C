// GameObserver.java - Interfaz Observer
package iquick.client.observer;

/**
 * Interfaz GameObserver - Implementa el patrón Observer
 * 
 * Esta interfaz define los métodos que deben implementar todos los observadores
 * del juego (como ventanas de espectadores). Permite que múltiples componentes
 * puedan recibir notificaciones cuando el estado del juego cambia.
 * 
 * Patrón Observer: Permite que un objeto (sujeto) notifique automáticamente
 * a una lista de dependientes (observadores) sobre cualquier cambio de estado.
 */
public interface GameObserver {
    
    /**
     * Método llamado cuando el estado del juego se actualiza
     * 
     * @param gameState - Objeto que contiene toda la información actual del juego:
     *                   - Posiciones de jugadores
     *                   - Estado de plataformas
     *                   - Ubicación de frutas y enemigos
     *                   - Matriz del juego
     *                   - Mensajes de estado
     * 
     * Este método es invocado automáticamente cada vez que hay cambios
     * en el juego que los observadores necesitan conocer para actualizar
     * su representación visual o lógica.
     */
    void updateGameState(GameState gameState);
    
    /**
     * Método llamado cuando el estado de conexión cambia
     * 
     * @param status - String que describe el estado actual de la conexión:
     *                - "Conectado"
     *                - "Desconectado" 
     *                - "Reconectando..."
     *                - "Error de conexión"
     *                - etc.
     * 
     * Permite a los observadores mostrar información sobre la conectividad
     * del juego, especialmente útil para espectadores remotos que necesitan
     * saber si están recibiendo datos actualizados.
     */
    void updateConnectionStatus(String status);
}