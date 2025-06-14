#ifndef GAME_LOGIC_H
#define GAME_LOGIC_H

#include "constants.h"

// Enumeración que define los tipos de enemigos disponibles en el juego
typedef enum {
    ENEMY_NONE = 0,    // Sin enemigo
    ENEMY_FOCA = 1,    // Enemigo tipo foca
    ENEMY_BIRD = 2,    // Enemigo tipo pájaro
    ENEMY_ICE = 3      // Enemigo tipo hielo
} EnemyType;

// Enumeración que define los tipos de frutas disponibles en el juego
typedef enum {
    FRUIT_NARANJA = 0,    // Fruta naranja
    FRUIT_BANANO = 1,     // Fruta banano
    FRUIT_BERENJENA = 2,  // Fruta berenjena
    FRUIT_LECHUGA = 3     // Fruta lechuga
} FruitType;

// Estructura principal que mantiene el estado completo del juego
typedef struct {
    int matrix[MATRIX_HEIGHT][MATRIX_WIDTH];  // Matriz del mapa del juego
    int playerX, playerY;                     // Posición actual del jugador (X, Y)
    int enemies[MAX_ENEMIES][4];              // Array de enemigos [x, y, tipo, activo]
    int fruits[MAX_FRUITS][4];                // Array de frutas [x, y, tipo, activo]
    int enemyCount;                           // Contador actual de enemigos activos
    int fruitCount;                           // Contador actual de frutas activas
    int playerScore;                          // Puntuación del jugador
} GameState;

// Funciones principales del motor de juego

/**
 * Inicializa un nuevo juego con valores por defecto
 * @param gameState Puntero al estado del juego a inicializar
 */
void InitializeGame(GameState* gameState);

/**
 * Inicializa el estado para un nuevo cliente conectado
 * @param gameState Puntero al estado del juego a inicializar
 */
void InitializeNewClient(GameState* gameState);

/**
 * Genera un nuevo enemigo en el mapa para el cliente
 * @param gameState Puntero al estado del juego
 * @param type Tipo de enemigo a generar
 * @param iceSpawnRow Fila de aparición para enemigos de hielo
 * @param iceSpawnCol Columna de aparición para enemigos de hielo
 * @param canSpawnEnemies Flag que indica si se pueden generar enemigos
 */
void SpawnEnemyForClient(GameState* gameState, EnemyType type, int iceSpawnRow, int iceSpawnCol, int canSpawnEnemies);

/**
 * Genera una nueva fruta en el mapa para el cliente
 * @param gameState Puntero al estado del juego
 * @param type Tipo de fruta a generar
 * @param canSpawnFruits Flag que indica si se pueden generar frutas
 */
void SpawnFruitForClient(GameState* gameState, FruitType type, int canSpawnFruits);

/**
 * Limpia enemigos que han salido de los límites del mapa
 * @param gameState Puntero al estado del juego
 */
void CleanupOutOfBoundsEnemiesForClient(GameState* gameState);

/**
 * Actualiza el estado general del juego para el cliente
 * @param gameState Puntero al estado del juego a actualizar
 */
void UpdateGameForClient(GameState* gameState);

/**
 * Obtiene la puntuación correspondiente a un tipo de fruta
 * @param type Tipo de fruta
 * @return Puntuación de la fruta
 */
int GetFruitScore(FruitType type);

/**
 * Obtiene el nombre en texto de un tipo de fruta
 * @param type Tipo de fruta
 * @return Nombre de la fruta como string
 */
const char* GetFruitName(FruitType type);

#endif