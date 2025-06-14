// =======================================================================================
// CLASE LECHUGA - Representa una fruta tipo lechuga en el juego
// =======================================================================================
package iquick.client.factory.Frutas;

import iquick.client.factory.Fruit;
import iquick.client.factory.FruitType;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

/**
 * Clase Lechuga que extiende de Fruit
 * Representa una lechuga con textura de hojas y color verde
 */
public class Lechuga extends Fruit {
    
    /**
     * Constructor de la clase Lechuga
     * @param gridX Posición X en la grilla del juego
     * @param gridY Posición Y en la grilla del juego
     */
    public Lechuga(int gridX, int gridY) {
        super(gridX, gridY, FruitType.LECHUGA);
    }
    
    /**
     * Define el puntaje que otorga la lechuga al ser recolectada
     * @return 400 puntos (el más alto de todas las frutas mostradas)
     */
    @Override
    public int getScore() {
        return 400;
    }
    
    /**
     * Define el color característico de la lechuga
     * @return Color verde estándar
     */
    @Override
    public Color getColor() {
        return Color.GREEN;
    }
    
    /**
     * Define el indicador de texto que representa a la lechuga
     * @return "L" para identificar visualmente la lechuga
     */
    @Override
    public String getTypeIndicator() {
        return "L";
    }
    
    /**
     * Dibuja el cuerpo principal de la lechuga con textura de hojas
     * @param g Objeto Graphics2D para el renderizado
     */
    @Override
    protected void drawFruitBody(Graphics2D g) {
        // Dibuja el cuerpo base de la lechuga en verde bosque
        g.setColor(new Color(34, 139, 34)); // Verde bosque
        g.fillOval((int)x, (int)y, size, size);
        
        // Agrega detalles de hojas con un verde más claro
        g.setColor(new Color(50, 200, 50)); // Verde claro
        
        // Dibuja 3 hojas pequeñas para simular la textura de la lechuga
        for (int i = 0; i < 3; i++) {
            int leafX = (int)x + i * size/3;    // Posición X de cada hoja
            int leafY = (int)y + size/4;        // Posición Y centrada
            // Dibuja cada hoja como un pequeño óvalo
            g.fillOval(leafX, leafY, size/4, size/2);
        }
    }
    
    /**
     * Dibuja el indicador de tipo con formato especial para mejor visibilidad
     * @param g Objeto Graphics2D para el renderizado
     */
    @Override
    protected void drawTypeIndicator(Graphics2D g) {
        // Usa color amarillo para contrastar con el verde de la lechuga
        g.setColor(Color.YELLOW);
        
        // Establece una fuente en negrita para mejor legibilidad
        Font boldFont = new Font("Arial", Font.BOLD, 12);
        g.setFont(boldFont);
        
        // Dibuja el indicador "L" en una posición centrada
        g.drawString(getTypeIndicator(), (int)x + size/4, (int)y + size/2);
    }
}