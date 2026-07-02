package com.graphics.aion.input;

import com.graphics.aion.window.Window;
import org.joml.Vector2f;
import static org.lwjgl.glfw.GLFW.*;

/**
 * Gestiona las entradas de teclado y ratón.
 * Registra callbacks de GLFW y permite consultar el estado en cualquier momento.
 */
public class InputManager {
    private final boolean[] keys;
    private final boolean[] previousKeys;
    private final boolean[] activeKeys;
    
    private final Vector2f currentMousePos;
    private final Vector2f previousMousePos;
    private final Vector2f mouseDelta;

    private boolean mouseLocked;

    public InputManager() {
        keys = new boolean[GLFW_KEY_LAST];
        previousKeys = new boolean[GLFW_KEY_LAST];
        activeKeys = new boolean[GLFW_KEY_LAST];
        currentMousePos = new Vector2f();
        previousMousePos = new Vector2f();
        mouseDelta = new Vector2f();
        mouseLocked = false;
    }

    public void init(Window window) {
        // Callback para teclas
        glfwSetKeyCallback(window.getHandle(), (handle, key, scancode, action, mods) -> {
            if (key >= 0 && key < GLFW_KEY_LAST) {
                if (action == GLFW_PRESS) {
                    activeKeys[key] = true;
                } else if (action == GLFW_RELEASE) {
                    activeKeys[key] = false;
                }
            }
        });

        // Callback para el movimiento del ratón
        glfwSetCursorPosCallback(window.getHandle(), (handle, xpos, ypos) -> {
            currentMousePos.x = (float) xpos;
            currentMousePos.y = (float) ypos;
        });
        
        lockMouse(window, true);
    }

    /**
     * Oculta el cursor y lo atrapa dentro de la ventana para una experiencia en primera persona.
     */
    public void lockMouse(Window window, boolean lock) {
        this.mouseLocked = lock;
        if (lock) {
            glfwSetInputMode(window.getHandle(), GLFW_CURSOR, GLFW_CURSOR_DISABLED);
        } else {
            glfwSetInputMode(window.getHandle(), GLFW_CURSOR, GLFW_CURSOR_NORMAL);
        }
    }

    /**
     * Actualiza el estado de las teclas y el ratón.
     * Debe llamarse al inicio de cada frame (después de glfwPollEvents).
     */
    public void update() {
        // Calcular delta del ratón
        mouseDelta.x = currentMousePos.x - previousMousePos.x;
        mouseDelta.y = currentMousePos.y - previousMousePos.y;
        
        previousMousePos.x = currentMousePos.x;
        previousMousePos.y = currentMousePos.y;

        // Sincronizar el estado de teclas para detectar pulsaciones únicas en este frame
        System.arraycopy(keys, 0, previousKeys, 0, keys.length);
        System.arraycopy(activeKeys, 0, keys, 0, activeKeys.length);
    }

    /**
     * Retorna si la tecla está actualmente presionada.
     */
    public boolean isKeyDown(int keycode) {
        if (keycode < 0 || keycode >= GLFW_KEY_LAST) return false;
        return keys[keycode];
    }

    /**
     * Retorna si la tecla fue presionada en este frame específico.
     * Útil para interacciones únicas como abrir puertas (tecla E).
     */
    public boolean isKeyPressed(int keycode) {
        if (keycode < 0 || keycode >= GLFW_KEY_LAST) return false;
        return keys[keycode] && !previousKeys[keycode];
    }

    public Vector2f getMouseDelta() {
        return mouseDelta;
    }
}
