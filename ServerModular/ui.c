#include "ui.h"
#include "network.h"
#include "constants.h"
#include <stdio.h>
#include <stdlib.h>

// Variables globales
HWND hwnd;                  // Handle de la ventana principal
int iceSpawnRow = 0;       // Fila donde spawneará el hielo (inicializado en 0)
int iceSpawnCol = 10;      // Columna donde spawneará el hielo (inicializado en 10)

/**
 * Inicializa la interfaz de usuario del servidor
 * @param hInstance - Instancia de la aplicación
 * @param nCmdShow - Modo de visualización de la ventana
 * @return 1 si la inicialización fue exitosa, 0 si falló
 */
int InitializeUI(HINSTANCE hInstance, int nCmdShow) {
    const char CLASS_NAME[] = "GameServerWindow";
    
    // Configuración de la clase de ventana
    WNDCLASS wc = {};
    wc.lpfnWndProc = WindowProc;                    // Función de callback para mensajes
    wc.hInstance = hInstance;                       // Instancia de la aplicación
    wc.lpszClassName = CLASS_NAME;                  // Nombre de la clase
    wc.hbrBackground = (HBRUSH)(COLOR_WINDOW + 1);  // Color de fondo
    wc.hCursor = LoadCursor(NULL, IDC_ARROW);       // Cursor por defecto

    // Registrar la clase de ventana
    RegisterClass(&wc);

    // Crear la ventana principal
    hwnd = CreateWindowEx(
        0,                                          // Estilos extendidos
        CLASS_NAME,                                 // Nombre de la clase
        "Servidor del Juego de Plataformas",      // Título de la ventana
        WS_OVERLAPPEDWINDOW,                       // Estilo de ventana estándar
        CW_USEDEFAULT, CW_USEDEFAULT,             // Posición x, y (automática)
        700, 500,                                  // Ancho y alto de la ventana
        NULL, NULL,                                // Ventana padre y menú
        hInstance, NULL                            // Instancia y parámetros adicionales
    );

    // Verificar si la ventana se creó correctamente
    if (hwnd == NULL) {
        return 0;  // Error en la creación
    }

    // Mostrar y actualizar la ventana
    ShowWindow(hwnd, nCmdShow);
    UpdateWindow(hwnd);
    
    return 1;  // Éxito
}

/**
 * Función de callback para procesar mensajes de la ventana
 * @param hwnd - Handle de la ventana
 * @param uMsg - Tipo de mensaje
 * @param wParam - Parámetro adicional del mensaje
 * @param lParam - Parámetro adicional del mensaje
 * @return Resultado del procesamiento del mensaje
 */
LRESULT CALLBACK WindowProc(HWND hwnd, UINT uMsg, WPARAM wParam, LPARAM lParam) {
    switch (uMsg) {
    case WM_CREATE:
        // ========== SECCIÓN DE ENEMIGOS ==========
        
        // Botón para generar enemigo Foca
        CreateWindow("BUTTON", "Generar Foca",
            WS_TABSTOP | WS_VISIBLE | WS_CHILD | BS_DEFPUSHBUTTON,
            10, 10, 150, 30, hwnd, (HMENU)ID_BTN_ENEMY1, NULL, NULL);
            
        // Botón para generar enemigo Ave
        CreateWindow("BUTTON", "Generar Ave",
            WS_TABSTOP | WS_VISIBLE | WS_CHILD | BS_DEFPUSHBUTTON,
            10, 50, 150, 30, hwnd, (HMENU)ID_BTN_ENEMY2, NULL, NULL);
            
        // ========== CONTROLES PARA ENEMIGO HIELO ==========
        
        // Etiqueta para la fila del hielo
        CreateWindow("STATIC", "Fila ICE:",
            WS_VISIBLE | WS_CHILD,
            10, 170, 70, 20, hwnd, (HMENU)ID_STATIC_ICE_ROW, NULL, NULL);
            
        // Campo de entrada para la fila del hielo
        CreateWindow("EDIT", "0",
            WS_VISIBLE | WS_CHILD | WS_BORDER | ES_NUMBER,
            85, 170, 40, 20, hwnd, (HMENU)ID_EDIT_ICE_ROW, NULL, NULL);
            
        // Etiqueta para la columna del hielo
        CreateWindow("STATIC", "Col ICE:",
            WS_VISIBLE | WS_CHILD,
            10, 195, 70, 20, hwnd, (HMENU)ID_STATIC_ICE_COL, NULL, NULL);
            
        // Campo de entrada para la columna del hielo
        CreateWindow("EDIT", "10",
            WS_VISIBLE | WS_CHILD | WS_BORDER | ES_NUMBER,
            85, 195, 40, 20, hwnd, (HMENU)ID_EDIT_ICE_COL, NULL, NULL);
        
        // Botón para generar enemigo Hielo
        CreateWindow("BUTTON", "Generar Hielo",
            WS_TABSTOP | WS_VISIBLE | WS_CHILD | BS_DEFPUSHBUTTON,
            10, 220, 150, 30, hwnd, (HMENU)ID_BTN_ENEMY3, NULL, NULL);

        // ========== SECCIÓN DE FRUTAS ==========
        
        // Botón para generar fruta Naranja (100 puntos)
        CreateWindow("BUTTON", "Naranja (100)",
            WS_TABSTOP | WS_VISIBLE | WS_CHILD | BS_DEFPUSHBUTTON,
            170, 10, 150, 30, hwnd, (HMENU)ID_BTN_FRUIT1, NULL, NULL);
            
        // Botón para generar fruta Banano (200 puntos)
        CreateWindow("BUTTON", "Banano (200)",
            WS_TABSTOP | WS_VISIBLE | WS_CHILD | BS_DEFPUSHBUTTON,
            170, 50, 150, 30, hwnd, (HMENU)ID_BTN_FRUIT2, NULL, NULL);
            
        // Botón para generar fruta Berenjena (300 puntos)
        CreateWindow("BUTTON", "Berenjena (300)",
            WS_TABSTOP | WS_VISIBLE | WS_CHILD | BS_DEFPUSHBUTTON,
            170, 90, 150, 30, hwnd, (HMENU)ID_BTN_FRUIT3, NULL, NULL);
            
        // Botón para generar fruta Lechuga (400 puntos)
        CreateWindow("BUTTON", "Lechuga (400)",
            WS_TABSTOP | WS_VISIBLE | WS_CHILD | BS_DEFPUSHBUTTON,
            170, 130, 150, 30, hwnd, (HMENU)ID_BTN_FRUIT4, NULL, NULL);
            
        // ========== LOG DE ACTIVIDAD ==========
        
        // Lista para mostrar los mensajes de log
        CreateWindow("LISTBOX", NULL,
            WS_CHILD | WS_VISIBLE | WS_VSCROLL | LBS_NOTIFY,
            340, 10, 320, 400, hwnd, (HMENU)ID_LISTBOX, NULL, NULL);
        break;

    case WM_COMMAND:
        // Procesar eventos de los botones
        switch (LOWORD(wParam)) {
        case ID_BTN_ENEMY1:
            // Generar enemigo Foca en posición (0,0)
            SpawnEnemyForAllClients(ENEMY_FOCA, 0, 0);
            LogMessage("Enemigo Foca generado para todos los clientes");
            break;
            
        case ID_BTN_ENEMY2:
            // Generar enemigo Ave en posición (0,0)
            SpawnEnemyForAllClients(ENEMY_BIRD, 0, 0);
            LogMessage("Enemigo Ave generado para todos los clientes");
            break;
            
        case ID_BTN_ENEMY3:
            // Leer las coordenadas personalizadas para el hielo
            ReadIceSpawnCoordinates();
            // Generar enemigo Hielo en la posición especificada
            SpawnEnemyForAllClients(ENEMY_ICE, iceSpawnRow, iceSpawnCol);
            {
                // Crear mensaje de log con las coordenadas
                char logMsg[256];
                sprintf(logMsg, "Enemigo Hielo generado en posición (%d, %d) para todos los clientes", 
                        iceSpawnCol, iceSpawnRow);
                LogMessage(logMsg);
            }
            break;
            
        case ID_BTN_FRUIT1:
            // Generar fruta Naranja (100 puntos)
            SpawnFruitForAllClients(FRUIT_NARANJA);
            LogMessage("Fruta Naranja generada para todos los clientes (100 puntos)");
            break;
            
        case ID_BTN_FRUIT2:
            // Generar fruta Banano (200 puntos)
            SpawnFruitForAllClients(FRUIT_BANANO);
            LogMessage("Fruta Banano generada para todos los clientes (200 puntos)");
            break;
            
        case ID_BTN_FRUIT3:
            // Generar fruta Berenjena (300 puntos)
            SpawnFruitForAllClients(FRUIT_BERENJENA);
            LogMessage("Fruta Berenjena generada para todos los clientes (300 puntos)");
            break;
            
        case ID_BTN_FRUIT4:
            // Generar fruta Lechuga (400 puntos)
            SpawnFruitForAllClients(FRUIT_LECHUGA);
            LogMessage("Fruta Lechuga generada para todos los clientes (400 puntos)");
            break;
        }
        break;

    case WM_DESTROY:
        // Cerrar la aplicación cuando se destruya la ventana
        PostQuitMessage(0);
        return 0;
    }
    
    // Procesar otros mensajes con el comportamiento por defecto
    return DefWindowProc(hwnd, uMsg, wParam, lParam);
}

/**
 * Añade un mensaje al log de actividad en la interfaz
 * @param message - Mensaje a mostrar en el log
 */
void LogMessage(const char* message) {
    // Obtener el handle del control ListBox
    HWND hListBox = GetDlgItem(hwnd, ID_LISTBOX);
    if (hListBox) {
        // Añadir el mensaje al final de la lista
        SendMessage(hListBox, LB_ADDSTRING, 0, (LPARAM)message);
        // Hacer scroll automático para mostrar el último mensaje
        SendMessage(hListBox, LB_SETTOPINDEX, SendMessage(hListBox, LB_GETCOUNT, 0, 0) - 1, 0);
    }
}

/**
 * Lee las coordenadas ingresadas por el usuario para el spawn del hielo
 * y las valida para asegurar que estén dentro de los límites del mapa
 */
void ReadIceSpawnCoordinates() {
    char buffer[10];
    
    // Leer la fila desde el campo de texto
    GetWindowText(GetDlgItem(hwnd, ID_EDIT_ICE_ROW), buffer, sizeof(buffer));
    iceSpawnRow = atoi(buffer);  // Convertir texto a entero
    
    // Validar que la fila esté dentro de los límites
    if (iceSpawnRow < 0) iceSpawnRow = 0;                           // Mínimo: 0
    if (iceSpawnRow >= MATRIX_HEIGHT) iceSpawnRow = MATRIX_HEIGHT - 1;  // Máximo: altura-1
    
    // Leer la columna desde el campo de texto
    GetWindowText(GetDlgItem(hwnd, ID_EDIT_ICE_COL), buffer, sizeof(buffer));
    iceSpawnCol = atoi(buffer);  // Convertir texto a entero
    
    // Validar que la columna esté dentro de los límites
    if (iceSpawnCol < 0) iceSpawnCol = 0;                          // Mínimo: 0
    if (iceSpawnCol >= MATRIX_WIDTH) iceSpawnCol = MATRIX_WIDTH - 1;   // Máximo: ancho-1
}