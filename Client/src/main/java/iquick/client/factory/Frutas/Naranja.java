// =======================================================================================
// CLASE NARANJA - Representa una fruta tipo naranja en el juego
// =======================================================================================
package iquick.client.factory.Frutas;

import iquick.client.factory.Fruit;
import iquick.client.factory.FruitType;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;

/**
 * Clase Naranja que extiende de Fruit
 * Representa una naranja con color naranja y efecto degradado
 */
public class Naranja extends Fruit {
    
    /**
     * Constructor de la clase Naranja
     * @param gridX Posición X en la grilla del juego
     * @param gridY Posición Y en la grilla del juego
     */
    public Naranja(int gridX, int gridY) {
        super(gridX, gridY, FruitType.NARANJA);
    }
    
    /**
     * Define el puntaje que otorga la naranja al ser recolectada
     * @return 100 puntos (el menor puntaje de todas las frutas)
     */
    @Override
    public int getScore() {
        return 100;
    }
    
    /**
     * Define el color característico de la naranja
     * @return Color naranja (RGB: 255, 165, 0)
     */
    @Override
    public Color getColor() {
        return new Color(255, 165, 0); // Naranja
    }
    
    /**
     * Define el indicador de texto que representa a la naranja
     * @return "O" para identificar visualmente la naranja
     */
    @Override
    public String getTypeIndicator() {
        return "O";
    }
    
    /**
     * Dibuja el cuerpo principal de la naranja con efecto degradado
     * @param g Objeto Graphics2D para el renderizado
     */
    @Override
    protected void drawFruitBody(Graphics2D g) {
        // Crea un degradado desde naranja claro hasta naranja más oscuro
        GradientPaint gradient = new GradientPaint(
            (int)x, (int)y, new Color(255, 200, 0),           // Color inicial (naranja claro)
            (int)x + size, (int)y + size, new Color(255, 140, 0)    // Color final (naranja oscuro)
        );
        
        // Aplica el degradado
        g.setPaint(gradient);
        
        // Dibuja la naranja como un óvalo con el degradado aplicado
        g.fillOval((int)x, (int)y, size, size);
    }
}