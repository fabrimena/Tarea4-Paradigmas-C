#include "network.h"
#include "ui.h"
#include <ws2tcpip.h>
#include <stdio.h>
#include <string.h>

// Variables globales para el manejo de la red
SOCKET serverSocket;                    // Socket principal del servidor
ClientData clients[MAX_CLIENTS];       // Array para almacenar datos de todos los clientes
int clientCount = 0;                   // Contador de clientes conectados actualmente
int nextClientId = 1;                  // ID que se asignará al próximo cliente que se conecte

// Función para inicializar el sistema de red
void InitializeNetwork() {
    // Inicializar todos los slots de clientes como vacíos/inactivos
    for (int i = 0; i < MAX_CLIENTS; i++) {
        clients[i].socket = INVALID_SOCKET;    // Socket inválido = slot libre
        clients[i].isInitialized = 0;          // Cliente no inicializado
        clients[i].clientId = 0;               // Sin ID asignado
        clients[i].canSpawnFruits = 0;         // Por defecto no puede generar frutas
        clients[i].canSpawnEnemies = 1;        // Por defecto puede generar enemigos
    }
    
    // Inicializar Winsock (librería de sockets de Windows)
    WSADATA wsaData;
    if (WSAStartup(MAKEWORD(2, 2), &wsaData) != 0) {
        LogMessage("Error inicializando Winsock");
    }
}

// Función para limpiar recursos de red al cerrar el programa
void CleanupNetwork() {
    closesocket(serverSocket);  // Cerrar socket del servidor
    WSACleanup();              // Limpiar Winsock
}

// Función para iniciar el servidor y ponerlo a escuchar conexiones
int StartServer() {
    // Crear socket TCP
    serverSocket = socket(AF_INET, SOCK_STREAM, 0);
    if (serverSocket == INVALID_SOCKET) {
        LogMessage("Error creando socket del servidor");
        return 0;  // Retorna 0 indicando fallo
    }

    // Configurar dirección del servidor
    struct sockaddr_in serverAddr;
    serverAddr.sin_family = AF_INET;           // Protocolo IPv4
    serverAddr.sin_addr.s_addr = INADDR_ANY;   // Escuchar en todas las interfaces de red
    serverAddr.sin_port = htons(PORT);         // Puerto convertido a network byte order

    // Asociar el socket con la dirección y puerto
    if (bind(serverSocket, (struct sockaddr*)&serverAddr, sizeof(serverAddr)) == SOCKET_ERROR) {
        LogMessage("Error en bind");
        closesocket(serverSocket);
        return 0;
    }

    // Poner el socket en modo escucha
    if (listen(serverSocket, MAX_CLIENTS) == SOCKET_ERROR) {
        LogMessage("Error en listen");
        closesocket(serverSocket);
        return 0;
    }

    LogMessage("Servidor iniciado en puerto 8080");
    return 1;  // Retorna 1 indicando éxito
}

// Función para enviar el estado del juego a un cliente específico
void SendGameStateToClient(int clientIndex) {
    // Verificar que el índice de cliente sea válido
    if (clientIndex < 0 || clientIndex >= MAX_CLIENTS || !clients[clientIndex].isInitialized) {
        return;
    }
    
    // Buffer para preparar los datos a enviar
    char buffer[BUFFER_SIZE];
    int offset = 0;  // Offset para ir construyendo el buffer
    
    // Obtener referencia al estado del juego de este cliente
    GameState* clientGameState = &clients[clientIndex].gameState;
    
    // Copiar matriz del juego al buffer
    memcpy(buffer + offset, &clientGameState->matrix, sizeof(clientGameState->matrix));
    offset += sizeof(clientGameState->matrix);
    
    // Copiar información de enemigos (cantidad y array)
    memcpy(buffer + offset, &clientGameState->enemyCount, sizeof(int));
    offset += sizeof(int);
    memcpy(buffer + offset, clientGameState->enemies, sizeof(clientGameState->enemies));
    offset += sizeof(clientGameState->enemies);
    
    // Copiar información de frutas (cantidad y array)
    memcpy(buffer + offset, &clientGameState->fruitCount, sizeof(int));
    offset += sizeof(int);
    memcpy(buffer + offset, clientGameState->fruits, sizeof(clientGameState->fruits));
    offset += sizeof(clientGameState->fruits);
    
    // Copiar puntuación del jugador
    memcpy(buffer + offset, &clientGameState->playerScore, sizeof(int));
    offset += sizeof(int);
    
    // Enviar datos al cliente si tiene socket válido
    if (clients[clientIndex].socket != INVALID_SOCKET) {
        send(clients[clientIndex].socket, buffer, offset, 0);
        
        // LIMPIAR enemigos del servidor después de enviar
        // Esto evita duplicados en el próximo envío
        for (int i = 0; i < MAX_ENEMIES; i++) {
            clientGameState->enemies[i][3] = 0; // Desactivar enemigo
        }
        clientGameState->enemyCount = 0;
        
        // LIMPIAR frutas del servidor después de enviar
        // Mismo propósito que con los enemigos
        for (int i = 0; i < MAX_FRUITS; i++) {
            clientGameState->fruits[i][3] = 0; // Desactivar fruta
        }
        clientGameState->fruitCount = 0;
    }
}

// Función para procesar mensajes recibidos desde el cliente
void ProcessClientMessage(int clientIndex, const char* buffer, int bufferSize) {
    // Crear buffer temporal para manejar el mensaje como string
    char tempBuffer[512];
    int copySize = bufferSize < 511 ? bufferSize : 511;  // Evitar overflow
    memcpy(tempBuffer, buffer, copySize);
    tempBuffer[copySize] = '\0';  // Asegurar terminación de string
    
    // VERIFICAR si el mensaje indica fin de fase bonus
    if (strstr(tempBuffer, "BONUSOFF") != NULL) {
        clients[clientIndex].canSpawnFruits = 0;   // Deshabilitar generación de frutas
        clients[clientIndex].canSpawnEnemies = 1;  // Habilitar generación de enemigos
        
        // Log para debugging
        char logMsg[256];
        sprintf(logMsg, "Cliente %d - Fin fase bonus: frutas OFF, enemigos ON", 
                clients[clientIndex].clientId);
        LogMessage(logMsg);
        printf("SERVIDOR: %s\n", logMsg);
        
        // Debug adicional para verificar cambios
        printf("DEBUG: Cliente %d - canSpawnFruits = %d, canSpawnEnemies = %d\n", 
               clients[clientIndex].clientId, clients[clientIndex].canSpawnFruits, clients[clientIndex].canSpawnEnemies);
        return;
    }
    
    // VERIFICAR si el mensaje indica inicio de fase bonus
    if (strstr(tempBuffer, "BONUS") != NULL) {
        clients[clientIndex].canSpawnFruits = 1;   // Habilitar generación de frutas
        clients[clientIndex].canSpawnEnemies = 0;  // Deshabilitar generación de enemigos
        
        // Log para debugging
        char logMsg[256];
        sprintf(logMsg, "Cliente %d - Inicio fase bonus: frutas ON, enemigos OFF", 
                clients[clientIndex].clientId);
        LogMessage(logMsg);
        printf("SERVIDOR: %s\n", logMsg);
        
        // Debug adicional para verificar cambios
        printf("DEBUG: Cliente %d - canSpawnFruits = %d, canSpawnEnemies = %d\n", 
               clients[clientIndex].clientId, clients[clientIndex].canSpawnFruits, clients[clientIndex].canSpawnEnemies);
        return;
    }
    
    // Si no es mensaje de bonus, procesar como mensaje estructurado
    ClientMessage* message = (ClientMessage*)buffer;
    
    // Verificar tipo de mensaje
    if (message->messageType == MESSAGE_TYPE_CLIENT_MESSAGE) {
        // Verificar también en mensaje estructurado si contiene "BONUSOFF"
        if (strstr(message->messageContent, "BONUSOFF") != NULL) {
            clients[clientIndex].canSpawnFruits = 0;
            clients[clientIndex].canSpawnEnemies = 1;
            
            char logMsg[256];
            sprintf(logMsg, "Cliente %d - Fin fase bonus (msg estructurado): frutas OFF, enemigos ON", 
                    clients[clientIndex].clientId);
            LogMessage(logMsg);
            printf("SERVIDOR: %s\n", logMsg);
            printf("DEBUG: Cliente %d - canSpawnFruits = %d, canSpawnEnemies = %d\n", 
                   clients[clientIndex].clientId, clients[clientIndex].canSpawnFruits, clients[clientIndex].canSpawnEnemies);
            return;
        }
        
        // Verificar también en mensaje estructurado si contiene "BONUS"
        if (strstr(message->messageContent, "BONUS") != NULL) {
            clients[clientIndex].canSpawnFruits = 1;
            clients[clientIndex].canSpawnEnemies = 0;
            
            char logMsg[256];
            sprintf(logMsg, "Cliente %d - Inicio fase bonus (msg estructurado): frutas ON, enemigos OFF", 
                    clients[clientIndex].clientId);
            LogMessage(logMsg);
            printf("SERVIDOR: %s\n", logMsg);
            printf("DEBUG: Cliente %d - canSpawnFruits = %d, canSpawnEnemies = %d\n", 
                   clients[clientIndex].clientId, clients[clientIndex].canSpawnFruits, clients[clientIndex].canSpawnEnemies);
            return;
        }
        
        // Si no es mensaje de bonus, loguear mensaje normal
        char logMsg[512];
        sprintf(logMsg, "Mensaje del Cliente %d: %s", 
                clients[clientIndex].clientId, 
                message->messageContent);
        LogMessage(logMsg);
        printf("SERVIDOR RECIBIO: Cliente %d dice: '%s'\n", 
               clients[clientIndex].clientId, 
               message->messageContent);
    }
}

// Función para generar un enemigo en todos los clientes conectados
void SpawnEnemyForAllClients(EnemyType type, int iceSpawnRow, int iceSpawnCol) {
    // Iterar por todos los slots de clientes
    for (int i = 0; i < MAX_CLIENTS; i++) {
        // Solo procesar clientes que estén inicializados y conectados
        if (clients[i].isInitialized && clients[i].socket != INVALID_SOCKET) {
            // Generar enemigo para este cliente, pasando su flag de spawn
            SpawnEnemyForClient(&clients[i].gameState, type, iceSpawnRow, iceSpawnCol, clients[i].canSpawnEnemies);
            UpdateGameForClient(&clients[i].gameState);   // Actualizar lógica del juego
            SendGameStateToClient(i);                     // Enviar estado actualizado
        }
    }
}

// Función para generar una fruta en todos los clientes conectados
void SpawnFruitForAllClients(FruitType type) {
    // Iterar por todos los slots de clientes
    for (int i = 0; i < MAX_CLIENTS; i++) {
        // Solo procesar clientes que estén inicializados y conectados
        if (clients[i].isInitialized && clients[i].socket != INVALID_SOCKET) {
            // Generar fruta para este cliente, pasando su flag de spawn
            SpawnFruitForClient(&clients[i].gameState, type, clients[i].canSpawnFruits);
            UpdateGameForClient(&clients[i].gameState);   // Actualizar lógica del juego
            SendGameStateToClient(i);                     // Enviar estado actualizado
        }
    }
}

// Función para limpiar todos los enemigos de todos los clientes
void ClearAllEnemies() {
    for (int i = 0; i < MAX_CLIENTS; i++) {
        if (clients[i].isInitialized && clients[i].socket != INVALID_SOCKET) {
            // Desactivar todos los enemigos
            for (int j = 0; j < MAX_ENEMIES; j++) {
                clients[i].gameState.enemies[j][3] = 0;  // 0 = inactivo
            }
            clients[i].gameState.enemyCount = 0;         // Resetear contador
            UpdateGameForClient(&clients[i].gameState);
            SendGameStateToClient(i);
        }
    }
}

// Función para limpiar todas las frutas de todos los clientes
void ClearAllFruits() {
    for (int i = 0; i < MAX_CLIENTS; i++) {
        if (clients[i].isInitialized && clients[i].socket != INVALID_SOCKET) {
            // Desactivar todas las frutas
            for (int j = 0; j < MAX_FRUITS; j++) {
                clients[i].gameState.fruits[j][3] = 0;   // 0 = inactivo
            }
            clients[i].gameState.fruitCount = 0;         // Resetear contador
            UpdateGameForClient(&clients[i].gameState);
            SendGameStateToClient(i);
        }
    }
}

// Función para inicializar un nuevo cliente que se acaba de conectar
void InitializeNewClientConnection(int clientIndex) {
    InitializeNewClient(&clients[clientIndex].gameState);  // Inicializar estado del juego
    
    // Configurar datos del cliente
    clients[clientIndex].isInitialized = 1;                // Marcar como inicializado
    clients[clientIndex].clientId = nextClientId++;        // Asignar ID único y incrementar contador
    clients[clientIndex].canSpawnFruits = 0;               // Inicialmente sin frutas
    clients[clientIndex].canSpawnEnemies = 1;              // Inicialmente con enemigos
    
    UpdateGameForClient(&clients[clientIndex].gameState);  // Actualizar estado inicial
}

// Hilo para manejar la recepción de datos de un cliente específico
DWORD WINAPI HandleClientData(LPVOID lpParam) {
    int clientIndex = *(int*)lpParam;           // Obtener índice del cliente
    char receiveBuffer[BUFFER_SIZE];            // Buffer para recibir datos
    int bytesReceived;                          // Cantidad de bytes recibidos
    
    // Loop principal para recibir datos mientras el cliente esté conectado
    while (clients[clientIndex].socket != INVALID_SOCKET && 
           clients[clientIndex].isInitialized) {
        
        // Intentar recibir datos del cliente
        bytesReceived = recv(clients[clientIndex].socket, receiveBuffer, sizeof(receiveBuffer), 0);
        
        if (bytesReceived > 0) {
            // Se recibieron datos exitosamente, procesarlos
            ProcessClientMessage(clientIndex, receiveBuffer, bytesReceived);
        } else if (bytesReceived == 0) {
            // Cliente se desconectó gracefully
            printf("Cliente %d desconectado\n", clients[clientIndex].clientId);
            closesocket(clients[clientIndex].socket);
            clients[clientIndex].socket = INVALID_SOCKET;
            clients[clientIndex].isInitialized = 0;
            clientCount--;
            break;
        } else {
            // Error en recv
            int error = WSAGetLastError();
            if (error != WSAEWOULDBLOCK) {  // WSAEWOULDBLOCK es normal en sockets no bloqueantes
                printf("Error recibiendo datos del cliente %d: %d\n", 
                       clients[clientIndex].clientId, error);
                closesocket(clients[clientIndex].socket);
                clients[clientIndex].socket = INVALID_SOCKET;
                clients[clientIndex].isInitialized = 0;
                clientCount--;
                break;
            }
        }
        
        Sleep(10); // Pequeña pausa para no saturar la CPU
    }
    
    return 0;
}

// Hilo principal para aceptar nuevas conexiones de clientes
DWORD WINAPI ClientThread(LPVOID lpParam) {
    (void)lpParam;  // Parámetro no utilizado
    
    // Loop infinito para aceptar conexiones
    while (1) {
        struct sockaddr_in clientAddr;
        int clientAddrLen = sizeof(clientAddr);
        
        // Bloquear hasta que llegue una nueva conexión
        SOCKET clientSocket = accept(serverSocket, (struct sockaddr*)&clientAddr, &clientAddrLen);
        
        // Si la conexión es válida y hay espacio para más clientes
        if (clientSocket != INVALID_SOCKET && clientCount < MAX_CLIENTS) {
            int clientIndex = -1;
            
            // Buscar un slot libre para el nuevo cliente
            for (int i = 0; i < MAX_CLIENTS; i++) {
                if (clients[i].socket == INVALID_SOCKET || !clients[i].isInitialized) {
                    clientIndex = i;
                    break;
                }
            }
            
            // Si se encontró un slot libre
            if (clientIndex != -1) {
                clients[clientIndex].socket = clientSocket;  // Asignar socket
                clientCount++;                               // Incrementar contador
                
                InitializeNewClientConnection(clientIndex);  // Inicializar cliente
                
                // Log de nueva conexión
                char logMsg[256];
                sprintf(logMsg, "Cliente %d conectado. Total: %d", clients[clientIndex].clientId, clientCount);
                LogMessage(logMsg);
                
                SendGameStateToClient(clientIndex);  // Enviar estado inicial
                
                // Crear hilo separado para manejar los datos de este cliente
                HANDLE clientDataThread = CreateThread(NULL, 0, HandleClientData, &clientIndex, 0, NULL);
                if (clientDataThread == NULL) {
                    printf("Error creando hilo para cliente %d\n", clients[clientIndex].clientId);
                } else {
                    CloseHandle(clientDataThread); // Liberar handle inmediatamente (no lo necesitamos)
                }
            }
        }
    }
    return 0;
}