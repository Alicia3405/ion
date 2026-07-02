package com.graphics.aion.rendering;

import com.graphics.aion.gameplay.Player;
import com.graphics.aion.world.MazeMap;
import com.graphics.aion.world.TileType;
import org.joml.Matrix4f;
import static org.lwjgl.opengl.GL11.*;

public class MinimapRenderer {
    private ShaderProgram minimapShader;
    private CubeMesh quadMesh; // Reutilizamos un cubo como quad ajustando escala Z a 0 o simplemente dibujamos la cara
    private Matrix4f orthoProj;
    private Matrix4f modelMatrix;

    public void init() throws Exception {
        minimapShader = new ShaderProgram();
        // Un shader muy simple para 2D
        String vShader = "#version 330 core\n" +
                "layout (location=0) in vec3 aPos;\n" +
                "uniform mat4 uProjection;\n" +
                "uniform mat4 uModel;\n" +
                "void main() { gl_Position = uProjection * uModel * vec4(aPos.x, aPos.y, 0.0, 1.0); }";
                
        String fShader = "#version 330 core\n" +
                "out vec4 FragColor;\n" +
                "uniform vec3 uColor;\n" +
                "void main() { FragColor = vec4(uColor, 0.8); }"; // 0.8 alpha

        minimapShader.createVertexShader(vShader);
        minimapShader.createFragmentShader(fShader);
        minimapShader.link();
        minimapShader.createUniform("uProjection");
        minimapShader.createUniform("uModel");
        minimapShader.createUniform("uColor");

        quadMesh = new CubeMesh(); // Lo usaremos como quad (aplastado en Z por la proyeccion ortografica)
        orthoProj = new Matrix4f();
        modelMatrix = new Matrix4f();
    }

    public void render(MazeMap map, Player player, int screenWidth, int screenHeight) {
        glDisable(GL_DEPTH_TEST);
        
        minimapShader.bind();
        
        orthoProj.identity().ortho(0, screenWidth, screenHeight, 0, -1, 1);
        minimapShader.setUniform("uProjection", orthoProj);

        float mapSize = 150.0f; // Tamaño del minimapa en pantalla
        float padding = 20.0f;
        float startX = screenWidth - mapSize - padding;
        float startY = padding;
        float tileSize = mapSize / Math.max(map.getWidth(), map.getDepth());

        // Fondo del minimapa (Gris oscuro semitransparente)
        renderQuad(startX, startY, mapSize, mapSize, 0.1f, 0.1f, 0.1f);

        // Renderizar celdas
        for (int z = 0; z < map.getDepth(); z++) {
            for (int x = 0; x < map.getWidth(); x++) {
                int tile = map.getTile(x, z);
                if (tile == TileType.MURO) {
                    renderQuad(startX + x * tileSize, startY + z * tileSize, tileSize, tileSize, 0.3f, 0.17f, 0.42f);
                } else if (tile == TileType.NUCLEO) {
                    renderQuad(startX + x * tileSize, startY + z * tileSize, tileSize, tileSize, 1.0f, 0.84f, 0.0f);
                } else if (tile == TileType.CORRUPCION) {
                    renderQuad(startX + x * tileSize, startY + z * tileSize, tileSize, tileSize, 0.8f, 0.0f, 0.0f);
                } else if (tile == TileType.FRAGMENTO_MEMORIA || tile == TileType.FRAGMENTO_LOGICA || tile == TileType.FRAGMENTO_IDENTIDAD) {
                    renderQuad(startX + x * tileSize, startY + z * tileSize, tileSize, tileSize, 0.0f, 1.0f, 1.0f);
                }
            }
        }

        // Renderizar jugador (Blanco)
        float px = startX + player.getPosition().x * tileSize;
        float py = startY + player.getPosition().z * tileSize;
        renderQuad(px - 2, py - 2, 4, 4, 1.0f, 1.0f, 1.0f);

        minimapShader.unbind();
        glEnable(GL_DEPTH_TEST);
    }

    private void renderQuad(float x, float y, float w, float h, float r, float g, float b) {
        modelMatrix.identity().translate(x, y, 0).scale(w, h, 1);
        minimapShader.setUniform("uModel", modelMatrix);
        minimapShader.setUniform("uColor", r, g, b);
        quadMesh.render(); // Dibuja el cubo, pero como es proyeccion ortografica se vera 2D
    }

    public void cleanup() {
        if (minimapShader != null) minimapShader.cleanup();
        if (quadMesh != null) quadMesh.cleanup();
    }
}
