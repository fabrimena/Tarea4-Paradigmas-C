#include "game_logic.h"
#include <string.h>
#include <stdlib.h>

/**
 * Inicializa el estado del juego con la configuración inicial
 * Establece el mapa, posición del jugador y resetea contadores
 */
void InitializeGame(GameState* gameState) {
    // Matriz del mapa del juego donde:
    // 1 = Plataforma/Pared
    // 0 = Espacio vacío
    // 22 = Zona de bonus especial
    int mapMatrix[MATRIX_HEIGHT][MATRIX_WIDTH] = {
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 22, 22, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
    };
    
    // Copiar la matriz del mapa al estado del juego
    // Convirtiendo los valores numéricos a constantes de celda
    for (int i = 0; i < MATRIX_HEIGHT; i++) {
        for (int j = 0; j < MATRIX_WIDTH; j++) {
            if (mapMatrix[i][j] == 1) {
                gameState->matrix[i][j] = CELL_PLATFORM;  // Plataforma
            } else if (mapMatrix[i][j] == 22) {
                gameState->matrix[i][j] = CELL_BONUS_ZONE;  // Zona de bonus especial
            } else {
                gameState->matrix[i][j] = CELL_EMPTY;  // Espacio vacío
            }
        }
    }
    
    // Establecer posición inicial del jugador
    gameState->playerX = 2;  // Posición X inicial
    gameState->playerY = MATRIX_HEIGHT - 2;  // Posición Y inicial (cerca del suelo)
    
    // Inicializar contadores y arrays
    gameState->enemyCount = 0;  // Sin enemigos al inicio
    gameState->fruitCount = 0;  // Sin frutas al inicio
    gameState->playerScore = 0;  // Puntuación inicial
    
    // Limpiar arrays de enemigos y frutas
    memset(gameState->enemies, 0, sizeof(gameState->enemies));
    memset(gameState->fruits, 0, sizeof(gameState->fruits));
}

/**
 * Wrapper function para inicializar un nuevo cliente
 * Actualmente solo llama a InitializeGame
 */
void InitializeNewClient(GameState* gameState) {
    InitializeGame(gameState);
}

/**
 * Genera un enemigo en el mapa según el tipo especificado
 * Incluye lógica especial para diferentes tipos de enemigos
 */
void SpawnEnemyForClient(GameState* gameState, EnemyType type, int iceSpawnRow, int iceSpawnCol, int canSpawnEnemies) {
    // Verificar si se pueden crear enemigos (NO durante fase bonus)
    if (!canSpawnEnemies) {
        return; // No crear enemigo si está en fase bonus
    }
    
    // Lógica especial para enemigos de hielo: eliminar hielos existentes
    if (type == ENEMY_ICE) {
        for (int i = 0; i < MAX_ENEMIES; i++) {
            if (gameState->enemies[i][3] == 1 && gameState->enemies[i][2] == ENEMY_ICE) {
                gameState->enemies[i][3] = 0;  // Desactivar enemigo
                gameState->enemyCount--;  // Decrementar contador
            }
        }
    }
    
    // Verificar si ya hay demasiados enemigos
    if (gameState->enemyCount >= MAX_ENEMIES) return;
    
    int x, y;  // Coordenadas de aparición
    
    // Lógica de posicionamiento según tipo de enemigo
    if (type == ENEMY_FOCA) {
        // Las focas aparecen en los bordes laterales
        x = (rand() % 2 == 0) ? 1 : MATRIX_WIDTH - 2;
        int attempts = 0;
        
        // Buscar una posición válida (espacio vacío sobre una plataforma)
        do {
            y = rand() % (MATRIX_HEIGHT - 3) + 1;
            attempts++;
        } while (attempts < 20 && (gameState->matrix[y][x] != CELL_EMPTY || 
                 gameState->matrix[y + 1][x] != CELL_PLATFORM));
        
        // Si no se encuentra posición válida, usar posición por defecto
        if (attempts >= 20) {
            y = MATRIX_HEIGHT - 2;
        }
    } else if (type == ENEMY_ICE) {
        // Los hielos usan coordenadas específicas
        x = iceSpawnCol;
        y = iceSpawnRow;
    } else {
        // Otros enemigos aparecen aleatoriamente en el suelo
        x = rand() % (MATRIX_WIDTH - 2) + 1;
        y = MATRIX_HEIGHT - 2;
    }
    
    // Buscar un slot vacío en el array de enemigos
    for (int i = 0; i < MAX_ENEMIES; i++) {
        if (gameState->enemies[i][3] == 0) {  // Slot vacío encontrado
            gameState->enemies[i][0] = x;      // Coordenada X
            gameState->enemies[i][1] = y;      // Coordenada Y
            gameState->enemies[i][2] = type;   // Tipo de enemigo
            gameState->enemies[i][3] = 1;      // Marcar como activo
            gameState->enemyCount++;           // Incrementar contador
            break;
        }
    }
}

/**
 * Genera una fruta en el mapa según el tipo especificado
 */
void SpawnFruitForClient(GameState* gameState, FruitType type, int canSpawnFruits) {
    // Verificar si se pueden crear frutas
    if (!canSpawnFruits) {
        return; // No crear fruta si no está habilitado
    }
    
    // Verificar si ya hay demasiadas frutas
    if (gameState->fruitCount >= MAX_FRUITS) return;
    
    int x, y;  // Coordenadas de aparición
    int attempts = 0;
    
    // Buscar una posición válida para la fruta
    do {
        x = rand() % MATRIX_WIDTH;
        y = rand() % (MATRIX_HEIGHT - 1);
        attempts++;
    } while (attempts < 50 && (gameState->matrix[y][x] != CELL_EMPTY || 
             (y + 1 < MATRIX_HEIGHT && gameState->matrix[y + 1][x] != CELL_PLATFORM)));
    
    // Si no se encuentra posición válida, usar posición por defecto
    if (attempts >= 50) {
        x = rand() % MATRIX_WIDTH;
        y = MATRIX_HEIGHT - 3;
    }
    
    // Buscar un slot vacío en el array de frutas
    for (int i = 0; i < MAX_FRUITS; i++) {
        if (gameState->fruits[i][3] == 0) {  // Slot vacío encontrado
            gameState->fruits[i][0] = x;     // Coordenada X
            gameState->fruits[i][1] = y;     // Coordenada Y
            gameState->fruits[i][2] = type;  // Tipo de fruta
            gameState->fruits[i][3] = 1;     // Marcar como activo
            gameState->fruitCount++;         // Incrementar contador
            break;
        }
    }
}

/**
 * Limpia enemigos que han salido de los límites del mapa
 * Específicamente para enemigos de hielo que caen fuera del mapa
 */
void CleanupOutOfBoundsEnemiesForClient(GameState* gameState) {
    for (int i = 0; i < MAX_ENEMIES; i++) {
        if (gameState->enemies[i][3] == 1) {  // Enemigo activo
            int x = gameState->enemies[i][0];
            int y = gameState->enemies[i][1];
            int type = gameState->enemies[i][2];
            
            // Verificar si el enemigo de hielo está fuera de límites
            if (type == ENEMY_ICE && y >= MATRIX_HEIGHT) {
                gameState->enemies[i][3] = 0;  // Desactivar enemigo
                gameState->enemyCount--;       // Decrementar contador
            }
        }
    }
}

/**
 * Actualiza el estado completo del juego
 * Restablece el mapa y coloca todos los elementos en sus posiciones
 */
void UpdateGameForClient(GameState* gameState) {
    // Limpiar enemigos fuera de límites
    CleanupOutOfBoundsEnemiesForClient(gameState);
    
    // Restablece la matriz del mapa base (misma que en InitializeGame)
    int mapMatrix[MATRIX_HEIGHT][MATRIX_WIDTH] = {
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 22, 22, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
    };
    
    // Restaurar la matriz del mapa base
    for (int i = 0; i < MATRIX_HEIGHT; i++) {
        for (int j = 0; j < MATRIX_WIDTH; j++) {
            if (mapMatrix[i][j] == 1) {
                gameState->matrix[i][j] = CELL_PLATFORM;
            } else if (mapMatrix[i][j] == 22) {
                gameState->matrix[i][j] = CELL_BONUS_ZONE;  // Preservar zona de bonus
            } else {
                gameState->matrix[i][j] = CELL_EMPTY;
            }
        }
    }
    
    // Colocar al jugador en su posición actual
    gameState->matrix[gameState->playerY][gameState->playerX] = CELL_PLAYER;
    
    // Colocar enemigos activos en el mapa (excepto hielo)
    for (int i = 0; i < MAX_ENEMIES; i++) {
        if (gameState->enemies[i][3] == 1) {  // Enemigo activo
            int x = gameState->enemies[i][0];
            int y = gameState->enemies[i][1];
            int type = gameState->enemies[i][2];
            
            // Los enemigos de hielo no se muestran en la matriz
            if (type != ENEMY_ICE && x >= 0 && x < MATRIX_WIDTH && y >= 0 && y < MATRIX_HEIGHT) {
                if (gameState->matrix[y][x] == CELL_EMPTY) {
                    // Calcular el tipo de celda según el tipo de enemigo
                    gameState->matrix[y][x] = CELL_ENEMY_FOCA + type - 1;
                }
            }
        }
    }
    
    // Colocar frutas activas en el mapa
    for (int i = 0; i < MAX_FRUITS; i++) {
        if (gameState->fruits[i][3] == 1) {  // Fruta activa
            int x = gameState->fruits[i][0];
            int y = gameState->fruits[i][1];
            int type = gameState->fruits[i][2];
            
            if (x >= 0 && x < MATRIX_WIDTH && y >= 0 && y < MATRIX_HEIGHT) {
                if (gameState->matrix[y][x] == CELL_EMPTY) {
                    // Calcular el tipo de celda según el tipo de fruta
                    gameState->matrix[y][x] = CELL_FRUIT_NARANJA + type - 1;
                }
            }
        }
    }
}

/**
 * Obtiene la puntuación correspondiente a un tipo de fruta específico
 * @param type Tipo de fruta del cual obtener la puntuación
 * @return Valor entero de puntos que otorga la fruta
 */
int GetFruitScore(FruitType type) {
    switch (type) {
        case FRUIT_NARANJA: return SCORE_NARANJA;      // Puntuación por naranja
        case FRUIT_BANANO: return SCORE_BANANO;        // Puntuación por banano
        case FRUIT_BERENJENA: return SCORE_BERENJENA;  // Puntuación por berenjena
        case FRUIT_LECHUGA: return SCORE_LECHUGA;      // Puntuación por lechuga
        default: return 0;  // Sin puntuación para tipos desconocidos
    }
}

/**
 * Obtiene el nombre en texto legible de un tipo de fruta
 * @param type Tipo de fruta del cual obtener el nombre
 * @return String constante con el nombre de la fruta
 */
const char* GetFruitName(FruitType type) {
    switch (type) {
        case FRUIT_NARANJA: return "Naranja";      // Nombre de la naranja
        case FRUIT_BANANO: return "Banano";        // Nombre del banano
        case FRUIT_BERENJENA: return "Berenjena";  // Nombre de la berenjena
        case FRUIT_LECHUGA: return "Lechuga";      // Nombre de la lechuga
        default: return "Desconocida";  // Nombre por defecto para tipos no reconocidos
    }
}