# Diagrama UML de clases

GitHub dibuja el diagrama automáticamente a partir del bloque `mermaid`.

## Diseño final

```mermaid
classDiagram
    direction LR

    class Launcher {
        +main(String[] args)$
    }

    class HangmanApplication {
        +start(Stage stage)
    }

    class HangmanController {
        -TextField txtNombre
        -HBox hboxCasillas
        -Label lblInstruccion
        -Label lblIntentos
        -Label lblMensaje
        -Label lblLetrasProbadas
        -List~Label~ casillas
        -Partida partida
        -boolean resultadoGuardado
        +initialize()
        +configurarTeclado(Scene scene)
        -onNuevaPartida()
        -onTeclaEscrita(KeyEvent evento)
        -terminarPartida()
        -crearCasillas()
        -actualizarVista()
        -onVerHistorial()
    }

    class Partida {
        +int MAX_ERRORES$
        -String nombreJugador
        -String palabraSecreta
        -boolean[] descubiertas
        -Set~Character~ letrasProbadas
        -int errores
        -EstadoPartida estado
        -int apariciones
        +validarNombre(String nombre)$ String
        +esLetraValida(char c)$ boolean
        +procesarLetra(String texto) ResultadoJugada
        +getLetraCasilla(int posicion) String
        +getPalabraConGuiones() String
        +estaTerminada() boolean
        +getResultadoTexto() String
        +getIntentosRestantes() int
        +getErrores() int
    }

    class EstadoPartida {
        <<enumeration>>
        EN_CURSO
        VICTORIA
        DERROTA
    }

    class ResultadoJugada {
        <<enumeration>>
        ACIERTO
        FALLO
        REPETIDA
        INVALIDA
        PARTIDA_TERMINADA
    }

    class ArchivoPalabras {
        -Path ruta
        -Random random
        +leerPalabras() List~String~
        +elegirPalabraAlAzar() String
    }

    class ArchivoHistorial {
        -Path ruta
        +agregarRegistro(RegistroPartida registro)
        +existe() boolean
        +leerRegistros() List~RegistroPartida~
    }

    class RegistroPartida {
        -String nombre
        -String palabra
        -String resultado
        -int errores
        +desde(Partida partida)$ RegistroPartida
        +desdeLinea(String linea)$ RegistroPartida
        +aLinea() String
    }

    class ArchivoException {
        +ArchivoException(String mensaje)
    }

    Launcher ..> HangmanApplication : lanza
    HangmanApplication ..> HangmanController : configura teclado
    HangmanController --> Partida : partida actual
    HangmanController --> ArchivoPalabras
    HangmanController --> ArchivoHistorial
    Partida --> EstadoPartida
    Partida ..> ResultadoJugada : devuelve
    ArchivoHistorial ..> RegistroPartida : escribe / lee
    RegistroPartida ..> Partida : se crea desde
    ArchivoPalabras ..> ArchivoException : lanza
    ArchivoHistorial ..> ArchivoException : lanza
    Exception <|-- ArchivoException
```

**Cómo se respeta MVC**

- **Modelo** (`model/`): no importa nada de JavaFX. `Partida` decide si una letra es acierto, fallo, repetida o inválida, y cuándo se gana o se pierde. Las clases `Archivo*` leen y escriben los archivos de texto.
- **Vista** (`hangman-view.fxml` + `estilos.css`): solo describe los controles. Las casillas son `Label` que el controlador crea según la longitud de la palabra.
- **Controlador** (`HangmanController`): recibe los eventos (botones y teclado), llama al modelo y copia su estado a la vista en `actualizarVista()`.

## Alternativa considerada al inicio (para explicar el cambio)

Al empezar se consideró un diseño en el que la palabra se guardaba como un `char[]` con `'_'` en las letras ocultas y el controlador era quien decidía si la letra estaba repetida.

```mermaid
classDiagram
    class HangmanController {
        -char[] palabraVisible
        -List~Character~ letrasUsadas
        -int intentos
        -onTecla(KeyEvent e)
    }
    class Partida {
        -String palabra
        +contieneLetra(char c) boolean
    }
    HangmanController --> Partida
```

**Por qué cambió:** con ese diseño las reglas (repetida, error, victoria) quedaban en el controlador y no se podían probar sin abrir la ventana. Se movieron a `Partida.procesarLetra()`, que devuelve un `ResultadoJugada`; el controlador solo traduce ese resultado a un mensaje. Así las reglas se prueban con JUnit (`PartidaTest`).
