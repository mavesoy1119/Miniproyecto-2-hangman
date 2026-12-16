# Hangman · El ahorcado

Mini proyecto 2 — Fundamentos de Programación Orientada a Eventos (750014C)
Profesora: Paola J. Rodríguez Carrillo

Aplicación de escritorio en **Java y JavaFX** en la que una persona juega ahorcado contra el computador. El computador elige una palabra secreta de `palabras.txt` y el jugador la adivina tecleando letras directamente, sin campo de texto ni botón de confirmar. Gana si descubre la palabra antes de cometer seis errores. Cada partida terminada se agrega como una línea a `historial.txt`.

## Integrantes

| Nombre | Código | Correo institucional | Usuario de GitHub |
|---|---|---|---|
| Juan Ángel Mavesoy Rivadeneira | 2535293 | juan.mavesoy@correounivalle.edu.co | mavesoy1119 |
| Alejandra Villota | 2437438 | sarah.villota@correounivalle.edu.co | alevibs |

## Requisitos

- **JDK 17** o superior.
- **Maven** (no hace falta instalarlo: el proyecto incluye el *wrapper* `mvnw` / `mvnw.cmd`).
- JavaFX 21.0.6 (Maven lo descarga automáticamente; está declarado en `pom.xml`).

## Cómo ejecutar

### Opción 1: IntelliJ IDEA
1. Abrir la carpeta del proyecto (`File → Open`) y esperar a que Maven cargue las dependencias.
2. Ejecutar la clase `org.example.hangman.Launcher` (botón ▶).

> El juego busca `palabras.txt` y escribe `historial.txt` en la **carpeta de trabajo**, que en IntelliJ y con Maven es la raíz del proyecto (donde está este README).

### Opción 2: línea de comandos
```bash
# Windows
mvnw.cmd clean javafx:run

# macOS / Linux
./mvnw clean javafx:run
```

### Pruebas automáticas del modelo
```bash
mvnw.cmd test        # Windows
./mvnw test          # macOS / Linux
```

## Cómo se juega

1. Escribir el nombre del jugador (no puede estar vacío ni tener comas) y pulsar **Nueva partida**.
2. Teclear letras. Si la letra está en la palabra, se revelan todas sus posiciones; si no está y es la primera vez que se prueba, se descuenta un intento.
3. Una letra repetida o una tecla que no es letra (número, símbolo, tilde, Enter) solo muestra un mensaje: no descuenta intentos.
4. Al descubrir la palabra aparece **Victoria**; al sexto error, **Derrota**. En ambos casos se revela la palabra, se guarda el resultado y el juego deja de procesar teclas hasta la siguiente partida.
5. **Ver historial** muestra todas las partidas guardadas.

## Archivos de texto

| Archivo | Formato | Cuándo se usa |
|---|---|---|
| `palabras.txt` | Una palabra por línea, en minúsculas y sin tildes | Se lee completo cada vez que se pulsa Nueva partida |
| `historial.txt` | `nombre,palabra,resultado,errores` — ej. `Sara,palabra,Victoria,2` | Se le agrega una línea al terminar cada partida (modo *append*); se lee con Ver historial |

## Organización (MVC)

```
src/main/java/org/example/hangman/
├── model/
│   ├── Partida.java            Palabra secreta, letras probadas, errores y reglas de cada jugada
│   ├── EstadoPartida.java      EN_CURSO, VICTORIA, DERROTA
│   ├── ResultadoJugada.java    ACIERTO, FALLO, REPETIDA, INVALIDA, PARTIDA_TERMINADA
│   ├── ArchivoPalabras.java    Lee palabras.txt y elige una palabra al azar
│   ├── ArchivoHistorial.java   Agrega y lee líneas de historial.txt
│   ├── RegistroPartida.java    Una línea del historial
│   └── ArchivoException.java   Error de lectura/escritura con mensaje para el usuario
├── controller/
│   └── HangmanController.java  Atiende botones y teclado, consulta el modelo y actualiza la vista
├── HangmanApplication.java     Carga la vista y conecta el teclado a la escena
└── Launcher.java               Punto de entrada

src/main/resources/org/example/hangman/
├── hangman-view.fxml           Vista
└── estilos.css                 Estilos de casillas y mensajes

src/test/java/org/example/hangman/model/
├── PartidaTest.java            Reglas del juego con palabras controladas
└── ArchivosTest.java           palabras.txt e historial.txt en carpetas temporales
```

## Documentación (anexos)

- [Informe del mini proyecto (PDF)](docs/Informe_Miniproyecto_2.pdf)
- [Diagrama UML de clases](docs/uml_clases.md)
- [Matriz de pruebas](docs/matriz_pruebas.md)
- [Registros de corrección](docs/registros_correccion.md)

## Versión entregada

Commit evaluado: [43106fd](https://github.com/mavesoy1119/Miniproyecto-2-hangman/commit/43106fd16343474d4b7d4cd0bddc795c8493441c)
