// =======================================================================================
// CLASE BERENJENA - Representa una fruta tipo berenjena en el juego
// =======================================================================================
package iquick.client.factory.Frutas;

import iquick.client.factory.Fruit;
import iquick.client.factory.FruitType;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;

/**
 * Clase Berenjena que extiende de Fruit
 * Representa una berenjena con color púrpura y efectos visuales especiales
 */
public class Berenjena extends Fruit {
    
    /**
     * Constructor de la clase Berenjena
     * @param gridX Posición X en la grilla del juego
     * @param gridY Posición Y en la grilla del juego
     */
    public Berenjena(int gridX, int gridY) {
        super(gridX, gridY, FruitType.BERENJENA);
    }
    
    /**
     * Define el puntaje que otorga la berenjena al ser recolectada
     * @return 300 puntos (mayor que el banano)
     */
    @Override
    public int getScore() {
        return 300;
    }
    
    /**
     * Define el color característico de la berenjena
     * @return Color púrpura (RGB: 128, 0, 128)
     */
    @Override
    public Color getColor() {
        return new Color(128, 0, 128); // Púrpura
    }
    
    /**
     * Define el indicador de texto que representa a la berenjena
     * @return "E" para identificar visualmente la berenjena
     */
    @Override
    public String getTypeIndicator() {
        return "E";
    }
    
    /**
     * Dibuja un efecto de brillo alrededor de la berenjena
     * @param g Objeto Graphics2D para el renderizado
     */
    @Override
    protected void drawGlowEffect(Graphics2D g) {
        // Obtiene el color base de la berenjena
        Color fruitColor = getColor();
        
        // Crea un color semitransparente para el efecto brillo
        g.setColor(new Color(fruitColor.getRed(), fruitColor.getGreen(), fruitColor.getBlue(), 150));
        
        // Dibuja un óvalo más grande que la fruta para crear el efecto brillo
        g.fillOval((int)x - 3, (int)y - 3, size + 6, size + 6);
    }
    
    /**
     * Dibuja el cuerpo principal de la berenjena con efecto degradado
     * @param g Objeto Graphics2D para el renderizado
     */
    @Override
    protected void drawFruitBody(Graphics2D g) {
        // Crea un degradado desde púrpura claro hasta púrpura oscuro
        GradientPaint gradient = new GradientPaint(
            (int)x, (int)y, new Color(160, 32, 160),      // Color inicial (púrpura claro)
            (int)x + size, (int)y + size, new Color(96, 0, 96)  // Color final (púrpura oscuro)
        );
        
        // Aplica el degradado
        g.setPaint(gradient);
        
        // Dibuja la berenjena como un óvalo con el degradado aplicado
        g.fillOval((int)x, (int)y, size, size);
    }
}