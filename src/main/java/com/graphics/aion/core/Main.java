package com.graphics.aion.core;

import com.graphics.aion.window.Window;

public class Main {
    public static void main(String[] args) {
        Window window = new Window("NÚCLEO 404: La Arquitectura Fracturada", 1280, 720);
        Game game = new Game();

        try {
            window.init();
            game.init(window);
            
            Timer timer = new Timer();
            timer.init();
            
            while (!window.shouldClose()) {
                float deltaTime = timer.getDeltaTime();
                
                game.input(window);
                game.update(deltaTime);
                game.render();
                
                window.update();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            game.cleanup();
            window.cleanup();
        }
    }
}
