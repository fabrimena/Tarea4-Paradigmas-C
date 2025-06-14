// =======================================================================================
// CLASE BANANO - Representa una fruta tipo banano en el juego
// =======================================================================================
package iquick.client.factory.Frutas;

import iquick.client.factory.Fruit;
import iquick.client.factory.FruitType;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Clase Banano que extiende de Fruit
 * Representa un banano con características específicas como color amarillo y forma alargada
 */
public class Banano extends Fruit {
    
    /**
     * Constructor de la clase Banano
     * @param gridX Posición X en la grilla del juego
     * @param gridY Posición Y en la grilla del juego
     * Llama al constructor padre con el tipo BANANO
     */
    public Banano(int gridX, int gridY) {
        super(gridX, gridY, FruitType.BANANO);
    }
    
    /**
     * Define el puntaje que otorga el banano al ser recolectado
     * @return 200 puntos
     */
    @Override
    public int getScore() {
        return 200;
    }
    
    /**
     * Define el color característico del banano
     * @return Color amarillo
     */
    @Override
    public Color getColor() {
        return Color.YELLOW;
    }
    
    /**
     * Define el indicador de texto que representa al banano
     * @return "B" para identificar visualmente el banano
     */
    @Override
    public String getTypeIndicator() {
        return "B";
    }
    
    /**
     * Dibuja el cuerpo principal del banano con forma alargada
     * @param g Objeto Graphics2D para el renderizado
     */
    @Override
    protected void drawFruitBody(Graphics2D g) {
        // Establece el color amarillo del banano
        g.setColor(getColor());
        
        // Dibuja un rectángulo redondeado alargado para simular la forma del banano
        // Posición Y desplazada hacia abajo (size/4) para centrar mejor
        // Altura reducida (size/2) para dar apariencia alargada
        g.fillRoundRect((int)x, (int)y + size/4, size, size/2, size/3, size/3);
        
        // Agrega detalles visuales al banano con un color más oscuro
        g.setColor(new Color(200, 200, 0)); // Amarillo más oscuro
        // Dibuja una línea horizontal en el centro para simular la textura del banano
        g.drawLine((int)x + size/4, (int)y + size/2, (int)x + 3*size/4, (int)y + size/2);
    }
    
    /**
     * Dibuja el borde del banano
     * @param g Objeto Graphics2D para el renderizado
     */
    @Override
    protected void drawBorder(Graphics2D g) {
        // Establece color negro para el borde
        g.setColor(Color.BLACK);
        // Dibuja el contorno del rectángulo redondeado
        g.drawRoundRect((int)x, (int)y + size/4, size, size/2, size/3, size/3);
    }
}