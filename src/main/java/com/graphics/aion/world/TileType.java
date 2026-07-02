package com.graphics.aion.world;

/**
 * Define los tipos de celdas que pueden existir en el laberinto de NÚCLEO 404.
 */
public class TileType {
    public static final int CAMINO = 0;
    public static final int MURO = 1;
    public static final int NUCLEO = 2; // Meta final
    public static final int INICIO = 3;
    public static final int FRAGMENTO_MEMORIA = 4; // Cyan
    public static final int FRAGMENTO_LOGICA = 5;  // Violeta
    public static final int FRAGMENTO_IDENTIDAD = 6; // Blanco
    public static final int CORRUPCION = 7; // Zona de daño
    public static final int TERMINAL = 8;
    public static final int PUERTA = 9; // Bloqueada inicialmente
    public static final int CAMINO_ESPECTRAL = 10; // Solo visible en modo espectral
    public static final int RESTAURAR = 11; // Final 1
    public static final int DESTRUIR = 12; // Final 2

    // Tipos de objetos para enviar al Shader (uObjectType)
    public static final int SHADER_OBJ_PISO = 0;
    public static final int SHADER_OBJ_MURO = 1;
    public static final int SHADER_OBJ_CORRUPTO = 2;
    public static final int SHADER_OBJ_FRAGMENTO = 3;
    public static final int SHADER_OBJ_NUCLEO = 4;
    public static final int SHADER_OBJ_PUERTA = 5;
    
    /**
     * Mapea un tipo de celda a su representación para el shader.
     */
    public static int getShaderObjectType(int tileType) {
        switch (tileType) {
            case MURO: return SHADER_OBJ_MURO;
            case CORRUPCION: return SHADER_OBJ_CORRUPTO;
            case FRAGMENTO_MEMORIA:
            case FRAGMENTO_LOGICA:
            case FRAGMENTO_IDENTIDAD: return SHADER_OBJ_FRAGMENTO;
            case NUCLEO:
            case RESTAURAR:
            case DESTRUIR: return SHADER_OBJ_NUCLEO;
            case PUERTA: return SHADER_OBJ_PUERTA;
            default: return SHADER_OBJ_PISO;
        }
    }
}
