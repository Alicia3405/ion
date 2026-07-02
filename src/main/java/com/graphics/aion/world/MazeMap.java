package com.graphics.aion.world;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class MazeMap {
    private int width;
    private int depth;
    private int[][] originalMap;
    private int[][] currentMap;

    private float startX = 0, startZ = 0;

    public void loadFromFile(String filePath) {
        InputStream is = getClass().getResourceAsStream(filePath);
        if (is == null) {
            is = getClass().getClassLoader().getResourceAsStream(filePath.substring(1));
        }
        if (is == null) {
            is = Thread.currentThread().getContextClassLoader().getResourceAsStream(filePath.substring(1));
        }
        
        if (is == null) {
            System.err.println("CRITICAL ERROR: No se pudo encontrar el mapa: " + filePath);
            fallbackMap();
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    lines.add(line);
                }
            }

            depth = lines.size();
            width = lines.get(0).split("\\s+").length;
            
            originalMap = new int[depth][width];
            currentMap = new int[depth][width];

            for (int z = 0; z < depth; z++) {
                String[] tokens = lines.get(z).split("\\s+");
                for (int x = 0; x < width; x++) {
                    int val = Integer.parseInt(tokens[x]);
                    originalMap[z][x] = val;
                    currentMap[z][x] = val;

                    if (val == TileType.INICIO) {
                        startX = x;
                        startZ = z;
                        currentMap[z][x] = TileType.CAMINO; 
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar mapa: " + filePath);
            e.printStackTrace();
            fallbackMap();
        }
    }
    
    private void fallbackMap() {
        width = 5; depth = 5;
        currentMap = new int[][]{
            {1,1,1,1,1},
            {1,0,0,2,1},
            {1,0,1,1,1},
            {1,3,0,0,1},
            {1,1,1,1,1}
        };
        startX = 1; startZ = 3;
    }

    public void setTile(int x, int z, int type) {
        if (x >= 0 && x < width && z >= 0 && z < depth) {
            currentMap[z][x] = type;
        }
    }

    public int getTile(int x, int z) {
        if (x < 0 || x >= width || z < 0 || z >= depth) {
            return TileType.MURO; 
        }
        return currentMap[z][x];
    }

    public boolean isSolid(int x, int z) {
        int tile = getTile(x, z);
        return tile == TileType.MURO || tile == TileType.PUERTA;
    }

    public int getWidth() { return width; }
    public int getDepth() { return depth; }
    public float getStartX() { return startX; }
    public float getStartZ() { return startZ; }
}
