#version 330 core

in vec3 vColor;
in float vDistance;
in vec3 vWorldPos;

out vec4 fragColor;

uniform float uTime;
uniform float uCorruption;
uniform int uObjectType;
uniform int uSpectralMode;
uniform vec3 uBaseColor;
uniform int uIsPulsing;

// Ya no usamos ladrillos, el usuario quiere bloques sólidos continuos.
// Aplicamos una iluminación direccional simple para resaltar las esquinas y dar volumen.
void main() {
    vec3 finalColor = uBaseColor * vColor; 
    float alpha = 1.0;

    // Paredes sólidas como bloques (sin huecos, ni ladrillos)
    if (uObjectType == 1) {
        // Calcular la normal de la cara del cubo
        vec3 normal = normalize(cross(dFdx(vWorldPos), dFdy(vWorldPos)));
        
        // Luz direccional simulada viniendo desde arriba en diagonal
        vec3 lightDir = normalize(vec3(0.5, 0.8, 0.3));
        
        // Cálculo de iluminación (luz + luz ambiental base)
        float diff = max(dot(abs(normal), lightDir), 0.4); 
        // Usamos abs(normal) para que las caras opuestas tengan la misma luz y el laberinto se vea uniforme
        
        // Color lila sólido oscurecido o iluminado según la cara
        finalColor = finalColor * diff;
        
        // Si la corrupción es >= 50% (0.5), hacer que las paredes parpadeen amarillo
        if (uCorruption >= 0.5) {
            float blink = abs(sin(uTime * 4.0));
            vec3 yellowWarn = vec3(0.9, 0.8, 0.1);
            finalColor = mix(finalColor, yellowWarn, blink * 0.6);
        }
    }

    
    // Puertas (Campos de fuerza digitales)
    if (uObjectType == 5) {

        float energy = fract(vWorldPos.y * 5.0 - uTime * 3.0);
        finalColor += vec3(0.2, 0.0, 0.5) * energy;
        alpha = 0.8; // Ligeramente transparente
    }

    if (uIsPulsing == 1) {
        float pulso = 0.7 + 0.3 * sin(uTime * 3.0);
        finalColor *= pulso;
    }

    if (uObjectType == 2 || (uCorruption > 0.5 && uObjectType == 1)) {
        float glitch = step(0.95 - (uCorruption * 0.1), fract(sin(gl_FragCoord.y * 12.0 + uTime * 25.0) * 100.0));
        finalColor.r += glitch * 0.5 * uCorruption;
        finalColor.g -= glitch * 0.2;
    }

    if (uSpectralMode == 1) {
        float pulsoEsp = 0.8 + 0.2 * sin(uTime * 5.0);
        finalColor = vec3(finalColor.r * 0.3, finalColor.g * 1.2, finalColor.b * 1.5) * pulsoEsp;
    }

    float fogStart = 5.0;
    float fogEnd = 20.0;
    float fogFactor = clamp((fogEnd - vDistance) / (fogEnd - fogStart), 0.0, 1.0);
    
    vec3 fogColor = vec3(0.05, 0.03, 0.08);
    if (uSpectralMode == 1) {
        fogColor = vec3(0.0, 0.05, 0.1);
    }
    
    finalColor = mix(fogColor, finalColor, fogFactor);

    fragColor = vec4(finalColor, alpha);
}
