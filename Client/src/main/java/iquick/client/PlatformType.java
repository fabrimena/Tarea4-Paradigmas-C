package iquick.client;

/**
 * Enumeración que define los diferentes tipos de plataformas disponibles en el juego.
 * Cada tipo tiene un valor numérico único que puede ser usado para serialización
 * o comunicación con el servidor.
 */
public enum PlatformType {
    // Plataforma normal estándar - valor 1
    NORMAL(1),
    
    // Plataforma especial con características únicas - valor 22
    SPECIAL(22);
    
    // Valor numérico único asociado a cada tipo de plataforma
    private final int value;
    
    /**
     * Constructor privado del enum.
     * @param value Valor numérico único que identifica el tipo de plataforma
     */
    PlatformType(int value) {
        this.value = value;
    }
    
    /**
     * Obtiene el valor numérico asociado al tipo de plataforma.
     * @return Valor entero que representa el tipo
     */
    public int getValue() {
        return value;
    }
    
    /**
     * Convierte un valor numérico en el tipo de plataforma correspondiente.
     * Útil para deserializar datos del servidor o archivos de configuración.
     * @param value Valor numérico a convertir
     * @return El tipo de plataforma correspondiente, o NORMAL si no se encuentra
     */
    public static PlatformType fromValue(int value) {
        // Itera sobre todos los valores del enum
        for (PlatformType type : values()) {
            if (type.value == value) {
                return type;
            }
        }
        // Retorna NORMAL como valor por defecto si no encuentra coincidencia
        return NORMAL;
    }
}