package com.graphics.aion.core;

/**
 * Representa los diferentes estados en los que puede encontrarse el juego.
 * Facilita la transición entre menús, exploración y pantallas de finalización.
 */
public enum GameState {
    INICIO,
    EXPLORANDO,
    NUCLEO_DESBLOQUEADO,
    VICTORIA_RESTAURACION,
    VICTORIA_DESTRUCCION,
    DERROTA
}
