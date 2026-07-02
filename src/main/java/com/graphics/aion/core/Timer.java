package com.graphics.aion.core;

/**
 * Clase encargada de calcular el tiempo delta entre cada fotograma (frame).
 * El deltaTime es crucial para que las animaciones y el movimiento sean independientes
 * de la tasa de fotogramas por segundo (FPS).
 */
public class Timer {
    private double lastLoopTime;

    /**
     * Inicializa el temporizador.
     */
    public void init() {
        lastLoopTime = getTime();
    }

    /**
     * Devuelve el tiempo actual en segundos usando System.nanoTime().
     */
    public double getTime() {
        return System.nanoTime() / 1_000_000_000.0;
    }

    /**
     * Calcula el deltaTime y actualiza el lastLoopTime para el siguiente ciclo.
     * @return tiempo en segundos desde el último fotograma.
     */
    public float getDeltaTime() {
        double time = getTime();
        float deltaTime = (float) (time - lastLoopTime);
        lastLoopTime = time;
        return deltaTime;
    }
}
