// Guard de inclusión para evitar múltiples inclusiones del header
#ifndef NETWORK_H
#define NETWORK_H

// Inclusión de librerías necesarias
#include <winsock2.h>      // Para funciones de sockets de Windows
#include "game_logic.h"    // Para tipos y estructuras del juego (GameState, EnemyType, etc.)

// ========== CONSTANTES DE MENSAJERÍA ==========

// Tipos de mensajes que se pueden intercambiar entre cliente y servidor
#define MESSAGE_TYPE_GAME_STATE 1      // Mensaje que contiene el estado completo del juego
#define MESSAGE_TYPE_CLIENT_MESSAGE 2  // Mensaje de texto enviado por el cliente

// Tamaño máximo del contenido de un mensaje de cliente
#define MESSAGE_BUFFER_SIZE 256

// ========== ESTRUCTURAS DE DATOS ==========

// Estructura para encapsular mensajes enviados por los clientes
typedef struct {
    int messageType;                            // Tipo de mensaje (usando las constantes definidas arriba)
    int clientId;                              // ID del cliente que envía el mensaje
    char messageContent[MESSAGE_BUFFER_SIZE];   // Contenido del mensaje (máximo 256 caracteres)
} ClientMessage;

// Estructura que representa toda la información de un cliente conectado
typedef struct {
    SOCKET socket;              // Socket de conexión con este cliente específico
    GameState gameState;        // Estado completo del juego para este cliente (matriz, enemigos, frutas, puntuación)
    int isInitialized;          // Flag: 1 = cliente inicializado y listo, 0 = slot libre o cliente desconectado
    int clientId;               // ID único asignado a este cliente (usado para logs y identificación)
    int canSpawnFruits;         // Flag: 1 = puede generar frutas (fase bonus), 0 = no puede generar frutas
    int canSpawnEnemies;        // Flag: 1 = puede generar enemigos (fase normal), 0 = no puede generar enemigos
} ClientData;

// ========== VARIABLES GLOBALES EXTERNAS ==========
// Estas variables están definidas en network.c y son accesibles desde otros archivos

extern SOCKET serverSocket;                // Socket principal del servidor que escucha nuevas conexiones
extern ClientData clients[MAX_CLIENTS];    // Array que almacena la información de todos los clientes conectados
extern int clientCount;                    // Contador actual de clientes conectados (para no exceder MAX_CLIENTS)
extern int nextClientId;                   // Próximo ID que se asignará a un nuevo cliente (se incrementa con cada conexión)

// ========== DECLARACIONES DE FUNCIONES ==========

// --- Funciones de inicialización y limpieza ---

// Inicializa el sistema de red (Winsock) y prepara las estructuras de datos
void InitializeNetwork();

// Limpia recursos de red al cerrar el programa (cierra sockets y limpia Winsock)
void CleanupNetwork();

// Inicia el servidor, crea el socket, hace bind y listen. Retorna 1 si éxito, 0 si fallo
int StartServer();

// --- Funciones de manejo de hilos ---

// Hilo principal que acepta nuevas conexiones de clientes
// Parámetro: lpParam - puntero a datos del hilo (no usado en este caso)
// Retorna: código de salida del hilo
DWORD WINAPI ClientThread(LPVOID lpParam);

// Hilo que maneja la recepción de datos de un cliente específico
// Parámetro: lpParam - puntero al índice del cliente en el array clients[]
// Retorna: código de salida del hilo
DWORD WINAPI HandleClientData(LPVOID lpParam);

// --- Funciones de comunicación ---

// Envía el estado completo del juego a un cliente específico
// Parámetro: clientIndex - índice del cliente en el array clients[]
void SendGameStateToClient(int clientIndex);

// Procesa un mensaje recibido de un cliente (maneja comandos BONUS, BONUSOFF, etc.)
// Parámetros: clientIndex - índice del cliente
//            buffer - datos recibidos del cliente
//            bufferSize - tamaño de los datos recibidos
void ProcessClientMessage(int clientIndex, const char* buffer, int bufferSize);

// --- Funciones de sincronización del juego ---

// Genera un enemigo en el juego de TODOS los clientes conectados
// Parámetros: type - tipo de enemigo a generar
//            iceSpawnRow, iceSpawnCol - posición donde generar (si es enemigo de hielo)
void SpawnEnemyForAllClients(EnemyType type, int iceSpawnRow, int iceSpawnCol);

// Genera una fruta en el juego de TODOS los clientes conectados
// Parámetro: type - tipo de fruta a generar
void SpawnFruitForAllClients(FruitType type);

// Elimina todos los enemigos activos en TODOS los clientes conectados
void ClearAllEnemies();

// Elimina todas las frutas activas en TODOS los clientes conectados
void ClearAllFruits();

// --- Funciones de gestión de clientes ---

// Inicializa la conexión de un nuevo cliente (configura GameState, IDs, flags)
// Parámetro: clientIndex - índice donde se almacenará el nuevo cliente
void InitializeNewClientConnection(int clientIndex);

#endif // NETWORK_H