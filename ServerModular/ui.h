#ifndef UI_H
#define UI_H

// Incluye las librerías necesarias para la interfaz de Windows
#include <windows.h>
#include "game_logic.h"

// Variables globales exportadas desde ui.c
extern HWND hwnd;           // Handle principal de la ventana del servidor
extern int iceSpawnRow;     // Fila donde se generará el enemigo de hielo
extern int iceSpawnCol;     // Columna donde se generará el enemigo de hielo

/**
 * Inicializa la interfaz de usuario del servidor
 * @param hInstance - Instancia de la aplicación
 * @param nCmdShow - Modo de visualización de la ventana
 * @return 1 si la inicialización fue exitosa, 0 en caso de error
 */
int InitializeUI(HINSTANCE hInstance, int nCmdShow);

/**
 * Función de callback para manejar los mensajes de la ventana principal
 * @param hwnd - Handle de la ventana que recibe el mensaje
 * @param uMsg - Tipo de mensaje recibido
 * @param wParam - Parámetro adicional del mensaje
 * @param lParam - Parámetro adicional del mensaje
 * @return Resultado del procesamiento del mensaje
 */
LRESULT CALLBACK WindowProc(HWND hwnd, UINT uMsg, WPARAM wParam, LPARAM lParam);

/**
 * Añade un mensaje al log de la interfaz (ListBox)
 * @param message - Mensaje de texto a mostrar en el log
 */
void LogMessage(const char* message);

/**
 * Lee las coordenadas de spawn del hielo desde los campos de texto
 * y actualiza las variables globales iceSpawnRow e iceSpawnCol
 * Valida que las coordenadas estén dentro de los límites de la matriz
 */
void ReadIceSpawnCoordinates();

#endif