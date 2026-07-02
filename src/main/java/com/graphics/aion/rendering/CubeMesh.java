package com.graphics.aion.rendering;

import org.lwjgl.system.MemoryUtil;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import static org.lwjgl.opengl.GL30.*;

/**
 * Representa la malla de un cubo 3D simple.
 * Utiliza Vertex Array Objects (VAO) y Vertex Buffer Objects (VBO).
 */
public class CubeMesh {
    private final int vaoId;
    private final int vboVertexId;
    private final int vboColorId;
    private final int vboIndexId;
    private final int vertexCount;

    public CubeMesh() {
        // Vértices de un cubo (x, y, z).
        // Tamaño 1x1x1 centrado en (0.5, 0.5, 0.5) para facilitar el alineamiento con la cuadrícula.
        float[] positions = new float[]{
            0.0f, 1.0f, 0.0f, // 0 - Top Front Left
            0.0f, 0.0f, 0.0f, // 1 - Bottom Front Left
            1.0f, 0.0f, 0.0f, // 2 - Bottom Front Right
            1.0f, 1.0f, 0.0f, // 3 - Top Front Right
            0.0f, 1.0f, 1.0f, // 4 - Top Back Left
            1.0f, 1.0f, 1.0f, // 5 - Top Back Right
            0.0f, 0.0f, 1.0f, // 6 - Bottom Back Left
            1.0f, 0.0f, 1.0f, // 7 - Bottom Back Right
        };

        // Colores base para cada vértice (blanco), el fragment shader lo modificará
        float[] colors = new float[]{
            1.0f, 1.0f, 1.0f,
            1.0f, 1.0f, 1.0f,
            1.0f, 1.0f, 1.0f,
            1.0f, 1.0f, 1.0f,
            1.0f, 1.0f, 1.0f,
            1.0f, 1.0f, 1.0f,
            1.0f, 1.0f, 1.0f,
            1.0f, 1.0f, 1.0f,
        };

        // Índices para dibujar los triángulos en orden Antihorario (CCW)
        int[] indices = new int[]{
            // Cara Frontal (Z=0, Normal -Z)
            1, 0, 3, 1, 3, 2,
            // Cara Trasera (Z=1, Normal +Z)
            6, 7, 5, 6, 5, 4,
            // Cara Superior (Y=1, Normal +Y)
            0, 4, 5, 0, 5, 3,
            // Cara Inferior (Y=0, Normal -Y)
            1, 2, 7, 1, 7, 6,
            // Cara Izquierda (X=0, Normal -X)
            6, 4, 0, 6, 0, 1,
            // Cara Derecha (X=1, Normal +X)
            2, 3, 5, 2, 5, 7
        };

        vertexCount = indices.length;

        FloatBuffer posBuffer = null;
        FloatBuffer colorBuffer = null;
        IntBuffer indicesBuffer = null;

        try {
            // Creamos el VAO
            vaoId = glGenVertexArrays();
            glBindVertexArray(vaoId);

            // Buffer de Posiciones
            vboVertexId = glGenBuffers();
            posBuffer = MemoryUtil.memAllocFloat(positions.length);
            posBuffer.put(positions).flip();
            glBindBuffer(GL_ARRAY_BUFFER, vboVertexId);
            glBufferData(GL_ARRAY_BUFFER, posBuffer, GL_STATIC_DRAW);
            glEnableVertexAttribArray(0); // Layout 0 en el Vertex Shader
            glVertexAttribPointer(0, 3, GL_FLOAT, false, 0, 0);

            // Buffer de Colores
            vboColorId = glGenBuffers();
            colorBuffer = MemoryUtil.memAllocFloat(colors.length);
            colorBuffer.put(colors).flip();
            glBindBuffer(GL_ARRAY_BUFFER, vboColorId);
            glBufferData(GL_ARRAY_BUFFER, colorBuffer, GL_STATIC_DRAW);
            glEnableVertexAttribArray(1); // Layout 1 en el Vertex Shader
            glVertexAttribPointer(1, 3, GL_FLOAT, false, 0, 0);

            // Buffer de Índices
            vboIndexId = glGenBuffers();
            indicesBuffer = MemoryUtil.memAllocInt(indices.length);
            indicesBuffer.put(indices).flip();
            glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, vboIndexId);
            glBufferData(GL_ELEMENT_ARRAY_BUFFER, indicesBuffer, GL_STATIC_DRAW);

            // Desvinculamos el VBO y VAO
            glBindBuffer(GL_ARRAY_BUFFER, 0);
            glBindVertexArray(0);

        } finally {
            if (posBuffer != null) MemoryUtil.memFree(posBuffer);
            if (colorBuffer != null) MemoryUtil.memFree(colorBuffer);
            if (indicesBuffer != null) MemoryUtil.memFree(indicesBuffer);
        }
    }

    public void render() {
        // Enlazar VAO y dibujar
        glBindVertexArray(vaoId);
        glDrawElements(GL_TRIANGLES, vertexCount, GL_UNSIGNED_INT, 0);
        glBindVertexArray(0);
    }

    public void cleanup() {
        glDisableVertexAttribArray(0);
        glDisableVertexAttribArray(1);

        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glDeleteBuffers(vboVertexId);
        glDeleteBuffers(vboColorId);
        glDeleteBuffers(vboIndexId);

        glBindVertexArray(0);
        glDeleteVertexArrays(vaoId);
    }
}
