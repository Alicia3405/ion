#version 330 core

layout (location = 0) in vec3 aPos;
layout (location = 1) in vec3 aColor;

out vec3 vColor;
out float vDistance;
out vec3 vWorldPos;

uniform mat4 uModel;
uniform mat4 uView;
uniform mat4 uProjection;

uniform float uTime;
uniform float uCorruption;
uniform int uObjectType;

void main() {
    vec4 worldPos = uModel * vec4(aPos, 1.0);
    
    // Deformación si es muro corrupto
    if (uObjectType == 1 || uObjectType == 2) {
        float distortion = sin(worldPos.x * 4.0 + worldPos.z * 3.0 + uTime * 5.0);
        worldPos.y += distortion * 0.08 * uCorruption;
    }

    vWorldPos = worldPos.xyz;
    vec4 viewPos = uView * worldPos;
    vDistance = length(viewPos.xyz);
    
    gl_Position = uProjection * viewPos;
    vColor = aColor;
}
