package com.graphics.aion.gameplay;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Gestor de sonidos generados proceduralmente (sin archivos externos).
 */
public class SoundManager {
    
    public static void playFragmentSound() {
        new Thread(() -> {
            generateBeep(800, 100);
            generateBeep(1200, 150);
        }).start();
    }
    
    public static void playLevelUpSound() {
        new Thread(() -> {
            generateBeep(400, 100);
            generateBeep(600, 100);
            generateBeep(800, 100);
            generateBeep(1000, 300);
        }).start();
    }
    
    public static void playWinSound() {
        new Thread(() -> {
            generateBeep(500, 150);
            generateBeep(700, 150);
            generateBeep(900, 150);
            generateBeep(1100, 500);
        }).start();
    }
    
    private static void generateBeep(int hz, int msecs) {
        try {
            float sampleRate = 8000f;
            byte[] buf = new byte[1];
            AudioFormat af = new AudioFormat(sampleRate, 8, 1, true, false);
            SourceDataLine sdl = AudioSystem.getSourceDataLine(af);
            sdl.open(af);
            sdl.start();
            for(int i = 0; i < msecs * 8; i++){
                double angle = i / (sampleRate / hz) * 2.0 * Math.PI;
                buf[0] = (byte)(Math.sin(angle) * 127.0);
                sdl.write(buf, 0, 1);
            }
            sdl.drain();
            sdl.stop();
            sdl.close();
        } catch (Exception e) {
            System.err.println("Error reproduciendo sonido: " + e.getMessage());
        }
    }
}
