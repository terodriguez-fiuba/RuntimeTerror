# RuntimeTerror · La fuga de la mazmorra

Trabajo práctico universitario de Algoritmos y Estructuras de Datos (CB100, FIUBA). Es un juego por turnos en Java donde el héroe explora una mazmorra, abre cofres, evita monstruos y busca la salida antes de quedarse sin energía. Incluye tres dificultades, una carrera de diez niveles, guardado, ranking y una interfaz gráfica con alternativa por consola.

## Ejecutar

El proyecto usa Java 25 y trae el Gradle Wrapper. Desde la raíz:

| Acción | Windows | Linux y macOS |
|---|---|---|
| Jugar | `.\gradlew.bat run` | `./gradlew run` |
| Ejecutar los tests | `.\gradlew.bat test` | `./gradlew test` |
| Compilar y verificar | `.\gradlew.bat build` | `./gradlew build` |

En la ventana, usá WASD o las flechas para moverte. La configuración se lee de `configuracion.json`. El juego genera imágenes de la partida en `salida/` mientras se ejecuta.

## Implementación y decisiones

- **Generación reproducible.** `GeneradorRuntimeTerror` abre salas en una matriz de caracteres y usa una pila para recorrer y conectar sus centros con pasillos. Una semilla fija permite repetir las decisiones aleatorias con el mismo código y los mismos parámetros.
- **Salida y enemigos.** Una búsqueda en anchura (BFS) mide el camino más corto desde la entrada a cada celda alcanzable. La salida se ubica en una de las celdas de mayor distancia. La distancia Manhattan exige una separación mínima entre los monstruos y la entrada.
- **Intercambio por JSON.** `GeneradorDeLaberinto` define una entrada y salida de texto JSON. `ClienteDeGenerador` adapta el pedido y lee la respuesta con Gson. `ValidadorDePlanos` revisa las reglas del plano y reúne los errores para poder diagnosticarlos juntos.
- **Planos y juego.** `ConstructorDeMazmorra` convierte los planos en celdas del juego, conecta pisos y tableros y resuelve los accesos laterales al integrar un generador. El motor y las vistas separan las reglas de juego de la forma de mostrar el estado.
- **Pruebas.** Hay tests JUnit para generación, conectividad, contrato JSON y reglas del juego. El test de generación válida cubre 20 semillas por dificultad.

El historial de este repositorio registra la importación por archivo de la versión académica. Las fuentes y pruebas viven en `app/src/` y los recursos de ejecución en `app/src/main/resources/`.
