// =============================================================================
// FÁBRICA CONCRETA DE ENTIDADES DEL JUEGO
// =============================================================================
package iquick.client.factory;

import iquick.client.factory.Frutas.Banano;
import iquick.client.factory.Frutas.Berenjena;
import iquick.client.factory.Enemigos.BirdEnemy;
import iquick.client.factory.Enemigos.FocaEnemy;
import iquick.client.factory.Frutas.Naranja;
import iquick.client.factory.Frutas.Lechuga;
import iquick.client.factory.Enemigos.IceEnemy;
import iquick.client.Client;

/**
 * Implementación concreta del patrón Abstract Factory para crear entidades del juego.
 * Esta clase se encarga de instanciar los diferentes tipos de enemigos y frutas
 * según el tipo especificado, manejando tanto coordenadas de pantalla como de grid.
 */
public class ConcreteGameEntityFactory extends GameEntityFactory {
    
    /**
     * Crea un enemigo basado en coordenadas de pantalla (píxeles).
     * Convierte las coordenadas de pantalla a coordenadas de grid y delega
     * la creación al método createEnemyFromGrid.
     * 
     * @param x Coordenada X en píxeles
     * @param y Coordenada Y en píxeles
     * @param type Tipo de enemigo a crear
     * @return Nueva instancia del enemigo especificado
     */
    @Override
    public Enemy createEnemy(double x, double y, EnemyType type) {
        // Convertir coordenadas de píxeles a coordenadas de grid
        int gridX = (int)(x / Client.getCellSize());
        int gridY = (int)(y / Client.getCellSize());
        return createEnemyFromGrid(gridX, gridY, type);
    }
    
    /**
     * Crea un enemigo basado en coordenadas de grid (matriz del juego).
     * Utiliza un switch para determinar qué tipo específico de enemigo crear.
     * 
     * @param gridX Coordenada X en el grid
     * @param gridY Coordenada Y en el grid
     * @param type Tipo de enemigo a crear
     * @return Nueva instancia del enemigo especificado
     */
    @Override
    public Enemy createEnemyFromGrid(int gridX, int gridY, EnemyType type) {
        Enemy enemy;
        
        // Patrón Strategy: crear diferentes tipos de enemigos según el tipo
        switch (type) {
            case FOCA:
                enemy = new FocaEnemy(gridX, gridY);
                break;
            case BIRD:
                enemy = new BirdEnemy(gridX, gridY);
                break;
            case ICE:
                enemy = new IceEnemy(gridX, gridY);
                break;
            case NONE:
            default:
                // Para el caso NONE, crear un placeholder inactivo
                // Esto evita problemas de null pointer y mantiene consistencia
                enemy = new FocaEnemy(gridX, gridY);
                enemy.setActive(false);
                break;
        }
        
        // Activar el enemigo solo si no es del tipo NONE
        if (type != EnemyType.NONE) {
            enemy.setActive(true);
        }
        
        return enemy;
    }
    
    /**
     * Crea una fruta basada en coordenadas de pantalla (píxeles).
     * Similar al método de enemigos, convierte coordenadas y delega la creación.
     * 
     * @param x Coordenada X en píxeles
     * @param y Coordenada Y en píxeles
     * @param type Tipo de fruta a crear
     * @return Nueva instancia de la fruta especificada
     */
    @Override
    public Fruit createFruit(double x, double y, FruitType type) {
        int gridX = (int)(x / Client.getCellSize());
        int gridY = (int)(y / Client.getCellSize());
        return createFruitFromGrid(gridX, gridY, type);
    }
    
    /**
     * Crea una fruta basada en coordenadas de grid.
     * Instancia el tipo específico de fruta según el parámetro type.
     * 
     * @param gridX Coordenada X en el grid
     * @param gridY Coordenada Y en el grid
     * @param type Tipo de fruta a crear
     * @return Nueva instancia de la fruta especificada
     */
    @Override
    public Fruit createFruitFromGrid(int gridX, int gridY, FruitType type) {
        Fruit fruit;
        
        // Crear la fruta específica según el tipo
        switch (type) {
            case NARANJA:
                fruit = new Naranja(gridX, gridY);
                break;
            case BANANO:
                fruit = new Banano(gridX, gridY);
                break;
            case BERENJENA:
                fruit = new Berenjena(gridX, gridY);
                break;
            case LECHUGA:
                fruit = new Lechuga(gridX, gridY);
                break;
            default:
                // Naranja como tipo por defecto si no se reconoce el tipo
                fruit = new Naranja(gridX, gridY);
                break;
        }
        
        // Todas las frutas se crean activas por defecto
        fruit.setActive(true);
        return fruit;
    }
}