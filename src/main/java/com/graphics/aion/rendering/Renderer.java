package com.graphics.aion.rendering;

import com.graphics.aion.gameplay.Player;
import com.graphics.aion.window.Window;
import com.graphics.aion.world.MazeMap;
import com.graphics.aion.world.TileType;
import org.joml.Matrix4f;

import static org.lwjgl.opengl.GL11.*;

public class Renderer {
    private ShaderProgram shaderProgram;
    private CubeMesh cubeMesh;
    private MinimapRenderer minimapRenderer;
    
    private Matrix4f projectionMatrix;
    private Matrix4f viewMatrix;
    private Matrix4f modelMatrix;

    private float time = 0.0f;
    private Window window;

    public void init(Window window) throws Exception {
        this.window = window;
        cubeMesh = new CubeMesh();
        minimapRenderer = new MinimapRenderer();
        minimapRenderer.init();

        setupShaders();
        
        projectionMatrix = new Matrix4f();
        viewMatrix = new Matrix4f();
        modelMatrix = new Matrix4f();
    }

    private void setupShaders() throws Exception {
        shaderProgram = new ShaderProgram();
        shaderProgram.createVertexShader(ShaderProgram.loadResource("/shaders/vertex.glsl"));
        shaderProgram.createFragmentShader(ShaderProgram.loadResource("/shaders/fragment.glsl"));
        shaderProgram.link();

        shaderProgram.createUniform("uProjection");
        shaderProgram.createUniform("uView");
        shaderProgram.createUniform("uModel");
        
        shaderProgram.createUniform("uTime");
        shaderProgram.createUniform("uCorruption");
        shaderProgram.createUniform("uObjectType");
        shaderProgram.createUniform("uSpectralMode");
        
        shaderProgram.createUniform("uBaseColor");
        shaderProgram.createUniform("uIsPulsing");
    }

    public void render(MazeMap map, Player player, float deltaTime) {
        time += deltaTime;

        float aspectRatio = (float) window.getWidth() / window.getHeight();
        projectionMatrix.identity().perspective((float) Math.toRadians(60.0f), aspectRatio, 0.1f, 100.0f);
        
        viewMatrix.identity()
            .rotateX((float) Math.toRadians(player.getPitch()))
            .rotateY((float) Math.toRadians(player.getYaw()))
            .translate(-player.getPosition().x, -player.getPosition().y, -player.getPosition().z);

        shaderProgram.bind();
        shaderProgram.setUniform("uProjection", projectionMatrix);
        shaderProgram.setUniform("uView", viewMatrix);
        shaderProgram.setUniform("uTime", time);
        shaderProgram.setUniform("uCorruption", player.getCorruption());
        shaderProgram.setUniform("uSpectralMode", player.isSpectralModeActive() ? 1 : 0);

        for (int z = 0; z < map.getDepth(); z++) {
            for (int x = 0; x < map.getWidth(); x++) {
                int tile = map.getTile(x, z);
                
                // Piso (Lila suave y sólido)
                if (tile == TileType.CAMINO) {
                    renderCube(x, -1.0f, z, TileType.SHADER_OBJ_PISO, 1.0f, 0.4f, 0.3f, 0.5f, 0);
                    continue;
                }
                
                if (tile == TileType.MURO) {
                    renderCube(x, 0.0f, z, TileType.SHADER_OBJ_MURO, 1.0f, 0.55f, 0.35f, 0.7f, 0); // Lila sólido
                } else if (tile == TileType.CORRUPCION) {
                    renderCube(x, -1.0f, z, TileType.SHADER_OBJ_CORRUPTO, 1.0f, 0.7f, 0.1f, 0.2f, 1);
                } else if (tile == TileType.FRAGMENTO_MEMORIA) {
                    renderCube(x, 0.5f + (float)Math.sin(time*2)*0.2f, z, TileType.SHADER_OBJ_FRAGMENTO, 0.3f, 0.0f, 0.8f, 1.0f, 1);
                } else if (tile == TileType.FRAGMENTO_LOGICA) {
                    renderCube(x, 0.5f + (float)Math.sin(time*2)*0.2f, z, TileType.SHADER_OBJ_FRAGMENTO, 0.3f, 0.6f, 0.3f, 0.7f, 1);
                } else if (tile == TileType.FRAGMENTO_IDENTIDAD) {
                    renderCube(x, 0.5f + (float)Math.sin(time*2)*0.2f, z, TileType.SHADER_OBJ_FRAGMENTO, 0.3f, 1.0f, 1.0f, 1.0f, 1);
                } else if (tile == TileType.PUERTA) {
                    renderCube(x, 0.0f, z, TileType.SHADER_OBJ_PUERTA, 1.0f, 0.3f, 0.2f, 0.5f, 0); 
                } else if (tile == TileType.TERMINAL) {
                    renderCube(x, 0.0f, z, TileType.SHADER_OBJ_PISO, 0.6f, 0.1f, 0.9f, 0.3f, 1); // Verde intermitente
                } else if (tile == TileType.NUCLEO) {
                    renderCube(x, 0.0f, z, TileType.SHADER_OBJ_NUCLEO, 0.8f, 1.0f, 0.84f, 0.0f, 1);
                    renderOrbitingCubes(x, z);
                } else if (tile == TileType.CAMINO_ESPECTRAL && player.isSpectralModeActive()) {
                    renderCube(x, -1.0f, z, TileType.SHADER_OBJ_PISO, 1.0f, 0.0f, 1.0f, 1.0f, 1);
                }
            }
        }

        shaderProgram.unbind();
        minimapRenderer.render(map, player, window.getWidth(), window.getHeight());
    }

    private void renderOrbitingCubes(float centerX, float centerZ) {
        float radius = 1.2f;
        for (int i = 0; i < 4; i++) {
            float angle = time * 2.0f + (i * (float)Math.PI / 2.0f);
            float orbX = centerX + (float) Math.cos(angle) * radius;
            float orbZ = centerZ + (float) Math.sin(angle) * radius;
            float orbY = (float) Math.sin(time + i) * 0.5f;
            
            renderCube(orbX, orbY, orbZ, TileType.SHADER_OBJ_NUCLEO, 0.2f, 1.0f, 0.84f, 0.0f, 1);
        }
    }

    private void renderCube(float x, float y, float z, int objType, float scale, float r, float g, float b, int isPulsing) {
        modelMatrix.identity()
            .translate(x, y, z)
            .scale(scale)
            .translate(-0.5f * (1-scale), 0, -0.5f * (1-scale));
            
        shaderProgram.setUniform("uModel", modelMatrix);
        shaderProgram.setUniform("uObjectType", objType);
        shaderProgram.setUniform("uBaseColor", r, g, b);
        shaderProgram.setUniform("uIsPulsing", isPulsing);

        cubeMesh.render();
    }

    public void cleanup() {
        if (shaderProgram != null) shaderProgram.cleanup();
        if (cubeMesh != null) cubeMesh.cleanup();
        if (minimapRenderer != null) minimapRenderer.cleanup();
    }
}
