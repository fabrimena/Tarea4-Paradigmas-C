// =============================================================================
// FÁBRICA ABSTRACTA BASE
// =============================================================================
package iquick.client.factory;

/**
 * Patrón Abstract Factory: Define la interface para crear familias de objetos relacionados
 * (enemigos y frutas) sin especificar sus clases concretas.
 * 
 * Esta clase abstracta establece el contrato que deben cumplir todas las fábricas
 * concretas del juego, permitiendo flexibilidad en la creación de diferentes
 * tipos de entidades.
 */
public abstract class GameEntityFactory {
    
    /**
     * Método abstracto para crear enemigos desde coordenadas de pantalla.
     * Las implementaciones concretas definirán cómo crear cada tipo específico.
     * @param x
     * @param y
     * @param type
     * @return 
     */
    public abstract Enemy createEnemy(double x, double y, EnemyType type);
    
    /**
     * Método abstracto para crear frutas desde coordenadas de pantalla.
     * @param x
     * @param y
     * @param type
     * @return 
     */
    public abstract Fruit createFruit(double x, double y, FruitType type);
    
    /**
     * Método sobrecargado para crear enemigos desde coordenadas de grid.
     * Útil cuando se trabaja directamente con la matriz del juego.
     * @param gridX
     * @param gridY
     * @param type
     * @return 
     */
    public abstract Enemy createEnemyFromGrid(int gridX, int gridY, EnemyType type);
    
    /**
     * Método sobrecargado para crear frutas desde coordenadas de grid.
     * @param gridX
     * @param gridY
     * @param type
     * @return 
     */
    public abstract Fruit createFruitFromGrid(int gridX, int gridY, FruitType type);
}