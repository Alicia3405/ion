package com.graphics.aion.core;

import com.graphics.aion.gameplay.Player;
import com.graphics.aion.gameplay.SoundManager;
import com.graphics.aion.input.InputManager;
import com.graphics.aion.rendering.Renderer;
import com.graphics.aion.window.Window;
import com.graphics.aion.world.MazeMap;
import com.graphics.aion.world.TileType;
import org.lwjgl.glfw.GLFW;
import javax.swing.JOptionPane;

import static org.lwjgl.opengl.GL11.*;

public class Game {
    private GameState state;
    private InputManager inputManager;
    private Renderer renderer;
    
    private MazeMap currentMap;
    private Player player;
    private int currentLevel = 0; // Iniciar en el tutorial
    private int selectedDifficulty = 1; // 1: Normal, 2: Dificil
    private Window windowRef;

    public void init(Window window) {
        this.windowRef = window;
        state = GameState.INICIO; // Empezar en LOBBY
        inputManager = new InputManager();
        inputManager.init(window);
        
        try {
            renderer = new Renderer();
            renderer.init(window);
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(-1);
        }

        loadLevel(currentLevel);
        glClearColor(0.02f, 0.02f, 0.05f, 1.0f); 
    }

    private void loadLevel(int level) {
        currentMap = new MazeMap();
        if (level == 0) {
            currentMap.loadFromFile("/maps/level0.txt");
        } else {
            if (selectedDifficulty == 1) {
                currentMap.loadFromFile("/maps/level" + level + ".txt");
            } else {
                currentMap.loadFromFile("/maps/hard_level" + level + ".txt");
            }
        }
        player = new Player(currentMap.getStartX(), currentMap.getStartZ());
    }

    public void input(Window window) {
        inputManager.update();
        
        if (inputManager.isKeyPressed(GLFW.GLFW_KEY_ESCAPE)) {
            GLFW.glfwSetWindowShouldClose(window.getHandle(), true);
        }

        if (inputManager.isKeyPressed(GLFW.GLFW_KEY_R)) {
            loadLevel(currentLevel);
        }
        
        if (state == GameState.INICIO) {
            if (inputManager.isKeyPressed(GLFW.GLFW_KEY_SPACE)) {
                SoundManager.playLevelUpSound();
                
                String[] options = {"Nivel 1 (Normal)", "Nivel 2 (Difícil)"};
                int selection = JOptionPane.showOptionDialog(null, 
                    "Selecciona el nivel/dificultad para comenzar:", 
                    "Selección de Nivel", 
                    JOptionPane.DEFAULT_OPTION, 
                    JOptionPane.QUESTION_MESSAGE, 
                    null, options, options[0]);
                
                if (selection == 1) {
                    selectedDifficulty = 2;
                } else {
                    selectedDifficulty = 1;
                }
                
                state = GameState.EXPLORANDO; // Inicia el juego
            }
        } else if (state == GameState.EXPLORANDO) {
            if (inputManager.isKeyPressed(GLFW.GLFW_KEY_E)) {
                checkTerminalInteraction();
            }
        }
    }

    public void update(float deltaTime) {
        if (state == GameState.INICIO) {
            // Rotar cámara de forma cinemática en el Lobby
            player.setYaw(player.getYaw() + deltaTime * 15.0f);
            windowRef.setTitle("NÚCLEO 404: LOBBY - Presiona [ESPACIO] para Comenzar");
        } else if (state == GameState.EXPLORANDO) {
            player.update(deltaTime, inputManager, currentMap);
            checkFragmentPickup();
            checkCoreReach();

            if (player.getCorruption() >= 1.0f) {
                state = GameState.DERROTA;
                JOptionPane.showMessageDialog(null, "¡Tu sistema se ha corrompido al 100%!\nFin de la línea.", "DERROTA", JOptionPane.ERROR_MESSAGE);
                System.out.println("Derrota: Corrupción al 100%");
            }
            
            updateTutorialMessages();
        }
    }

    private void updateTutorialMessages() {
        if (currentLevel == 0) {
            float px = player.getPosition().x;
            if (px < 3) {
                windowRef.setTitle("TUTORIAL: Usa W A S D para moverte y el raton para mirar.");
            } else if (px < 7) {
                windowRef.setTitle("TUTORIAL: Acercate al cubo azul (Fragmento) para recogerlo.");
            } else if (px < 11) {
                windowRef.setTitle("TUTORIAL: Presiona 'E' MUY CERCA de la terminal verde para abrir puertas.");
            } else if (px < 16) {
                windowRef.setTitle("TUTORIAL: La zona roja te corrompe. ¡Pasala rapido con SHIFT!");
            } else {
                windowRef.setTitle("TUTORIAL: Entra al nucleo dorado para pasar al Nivel 1.");
            }
        } else {
            windowRef.setTitle("NUCLEO 404 - Nivel " + currentLevel + " | Fragmentos: " + player.getCollectedFragments() + " | Corrupcion: " + (int)(player.getCorruption()*100) + "%");
        }
    }

    private void checkTerminalInteraction() {
        int px = (int) Math.floor(player.getPosition().x);
        int pz = (int) Math.floor(player.getPosition().z);
        
        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (currentMap.getTile(px + dx, pz + dz) == TileType.TERMINAL) {
                    System.out.println("Terminal Activada!");
                    currentMap.setTile(px + dx, pz + dz, TileType.CAMINO);
                    openNearestDoor(px + dx, pz + dz);
                }
            }
        }
    }

    private void openNearestDoor(int tx, int tz) {
        for (int dz = -10; dz <= 10; dz++) {
            for (int dx = -10; dx <= 10; dx++) {
                if (currentMap.getTile(tx + dx, tz + dz) == TileType.PUERTA) {
                    currentMap.setTile(tx + dx, tz + dz, TileType.CAMINO); 
                    return; 
                }
            }
        }
    }

    private void checkFragmentPickup() {
        int px = (int) Math.floor(player.getPosition().x);
        int pz = (int) Math.floor(player.getPosition().z);
        int tile = currentMap.getTile(px, pz);
        
        if (tile == TileType.FRAGMENTO_MEMORIA || tile == TileType.FRAGMENTO_LOGICA || tile == TileType.FRAGMENTO_IDENTIDAD) {
            SoundManager.playFragmentSound();
            player.addFragment();
            currentMap.setTile(px, pz, TileType.CAMINO);
            System.out.println("Fragmento recogido! Total: " + player.getCollectedFragments());
        }
    }

    private void checkCoreReach() {
        int px = (int) Math.floor(player.getPosition().x);
        int pz = (int) Math.floor(player.getPosition().z);
        int tile = currentMap.getTile(px, pz);
        
        if (tile == TileType.NUCLEO) {
            System.out.println("Nivel " + currentLevel + " completado!");
            if (currentLevel < 3) {
                SoundManager.playLevelUpSound();
                JOptionPane.showMessageDialog(null, "¡Nivel " + currentLevel + " Superado con éxito!\n\nPresiona OK para ir al Nivel " + (currentLevel + 1), "NÚCLEO 404", JOptionPane.INFORMATION_MESSAGE);
                currentLevel++;
                loadLevel(currentLevel);
            } else {
                SoundManager.playWinSound();
                state = GameState.VICTORIA_RESTAURACION;
                JOptionPane.showMessageDialog(null, "¡WINNER!\n\nHas logrado restaurar completamente a AION.\nGracias por jugar.", "¡VICTORIA!", JOptionPane.INFORMATION_MESSAGE);
                System.out.println("¡Juego Completado! AION Restaurada.");
            }
        } else if (tile == TileType.RESTAURAR) {
            SoundManager.playWinSound();
            state = GameState.VICTORIA_RESTAURACION;
            JOptionPane.showMessageDialog(null, "¡WINNER!\n\nHas logrado restaurar completamente a AION.\nGracias por jugar.", "¡VICTORIA!", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("¡Juego Completado! AION Restaurada.");
        } else if (tile == TileType.DESTRUIR) {
            SoundManager.playWinSound();
            state = GameState.VICTORIA_DESTRUCCION;
            JOptionPane.showMessageDialog(null, "¡SISTEMA PURGADO!\n\nHas elegido destruir la inteligencia artificial.", "FIN DE LA TRANSMISIÓN", JOptionPane.WARNING_MESSAGE);
            System.out.println("¡Juego Completado! Sistema Eliminado.");
        }
    }

    public void render() {
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        
        if (state == GameState.VICTORIA_RESTAURACION) {
            glClearColor(0.0f, 0.2f, 0.5f, 1.0f); // Azul
        } else if (state == GameState.VICTORIA_DESTRUCCION) {
            glClearColor(0.5f, 0.0f, 0.0f, 1.0f); // Rojo
        } else if (state == GameState.DERROTA) {
            glClearColor(0.1f, 0.0f, 0.0f, 1.0f); // Rojo oscuro
        } else {
            if (player.isSpectralModeActive()) {
                glClearColor(0.0f, 0.05f, 0.1f, 1.0f); // Modo espectral
            } else {
                glClearColor(0.02f, 0.02f, 0.05f, 1.0f); // Normal
            }
            
            renderer.render(currentMap, player, 0.016f); 
        }
    }

    public void cleanup() {
        if (renderer != null) renderer.cleanup();
    }
}
