package com.graphics.aion.gameplay;

import com.graphics.aion.input.InputManager;
import com.graphics.aion.world.MazeMap;
import com.graphics.aion.world.TileType;
import org.joml.Vector2f;
import org.joml.Vector3f;

import static org.lwjgl.glfw.GLFW.*;

/**
 * Representa al jugador (AION recovery program).
 * Controla posición, cámara, energía espectral y nivel de corrupción.
 */
public class Player {
    private final Vector3f position;
    private float yaw;   // Rotación Izquierda/Derecha
    private float pitch; // Rotación Arriba/Abajo

    private static final float SPEED = 3.0f;
    private static final float SPRINT_SPEED = 5.0f;
    private static final float MOUSE_SENSITIVITY = 0.15f;

    // Mecánicas principales
    private int collectedFragments = 0;
    private float spectralEnergy = 100.0f;
    private float corruption = 0.0f;
    private boolean spectralModeActive = false;

    public Player(float startX, float startZ) {
        position = new Vector3f(startX + 0.5f, 0.5f, startZ + 0.5f); // Centro de la celda
        yaw = 0.0f;
        pitch = 0.0f;
    }

    public void update(float deltaTime, InputManager input, MazeMap map) {
        // --- 1. Movimiento de la Cámara (Ratón) ---
        Vector2f mouseDelta = input.getMouseDelta();
        yaw += mouseDelta.x * MOUSE_SENSITIVITY;
        pitch -= mouseDelta.y * MOUSE_SENSITIVITY;

        // Limitar pitch para no dar la vuelta (Mirar recto arriba/abajo)
        if (pitch > 89.0f) pitch = 89.0f;
        if (pitch < -89.0f) pitch = -89.0f;

        // --- 2. Movimiento (Teclado) ---
        float currentSpeed = input.isKeyDown(GLFW_KEY_LEFT_SHIFT) ? SPRINT_SPEED : SPEED;
        float moveDistance = currentSpeed * deltaTime;

        Vector3f forward = new Vector3f(
                (float) Math.sin(Math.toRadians(yaw)),
                0,
                -(float) Math.cos(Math.toRadians(yaw))
        ).normalize();

        Vector3f right = new Vector3f(
                (float) Math.sin(Math.toRadians(yaw - 90)),
                0,
                -(float) Math.cos(Math.toRadians(yaw - 90))
        ).normalize();

        Vector3f newPosition = new Vector3f(position);

        if (input.isKeyDown(GLFW_KEY_W)) newPosition.add(forward.mul(moveDistance));
        if (input.isKeyDown(GLFW_KEY_S)) newPosition.sub(forward.mul(moveDistance));
        if (input.isKeyDown(GLFW_KEY_A)) newPosition.add(right.mul(moveDistance));
        if (input.isKeyDown(GLFW_KEY_D)) newPosition.sub(right.mul(moveDistance));

        // Aplicar colisiones y mover
        CollisionSystem.moveWithCollision(position, newPosition, map);
        position.set(newPosition);

        // --- 3. Mecánica Espectral ---
        if (input.isKeyPressed(GLFW_KEY_Q)) {
            if (!spectralModeActive && spectralEnergy > 10.0f) {
                spectralModeActive = true;
            } else {
                spectralModeActive = false;
            }
        }

        if (spectralModeActive) {
            spectralEnergy -= deltaTime * 15.0f;
            if (spectralEnergy <= 0.0f) {
                spectralEnergy = 0.0f;
                spectralModeActive = false;
            }
        } else {
            spectralEnergy += deltaTime * 8.0f;
            if (spectralEnergy > 100.0f) spectralEnergy = 100.0f;
        }

        // --- 4. Corrupción y Suelo ---
        int cellX = (int) Math.floor(position.x);
        int cellZ = (int) Math.floor(position.z);
        if (map.getTile(cellX, cellZ) == TileType.CORRUPCION) {
            corruption += deltaTime * 0.15f; // Aumenta rápido en zonas corruptas
        } else {
            corruption += deltaTime * 0.01f; // Aumenta lento con el tiempo
        }
        
        if (corruption > 1.0f) corruption = 1.0f;
    }

    public Vector3f getPosition() { return position; }
    public float getYaw() { return yaw; }
    public void setYaw(float yaw) { this.yaw = yaw; }
    public float getPitch() { return pitch; }
    public boolean isSpectralModeActive() { return spectralModeActive; }
    public float getSpectralEnergy() { return spectralEnergy; }
    public float getCorruption() { return corruption; }
    public int getCollectedFragments() { return collectedFragments; }
    
    public void addFragment() {
        collectedFragments++;
        corruption = Math.max(0, corruption - 0.2f); // Bajar corrupción al recoger un fragmento
    }
}
