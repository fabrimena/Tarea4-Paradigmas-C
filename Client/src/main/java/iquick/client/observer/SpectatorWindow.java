// SpectatorWindow.java - Ventana del espectador (COMENTADO)
package iquick.client.observer;

import iquick.client.Platform;
import iquick.client.Player;
import iquick.client.observer.GameState;
import iquick.client.observer.GameObserver;
import javax.swing.*;
import java.awt.*;

/**
 * Clase SpectatorWindow - Ventana de visualización para espectadores
 * 
 * Esta clase implementa GameObserver y extiende JFrame, creando una ventana
 * dedicada para que los espectadores puedan ver el juego en tiempo real
 * sin poder interactuar con él.
 * 
 * Características principales:
 * - Solo visualización (no hay controles de juego)
 * - Actualización automática cuando cambia el estado del juego
 * - Identificador único para cada espectador
 * - Interfaz visual distintiva que indica el modo espectador
 */
public class SpectatorWindow extends JFrame implements GameObserver {
    
    // === CONSTANTES DE CONFIGURACIÓN ===
    
    /** Ancho de la matriz del juego en celdas */
    private static final int MATRIX_WIDTH = 26;
    
    /** Alto de la matriz del juego en celdas */
    private static final int MATRIX_HEIGHT = 24;
    
    /** Tamaño de cada celda en píxeles */
    private static final int CELL_SIZE = 30;
    
    // === COMPONENTES DE LA INTERFAZ ===
    
    /** Panel principal donde se renderiza el juego */
    private JPanel gamePanel;
    
    /** Etiqueta que muestra el estado de conexión */
    private JLabel statusLabel;
    
    /** Etiqueta que indica que es modo espectador */
    private JLabel spectatorLabel;
    
    /** Estado actual del juego que se está visualizando */
    private GameState currentGameState;
    
    /** Identificador único de este espectador */
    private int spectatorId;
    
    /**
     * Constructor de la ventana espectador
     * 
     * @param spectatorId - Identificador único para este espectador
     *                     Permite distinguir entre múltiples espectadores
     *                     y mostrar información personalizada
     */
    public SpectatorWindow(int spectatorId) {
        this.spectatorId = spectatorId;
        setupUI(); // Inicializa toda la interfaz gráfica
    }
    
    /**
     * Configura toda la interfaz de usuario de la ventana
     * 
     * Este método:
     * - Establece propiedades básicas de la ventana
     * - Crea y configura el panel de juego con renderizado personalizado
     * - Configura el panel de información con etiquetas de estado
     * - Organiza los componentes usando BorderLayout
     */
    private void setupUI() {
        // === CONFIGURACIÓN BÁSICA DE LA VENTANA ===
        setTitle("Espectador #" + spectatorId + " - Modo Observación");
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE); // Solo oculta, no cierra la app
        setResizable(false); // Tamaño fijo para consistencia visual
        
        setLayout(new BorderLayout()); // Layout principal
        
        // === PANEL DEL JUEGO ===
        // Panel personalizado que sobrescribe paintComponent para renderizar el juego
        gamePanel = new JPanel() {
            /**
             * Método sobrescrito que se llama automáticamente para dibujar el panel
             * 
             * @param g - Contexto gráfico para dibujar
             * 
             * Este método:
             * - Llama al paintComponent padre para limpiar el fondo
             * - Si hay estado del juego disponible, llama a drawGame()
             * - Se ejecuta automáticamente cuando se llama a repaint()
             */
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g); // Limpia el fondo
                if (currentGameState != null) {
                    drawGame(g); // Renderiza el estado actual del juego
                }
            }
        };
        
        // Configura el tamaño exacto basado en la matriz del juego
        gamePanel.setPreferredSize(new Dimension(MATRIX_WIDTH * CELL_SIZE, MATRIX_HEIGHT * CELL_SIZE));
        gamePanel.setBackground(Color.LIGHT_GRAY); // Color de fondo por defecto
        
        add(gamePanel, BorderLayout.CENTER); // Panel principal en el centro
        
        // === PANEL DE INFORMACIÓN ===
        JPanel infoPanel = new JPanel(new BorderLayout());
        
        // Etiqueta que identifica claramente el modo espectador
        spectatorLabel = new JLabel("MODO ESPECTADOR - Solo visualización", JLabel.CENTER);
        spectatorLabel.setFont(new Font("Arial", Font.BOLD, 14));
        spectatorLabel.setForeground(Color.RED); // Color llamativo para distinguir
        infoPanel.add(spectatorLabel, BorderLayout.NORTH);
        
        // Etiqueta de estado de conexión
        statusLabel = new JLabel("Esperando datos del juego...", JLabel.CENTER);
        infoPanel.add(statusLabel, BorderLayout.SOUTH);
        
        add(infoPanel, BorderLayout.SOUTH); // Panel de info en la parte inferior
        
        // === FINALIZACIÓN ===
        pack(); // Ajusta el tamaño de la ventana al contenido
        setLocationRelativeTo(null); // Centra la ventana en la pantalla
    }
    
    /**
     * Implementación del método GameObserver
     * Actualiza el estado del juego y redibuja la ventana
     * 
     * @param gameState - Nuevo estado del juego recibido
     * 
     * Este método:
     * - Se ejecuta en el hilo de eventos de Swing para thread-safety
     * - Actualiza la referencia al estado actual
     * - Dispara un repaint() para redibujar la ventana
     */
    @Override
    public void updateGameState(GameState gameState) {
        SwingUtilities.invokeLater(() -> {
            this.currentGameState = gameState;
            gamePanel.repaint(); // Redibuja el panel con el nuevo estado
        });
    }
    
    /**
     * Implementación del método GameObserver
     * Actualiza el estado de conexión mostrado al usuario
     * 
     * @param status - Mensaje de estado de la conexión
     * 
     * Permite al espectador conocer si está recibiendo datos actualizados
     * o si hay problemas de conectividad.
     */
    @Override
    public void updateConnectionStatus(String status) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText("Espectador #" + spectatorId + " - " + status);
        });
    }
    
    /**
     * Método principal de renderizado del juego
     * 
     * @param g - Contexto gráfico para dibujar
     * 
     * Este método renderiza todos los elementos del juego en capas:
     * 1. Fondo del cielo
     * 2. Plataformas del nivel
     * 3. Frutas
     * 4. Jugadores
     * 5. Enemigos
     * 6. Grid de depuración
     * 7. Overlay de espectador
     * 8. Pantalla de Game Over (si aplica)
     */
    private void drawGame(Graphics g) {
        if (currentGameState == null) return; // No hay nada que dibujar
        
        // Convierte a Graphics2D para mejor calidad de renderizado
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // === CAPA 1: FONDO ===
        // Dibuja un fondo azul cielo
        g2d.setColor(new Color(135, 206, 235));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // === CAPA 2: PLATAFORMAS ===
        // Dibuja todas las plataformas del nivel
        Platform[][] platforms = currentGameState.getPlatforms();
        if (platforms != null) {
            for (int i = 0; i < MATRIX_HEIGHT; i++) {
                for (int j = 0; j < MATRIX_WIDTH; j++) {
                    if (platforms[i][j] != null) {
                        platforms[i][j].draw(g2d); // Cada plataforma se dibuja a sí misma
                    }
                }
            }
        }

        // === CAPA 3: FRUTAS ===
        // Dibuja todas las frutas disponibles
        if (currentGameState.getFruitManager() != null) {
            currentGameState.getFruitManager().drawAll(g2d);
        }

        // === CAPA 4: JUGADORES ===
        // Dibuja el primer jugador (siempre presente)
        if (currentGameState.getPlayer1() != null) {
            currentGameState.getPlayer1().draw(g2d);
        }
        
        // Dibuja el segundo jugador solo si está activo
        if (currentGameState.isPlayer2Active() && currentGameState.getPlayer2() != null) {
            currentGameState.getPlayer2().draw(g2d);
        }

        // === CAPA 5: ENEMIGOS ===
        // Dibuja todos los enemigos activos
        if (currentGameState.getEnemyManager() != null) {
            currentGameState.getEnemyManager().drawAll(g2d);
        }

        // === CAPA 6: GRID DE DEPURACIÓN ===
        // Dibuja una cuadrícula semi-transparente para ayudar con el desarrollo
        g2d.setColor(new Color(255, 255, 255, 50)); // Blanco muy transparente
        
        // Líneas verticales
        for (int i = 0; i <= MATRIX_WIDTH; i++) {
            g2d.drawLine(i * CELL_SIZE, 0, i * CELL_SIZE, MATRIX_HEIGHT * CELL_SIZE);
        }
        
        // Líneas horizontales
        for (int i = 0; i <= MATRIX_HEIGHT; i++) {
            g2d.drawLine(0, i * CELL_SIZE, MATRIX_WIDTH * CELL_SIZE, i * CELL_SIZE);
        }

        // === CAPA 7: OVERLAY DE ESPECTADOR ===
        // Dibuja una barra superior que identifica claramente el modo espectador
        g2d.setColor(new Color(255, 0, 0, 100)); // Rojo semi-transparente
        g2d.fillRect(0, 0, MATRIX_WIDTH * CELL_SIZE, 30);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString("ESPECTADOR #" + spectatorId, 10, 20);

        // === CAPA 8: PANTALLA DE GAME OVER ===
        // Muestra overlay de game over cuando todos los jugadores están muertos
        Player player1 = currentGameState.getPlayer1();
        Player player2 = currentGameState.getPlayer2();
        boolean player2Active = currentGameState.isPlayer2Active();
        
        // Condición: Player1 muerto Y (no hay player2 O player2 también muerto)
        if (player1 != null && !player1.isAlive() && 
            (!player2Active || (player2 != null && !player2.isAlive()))) {
            
            // Overlay semi-transparente negro
            g2d.setColor(new Color(0, 0, 0, 150));
            g2d.fillRect(0, 0, MATRIX_WIDTH * CELL_SIZE, MATRIX_HEIGHT * CELL_SIZE);

            // Texto "GAME OVER" centrado
            g2d.setColor(Color.RED);
            g2d.setFont(new Font("Arial", Font.BOLD, 24));
            FontMetrics fm = g2d.getFontMetrics();
            String gameOverText = "GAME OVER";
            int textWidth = fm.stringWidth(gameOverText);
            int textX = (MATRIX_WIDTH * CELL_SIZE - textWidth) / 2; // Centrado horizontal
            int textY = (MATRIX_HEIGHT * CELL_SIZE) / 2; // Centrado vertical
            g2d.drawString(gameOverText, textX, textY);
        }
    }
}