package com.graphics.aion.gameplay;

import com.graphics.aion.world.MazeMap;
import org.joml.Vector3f;

/**
 * Gestiona las colisiones AABB entre la entidad y las celdas sólidas del mapa.
 */
public class CollisionSystem {

    private static final float PLAYER_RADIUS = 0.2f;

    /**
     * Intenta mover un objeto desde oldPos hacia newPos en el mapa.
     * Si choca con un muro en el eje X, el movimiento en X se anula pero en Z continúa,
     * permitiendo deslizarse por las paredes.
     */
    public static void moveWithCollision(Vector3f oldPos, Vector3f newPos, MazeMap map) {
        float dx = newPos.x - oldPos.x;
        float dz = newPos.z - oldPos.z;

        // Comprobar colisión en el eje X
        if (dx != 0) {
            float checkX = newPos.x + Math.signum(dx) * PLAYER_RADIUS;
            if (isBlocked(checkX, oldPos.z, map)) {
                newPos.x = oldPos.x; // Cancelar movimiento en X
            }
        }

        // Comprobar colisión en el eje Z
        if (dz != 0) {
            float checkZ = newPos.z + Math.signum(dz) * PLAYER_RADIUS;
            if (isBlocked(newPos.x, checkZ, map)) {
                newPos.z = oldPos.z; // Cancelar movimiento en Z
            }
        }
    }

    private static boolean isBlocked(float x, float z, MazeMap map) {
        int cellX = (int) Math.floor(x);
        int cellZ = (int) Math.floor(z);
        return map.isSolid(cellX, cellZ);
    }
}
