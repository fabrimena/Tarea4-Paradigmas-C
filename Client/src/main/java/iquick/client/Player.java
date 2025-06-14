package iquick.client;

import iquick.client.facade.NetworkManager;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.Set;

/**
 * Clase Player: Representa al jugador en el juego
 * Maneja la lógica de movimiento, físicas, combate, vidas y puntuación
 */
public class Player {
    // ========== CONSTANTES DE FÍSICA ==========
    private static final double GRAVITY = 0.5;           // Fuerza de gravedad aplicada cada frame
    private static final double JUMP_STRENGTH = -12.0;   // Velocidad inicial del salto (negativa = hacia arriba)
    private static final double MOVE_SPEED = 3.0;        // Velocidad de movimiento horizontal
    
    // ========== PROPIEDADES DE POSICIÓN Y MOVIMIENTO ==========
    private double x, y;        // Posición actual del jugador en píxeles
    private double velX, velY;  // Velocidad horizontal y vertical
    private boolean onGround;   // Flag que indica si el jugador está tocando el suelo
    private int size;           // Tamaño del jugador en píxeles
    private Color playerColor;  // Color del jugador
    
    // ========== SISTEMA DE VIDAS Y PUNTUACIÓN ==========
    private int lives;                              // Vidas actuales del jugador
    private int score;                              // Puntuación actual
    private static final int MAX_LIVES = 10;       // Máximo de vidas permitidas
    private static final int INITIAL_LIVES = 3;    // Vidas iniciales
    
    // ========== SISTEMA DE INVULNERABILIDAD ==========
    private boolean invulnerable;                       // Flag de invulnerabilidad temporal
    private int invulnerabilityTimer;                   // Contador de frames restantes de invulnerabilidad
    private static final int INVULNERABILITY_TIME = 120; // Duración de invulnerabilidad (2 segundos a 60 FPS)
    
    // ========== SISTEMA DE COMBATE ==========
    private boolean isAttacking;                        // Flag que indica si el jugador está atacando
    private int attackCooldown;                         // Contador de cooldown entre ataques
    private static final int ATTACK_DURATION = 15;     // Duración del ataque en frames
    private static final int ATTACK_COOLDOWN_TIME = 30; // Tiempo de espera entre ataques
    private static final int ATTACK_RANGE = 40;        // Radio de alcance del ataque
    
    // ========== PUNTUACIÓN POR ENEMIGOS ==========
    private static final int ICE_ENEMY_POINTS = 10;    // Puntos por destruir enemigo de hielo
    private static final int FOCA_ENEMY_POINTS = 400;  // Puntos por destruir foca
    private static final int BIRD_ENEMY_POINTS = 800;  // Puntos por destruir pájaro
    
    // ========== REFERENCIAS DE RED Y CLIENTE ==========
    private NetworkManager networkManager;  // Gestor de comunicación de red
    private Client clientReference;         // Referencia al cliente principal
    
    /**
     * Constructor: Inicializa el jugador con posición inicial
     */
    public Player(double x, double y) {
        this.x = x;
        this.y = y;
        this.velX = 0;
        this.velY = 0;
        this.onGround = false;
        this.size = Client.getCellSize() - 4; // Tamaño ligeramente menor que la celda
        this.playerColor = Color.BLUE; // Color por defecto para player 1

        // Inicializar sistema de vidas y puntuación
        this.lives = INITIAL_LIVES;
        this.score = 0;

        // Inicializar sistema de invulnerabilidad
        this.invulnerable = false;
        this.invulnerabilityTimer = 0;

        // Inicializar sistema de combate
        this.isAttacking = false;
        this.attackCooldown = 0;
    }
    
    /**
     * Establece la posición del jugador basada en coordenadas de grilla
     */
    public void setPosition(int gridX, int gridY) {
        this.x = gridX * Client.getCellSize();
        this.y = gridY * Client.getCellSize();
    }
    
    /**
     * Establece la posición del jugador con validación de límites
     * Asegura que el jugador no salga de los límites del mapa
     */
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;

        // Verificar límite inferior (caída del mapa)
        if (y > (Client.getMatrixHeight() - 1) * Client.getCellSize()) {
            this.y = (Client.getMatrixHeight() - 2) * Client.getCellSize();
        }
        
        // Verificar límites horizontales
        if (x < 0 || x > (Client.getMatrixWidth() - 1) * Client.getCellSize()) {
            this.x = Math.max(0, Math.min(x, (Client.getMatrixWidth() - 2) * Client.getCellSize()));
        }
    }
    
    // ========== GETTERS ==========
    public double getX() { return x; }
    public double getY() { return y; }
    public int getSize() { return size; }
    public boolean isOnGround() { return onGround; }
    public int getLives() { return lives; }
    public boolean isAttacking() { return isAttacking; }
    public int getAttackRange() { return ATTACK_RANGE; }
    public boolean isInvulnerable() { return invulnerable; }
    public int getScore() { return score; }
    
    // ========== MÉTODOS DE GESTIÓN DE VIDAS ==========
    /**
     * Reduce las vidas del jugador en 1
     */
    public void loseLive() {
        if (lives > 0) {
            lives--;
        }
    }
    
    /**
     * Aumenta las vidas del jugador en 1 (sin exceder el máximo)
     */
    public void addLive() {
        if (lives < MAX_LIVES) {
            lives++;
        }
    }
    
    /**
     * Verifica si el jugador sigue vivo
     */
    public boolean isAlive() {
        return lives > 0;
    }
    
    // ========== MÉTODOS DE GESTIÓN DE PUNTUACIÓN ==========
    /**
     * Añade puntos al score del jugador
     */
    public void addScore(int points) {
        score += points;
    }
    
    /**
     * Reinicia la puntuación a 0
     */
    public void resetScore() {
        score = 0;
    }
    
    /**
     * Reinicia completamente el estado del jugador
     * Usado al comenzar una nueva partida
     */
    public void reset() {
        lives = INITIAL_LIVES;
        score = 0;
        velX = 0;
        velY = 0;
        onGround = true; // Asegurar que esté en el suelo
        invulnerable = false;
        invulnerabilityTimer = 0;
        isAttacking = false;
        attackCooldown = 0;
        
        // Debug para verificar el reset
        System.out.println("Player reset - Lives: " + lives + ", Position will be set externally");
    }
    
    /**
     * MÉTODO PRINCIPAL DE ACTUALIZACIÓN
     * Se ejecuta cada frame y maneja toda la lógica del jugador:
     * - Invulnerabilidad
     * - Ataques
     * - Controles
     * - Física
     * - Colisiones
     */
    public void update(Set<Integer> keys, Platform[][] platforms, EnemyManager enemyManager, boolean isPlayer2) {
        // No actualizar si el jugador está muerto
        if (lives <= 0) {
            return;
        }

        // ========== ACTUALIZAR INVULNERABILIDAD ==========
        if (invulnerable) {
            invulnerabilityTimer--;
            if (invulnerabilityTimer <= 0) {
                invulnerable = false;
            }
        }

        // ========== ACTUALIZAR SISTEMA DE ATAQUE ==========
        if (isAttacking) {
            attackCooldown--;
            if (attackCooldown <= 0) {
                isAttacking = false;
            }
        } else if (attackCooldown > 0) {
            attackCooldown--;
        }

        // ========== PROCESAMIENTO DE CONTROLES ==========
        // Definir teclas según el jugador (Player 1 o Player 2)
        boolean attackPressed = false;
        if (isPlayer2) {
            attackPressed = keys.contains(KeyEvent.VK_P);      // P para atacar (Player 2)
        } else {
            attackPressed = keys.contains(KeyEvent.VK_X);      // X para atacar (Player 1)
        }
        
        // Ejecutar ataque si se presiona la tecla y no hay cooldown
        if (attackPressed && !isAttacking && attackCooldown <= 0) {
            performAttack(enemyManager);
        }

        // Velocidades diferentes en tierra vs aire
        final double GROUND_SPEED = MOVE_SPEED;
        final double AIR_SPEED = MOVE_SPEED * 0.6; // Menor control en el aire
        double currentMoveSpeed = onGround ? GROUND_SPEED : AIR_SPEED;

        velX = 0; // Resetear velocidad horizontal

        // Definir controles de movimiento según el jugador
        boolean movingLeft, movingRight, jumping;
        
        if (isPlayer2) {
            // Player 2 usa las flechas del teclado
            movingLeft = keys.contains(KeyEvent.VK_LEFT);
            movingRight = keys.contains(KeyEvent.VK_RIGHT);
            jumping = keys.contains(KeyEvent.VK_UP);
        } else {
            // Player 1 usa WASD
            movingLeft = keys.contains(KeyEvent.VK_A);
            movingRight = keys.contains(KeyEvent.VK_D);
            jumping = keys.contains(KeyEvent.VK_W);
        }

        // Aplicar movimiento horizontal
        if (movingLeft && !movingRight) {
            velX = -currentMoveSpeed;
        } else if (movingRight && !movingLeft) {
            velX = currentMoveSpeed;
        }

        // Aplicar salto (solo si está en el suelo)
        if (jumping && onGround) {
            velY = JUMP_STRENGTH;
            onGround = false;
        }

        // ========== APLICAR FÍSICA ==========
        // Aplicar gravedad
        velY += GRAVITY;
        if (velY > 15) velY = 15; // Limitar velocidad de caída

        // ========== MOVIMIENTO HORIZONTAL CON DETECCIÓN DE COLISIONES ==========
        if (velX != 0) {
            double newX = x + velX;
            // Verificar límites del mapa
            if (newX >= 0 && newX <= (Client.getMatrixWidth() * Client.getCellSize() - size)) {
                // Verificar colisión con plataformas
                if (!checkHorizontalCollision(newX, y, platforms)) {
                    x = newX;
                }
            }
        }

        // ========== MOVIMIENTO VERTICAL CON DETECCIÓN DE COLISIONES ==========
        if (velY != 0) {
            double newY = y + velY;
            
            // Verificar límite inferior (suelo del mapa)
            if (newY >= (Client.getMatrixHeight() * Client.getCellSize() - size)) {
                y = Client.getMatrixHeight() * Client.getCellSize() - size;
                velY = 0;
                onGround = true;
                return;
            }
            
            // Verificar límite superior
            if (newY < 0) {
                newY = 0;
                velY = 0;
            }
            
            // Verificar colisión con plataformas
            if (checkVerticalCollision(x, newY, platforms)) {
                if (velY > 0) { // Cayendo
                    int gridY = (int)((newY + size) / Client.getCellSize());
                    y = gridY * Client.getCellSize() - size;
                    velY = 0;
                    onGround = true;
                } else { // Subiendo
                    int gridY = (int)(newY / Client.getCellSize()) + 1;
                    y = gridY * Client.getCellSize();
                    velY = 0;
                }
            } else {
                y = newY;
                if (velY > 0) {
                    onGround = false;
                }
            }
        }

        // ========== VERIFICAR SI SIGUE EN EL SUELO ==========
        if (onGround) {
            double checkY = y + 1;
            if (!checkVerticalCollision(x, checkY, platforms) && 
                checkY < (Client.getMatrixHeight() * Client.getCellSize() - size)) {
                onGround = false;
            }
        }

        // ========== VERIFICAR COLISIONES CON ENEMIGOS ==========
        if (!invulnerable && enemyManager != null && enemyManager.checkPlayerCollision(x, y, size)) {
            handleEnemyCollision();
        }

        // ========== VERIFICAR CAÍDA DEL MAPA ==========
        if (y > (Client.getMatrixHeight() * Client.getCellSize())) {
            if (!invulnerable) {
                loseLive();
                makeInvulnerable();
            }
            respawnPlayer();
        }
        
        // ========== VERIFICAR COLISIONES CON BLOQUES ESPECIALES ==========
        checkSpecialBlockCollision(platforms);
    }
    
    /**
     * Ejecuta un ataque del jugador
     * Verifica colisiones con enemigos y plataformas en el rango de ataque
     */
    private void performAttack(EnemyManager enemyManager) {
        isAttacking = true;
        attackCooldown = ATTACK_DURATION;

        if (enemyManager != null) {
            // Usar coordenadas actuales del jugador
            double currentPlayerX = this.x;
            double currentPlayerY = this.y;

            // Verificar qué enemigos están en rango de ataque
            AttackResult attackResult = enemyManager.checkAttackCollision(currentPlayerX, currentPlayerY, size, ATTACK_RANGE);

            if (attackResult.getTotalEnemiesDestroyed() > 0) {
                // Calcular puntos según el tipo de enemigo destruido
                int totalPoints = 0;
                totalPoints += attackResult.getIceEnemiesDestroyed() * ICE_ENEMY_POINTS;
                totalPoints += attackResult.getFocaEnemiesDestroyed() * FOCA_ENEMY_POINTS;
                totalPoints += attackResult.getBirdEnemiesDestroyed() * BIRD_ENEMY_POINTS;

                addScore(totalPoints);

                // Debug para mostrar resultados del ataque
                System.out.println("¡Ataque exitoso! Enemigos destruidos: " + 
                                 attackResult.getTotalEnemiesDestroyed() + 
                                 " (ICE: " + attackResult.getIceEnemiesDestroyed() + 
                                 ", FOCA: " + attackResult.getFocaEnemiesDestroyed() + 
                                 ", BIRD: " + attackResult.getBirdEnemiesDestroyed() + 
                                 ") - Puntos obtenidos: " + totalPoints);
            }
        }
        
        // También romper plataformas cercanas
        breakPlatformsInRange();
    }
    
    /**
     * Rompe las plataformas que están dentro del rango de ataque
     * Solo rompe plataformas que están ARRIBA del jugador
     */
    private void breakPlatformsInRange() {
        // Obtener las plataformas desde el cliente
        Platform[][] platforms = Client.getCurrentPlatforms();
        if (platforms == null) return;
        
        int centerX = (int)(x + size/2);
        int centerY = (int)(y + size/2);
        
        // Buscar plataformas en rango de ataque
        for (int i = 1; i < Client.getMatrixHeight() - 1; i++) { // Evitar bordes
            for (int j = 1; j < Client.getMatrixWidth() - 1; j++) { // Evitar bordes
                if (platforms[i][j] != null && !platforms[i][j].isBroken()) {
                    int platformCenterX = platforms[i][j].getPixelX() + Client.getCellSize()/2;
                    int platformCenterY = platforms[i][j].getPixelY() + Client.getCellSize()/2;
                    
                    // Calcular distancia entre jugador y plataforma
                    double distance = Math.sqrt(Math.pow(centerX - platformCenterX, 2) + 
                                              Math.pow(centerY - platformCenterY, 2));
                    
                    if (distance <= ATTACK_RANGE) {
                        // Solo romper plataformas que están ARRIBA del jugador
                        if (platformCenterY < centerY) {
                            platforms[i][j].breakPlatform();
                            addScore(10); // Puntos por romper plataforma
                            System.out.println("¡Plataforma rota en (" + j + "," + i + ")!");
                        }
                    }
                }
            }
        }
    }

    /**
     * Reposiciona al jugador en una posición segura
     * Usado cuando el jugador cae del mapa o colisiona con enemigos
     */
    private void respawnPlayer() {
        // Posición de respawn segura
        double spawnX = 2 * Client.getCellSize();
        double spawnY = (Client.getMatrixHeight() - 2) * Client.getCellSize();
        
        // Validar límites de la posición de spawn
        if (spawnY < 0) {
            spawnY = 0;
        }
        if (spawnY > (Client.getMatrixHeight() - 1) * Client.getCellSize()) {
            spawnY = (Client.getMatrixHeight() - 1) * Client.getCellSize();
        }
        
        setPosition(spawnX, spawnY);
        velX = 0;
        velY = 0;
        onGround = false; // Permitir que la física determine si está en el suelo
    }

    /**
     * Maneja la colisión del jugador con enemigos
     * Reduce vida, activa invulnerabilidad y reposiciona al jugador
     */
    private void handleEnemyCollision() {
        loseLive();
        makeInvulnerable(); // Activar invulnerabilidad después de perder vida
        respawnPlayer();    // Mover a posición segura
    }
    
    /**
     * Activa el estado de invulnerabilidad temporal
     */
    public void makeInvulnerable() {
        invulnerable = true;
        invulnerabilityTimer = INVULNERABILITY_TIME;
    }

    /**
     * Reinicia las velocidades del jugador
     */
    public void resetVelocity() {
        this.velX = 0;
        this.velY = 0;
        this.onGround = true;
    }
    
    /**
     * Verifica colisiones horizontales con plataformas sólidas
     * @param newX Nueva posición X a verificar
     * @param currentY Posición Y actual
     * @param platforms Matriz de plataformas
     * @return true si hay colisión, false si no
     */
    private boolean checkHorizontalCollision(double newX, double currentY, Platform[][] platforms) {
        // Calcular qué celdas de la grilla ocupa el jugador
        int left = (int) (newX / Client.getCellSize());
        int right = (int) ((newX + size - 1) / Client.getCellSize());
        int top = (int) (currentY / Client.getCellSize());
        int bottom = (int) ((currentY + size - 1) / Client.getCellSize());
        
        // Verificar cada celda ocupada
        for (int i = top; i <= bottom && i < Client.getMatrixHeight(); i++) {
            for (int j = left; j <= right && j < Client.getMatrixWidth(); j++) {
                if (i >= 0 && j >= 0 && platforms[i][j] != null && !platforms[i][j].isBroken()) {
                    return true; // Hay colisión
                }
            }
        }
        return false; // No hay colisión
    }

    /**
     * Verifica colisiones verticales con plataformas sólidas
     * @param currentX Posición X actual
     * @param newY Nueva posición Y a verificar
     * @param platforms Matriz de plataformas
     * @return true si hay colisión, false si no
     */
    private boolean checkVerticalCollision(double currentX, double newY, Platform[][] platforms) {
        // Calcular qué celdas de la grilla ocupa el jugador
        int left = (int) (currentX / Client.getCellSize());
        int right = (int) ((currentX + size - 1) / Client.getCellSize());
        int top = (int) (newY / Client.getCellSize());
        int bottom = (int) ((newY + size - 1) / Client.getCellSize());
        
        // Verificar cada celda ocupada
        for (int i = top; i <= bottom && i < Client.getMatrixHeight(); i++) {
            for (int j = left; j <= right && j < Client.getMatrixWidth(); j++) {
                if (i >= 0 && j >= 0 && platforms[i][j] != null && !platforms[i][j].isBroken()) {
                    return true; // Hay colisión
                }
            }
        }
        return false; // No hay colisión
    }

    /**
     * Verifica colisiones con bloques especiales (power-ups)
     * Al colisionar, añade una vida y activa el modo bonus
     */
    public void checkSpecialBlockCollision(Platform[][] platforms) {
        int gridX = (int) (x / Client.getCellSize());
        int gridY = (int) (y / Client.getCellSize());
        
        // Verificar la plataforma actual y las adyacentes
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                int checkX = gridX + dx;
                int checkY = gridY + dy;
                
                // Verificar límites
                if (checkX >= 0 && checkX < Client.getMatrixWidth() && 
                    checkY >= 0 && checkY < Client.getMatrixHeight()) {
                    
                    Platform platform = platforms[checkY][checkX];
                    if (platform != null && platform.isSpecial() && 
                        platform.intersects(x, y, size)) {
                        
                        // Enviar mensaje al servidor sobre la colisión
                        sendSpecialBlockCollisionMessage(checkX, checkY);
                        
                        // Efectos locales del power-up
                        addLive();
                        System.out.println("¡Colisión con bloque especial!");
                    }
                }
            }
        }
    }

    // ========== MÉTODOS DE CONFIGURACIÓN DE RED ==========
    /**
     * Establece el gestor de red para comunicación con el servidor
     */
    public void setNetworkManager(NetworkManager networkManager) {
        this.networkManager = networkManager;
    }

    /**
     * Establece la referencia al cliente principal
     */
    public void setClientReference(Client client) {
        this.clientReference = client;
    }

    /**
     * Envía mensaje al servidor cuando se colisiona con un bloque especial
     * También activa el modo bonus localmente
     */
    private void sendSpecialBlockCollisionMessage(int blockX, int blockY) {
        if (networkManager != null && networkManager.isConnected()) {
            networkManager.sendMessage("BONUS");
            System.out.println("Enviado mensaje BONUS al servidor por colisión en bloque especial (" + blockX + "," + blockY + ")");
            
            // Activar el modo bonus localmente
            if (clientReference != null) {
                clientReference.activateBonusMode();
            }
        } else {
            System.out.println("NetworkManager no disponible o no conectado");
        }
    }
    
    /**
     * MÉTODO DE RENDERIZADO
     * Dibuja al jugador en pantalla con efectos visuales
     */
    public void draw(Graphics2D g) {
        // No dibujar si el jugador está muerto
        if (lives <= 0) {
            return;
        }
        
        // Efecto de parpadeo cuando es invulnerable
        if (invulnerable && (invulnerabilityTimer / 10) % 2 == 0) {
            // No dibujar en algunos frames para crear efecto de parpadeo
            return;
        }
        
        // Cambiar color según el estado
        if (invulnerable) {
            g.setColor(new Color(0, 0, 255, 150)); // Azul semi-transparente
        } else {
            g.setColor(Color.BLUE); // Color normal
        }
        
        // Dibujar el cuerpo del jugador
        g.fillRect((int)x, (int)y, size, size);
        g.setColor(Color.DARK_GRAY);
        g.drawRect((int)x, (int)y, size, size);
        
        // Dibujar área de ataque si está atacando
        if (isAttacking) {
            g.setColor(new Color(255, 0, 0, 100)); // Rojo semi-transparente
            int attackRadius = ATTACK_RANGE;
            g.fillOval((int)(x + size/2 - attackRadius/2), (int)(y + size/2 - attackRadius/2), 
                       attackRadius, attackRadius);
            g.setColor(Color.RED);
            g.drawOval((int)(x + size/2 - attackRadius/2), (int)(y + size/2 - attackRadius/2), 
                       attackRadius, attackRadius);
        }
    }
}