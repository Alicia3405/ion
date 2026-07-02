# NÚCLEO 404 (AION)

**NÚCLEO 404** es un juego de laberintos desarrollado en Java utilizando OpenGL (LWJGL). Sumérgete en el sistema de una Inteligencia Artificial llamada **AION**, la cual ha sido corrompida. Tu misión es navegar por su sistema central, recolectar fragmentos de memoria, lógica e identidad, y alcanzar el núcleo principal sin ser consumido por la corrupción.

## 🚀 Características
- **Gráficos en 3D (OpenGL):** Renderizado de laberintos utilizando mallas de cubos (CubeMesh) e iluminación mediante Shaders en GLSL.
- **Sistema de Corrupción:** Zonas corruptas que aumentan tu nivel de corrupción. Si llega al 100%, el sistema colapsa y pierdes.
- **Dificultad Dinámica:** Selección de nivel desde el Lobby interactivo mediante una interfaz visual (Normal / Difícil).
- **Modo Espectral:** Habilidad especial para revelar caminos ocultos.
- **Minimapa Interactivo:** Para no perderte dentro de los complejos laberintos del sistema.

## 🛠️ Tecnologías Utilizadas
- **Java 17** (o superior)
- **LWJGL 3** (Lightweight Java Game Library)
- **Maven** (Gestión de dependencias y construcción)
- **OpenGL 3.3 Core Profile** (Shaders y rendering)

## 🎮 Cómo Jugar
### Controles
- **W, A, S, D:** Movimiento del jugador.
- **Ratón:** Rotación de cámara (Pitch/Yaw).
- **SHIFT:** Correr (Sprint) para atravesar zonas corruptas más rápido.
- **E:** Interactuar con las Terminales para abrir puertas.
- **F:** Activar/Desactivar el Modo Espectral.
- **ESPACIO:** Iniciar el juego desde el Lobby.
- **R:** Reiniciar el nivel actual.
- **ESC:** Salir del juego.

### Objetivo
Recolecta los fragmentos de colores (Memoria, Lógica, Identidad) esparcidos por el laberinto, interactúa con las terminales para abrirte paso y llega al **Núcleo (Cubo Dorado)** antes de que tu nivel de corrupción alcance el 100%.

## ⚙️ Instalación y Ejecución

1. Clona el repositorio:
   ```bash
   git clone https://github.com/Alicia3405/ion.git
   ```
2. Accede al directorio del proyecto:
   ```bash
   cd ion
   ```
3. Compila y ejecuta el proyecto usando Maven:
   ```bash
   mvn clean compile exec:java
   ```

## 🏗️ Estructura del Proyecto
- `src/main/java/com/graphics/aion/`: Código fuente principal.
  - `core/`: Bucle principal y estados del juego (`Game.java`, `GameState.java`).
  - `gameplay/`: Lógica del jugador, cámara y sonido.
  - `rendering/`: Shaders, mallas 3D y renderizado de OpenGL.
  - `window/`: Gestión de la ventana de GLFW.
  - `world/`: Carga de mapas y tipos de celdas (`MazeMap.java`, `TileType.java`).
- `src/main/resources/`: Shaders en GLSL, sonidos y archivos `.txt` de los niveles.

## 📝 Licencia
Este proyecto es de uso libre con fines educativos y de demostración.
