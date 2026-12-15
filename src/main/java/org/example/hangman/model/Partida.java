package org.example.hangman.model;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Estado y reglas de una partida de ahorcado.
 *
 * Representación:
 *  - palabraSecreta: String con la palabra en minúsculas.
 *  - descubiertas: arreglo boolean, una posición por letra; true si ya se reveló.
 *  - letrasProbadas: conjunto (sin repetidos) con todas las letras tecleadas, en orden.
 *  - errores: cantidad de letras distintas probadas que no estaban en la palabra.
 *
 * Esta clase no conoce JavaFX: solo recibe datos y responde.
 */
public class Partida {

    public static final int MAX_ERRORES = 6;

    private final String nombreJugador;
    private final String palabraSecreta;
    private final boolean[] descubiertas;
    private final Set<Character> letrasProbadas;
    private int errores;
    private EstadoPartida estado;

    /** Cuántas veces aparece la última letra procesada (para el mensaje "La letra A aparece 3 veces"). */
    private int apariciones;

    public Partida(String nombreJugador, String palabraSecreta) {
        if (palabraSecreta == null || palabraSecreta.isBlank()) {
            throw new IllegalArgumentException("La palabra secreta no puede estar vacía.");
        }
        this.nombreJugador = nombreJugador.trim();
        this.palabraSecreta = palabraSecreta.trim().toLowerCase();
        this.descubiertas = new boolean[this.palabraSecreta.length()];
        this.letrasProbadas = new LinkedHashSet<>();
        this.errores = 0;
        this.estado = EstadoPartida.EN_CURSO;
    }

    /**
     * Valida el nombre del jugador.
     *
     * @return null si el nombre es válido, o el mensaje de error.
     */
    public static String validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return "Escribe el nombre del jugador antes de iniciar.";
        }
        if (nombre.contains(",")) {
            return "El nombre no puede contener comas.";
        }
        return null;
    }

    /** Una letra válida es a-z o ñ (las palabras vienen sin tildes). */
    public static boolean esLetraValida(char c) {
        char minuscula = Character.toLowerCase(c);
        return (minuscula >= 'a' && minuscula <= 'z') || minuscula == 'ñ';
    }

    /**
     * Procesa el texto de una tecla.
     *
     * @param texto lo que entrega el evento de teclado (normalmente un carácter).
     * @return qué ocurrió con la jugada.
     */
    public ResultadoJugada procesarLetra(String texto) {
        apariciones = 0;

        if (estado != EstadoPartida.EN_CURSO) {
            return ResultadoJugada.PARTIDA_TERMINADA;
        }
        if (texto == null || texto.length() != 1 || !esLetraValida(texto.charAt(0))) {
            return ResultadoJugada.INVALIDA;
        }

        char letra = Character.toLowerCase(texto.charAt(0));

        if (letrasProbadas.contains(letra)) {
            return ResultadoJugada.REPETIDA;
        }
        letrasProbadas.add(letra);

        for (int i = 0; i < palabraSecreta.length(); i++) {
            if (palabraSecreta.charAt(i) == letra) {
                descubiertas[i] = true;
                apariciones++;
            }
        }

        if (apariciones > 0) {
            if (palabraCompleta()) {
                estado = EstadoPartida.VICTORIA;
            }
            return ResultadoJugada.ACIERTO;
        }

        errores++;
        if (errores >= MAX_ERRORES) {
            estado = EstadoPartida.DERROTA;
        }
        return ResultadoJugada.FALLO;
    }

    private boolean palabraCompleta() {
        for (boolean descubierta : descubiertas) {
            if (!descubierta) {
                return false;
            }
        }
        return true;
    }

    /**
     * Letra que debe mostrar cada casilla: la letra en mayúscula si ya se descubrió
     * (o si la partida terminó, para revelar la palabra), o "" si sigue oculta.
     */
    public String getLetraCasilla(int posicion) {
        if (descubiertas[posicion] || estado != EstadoPartida.EN_CURSO) {
            return String.valueOf(palabraSecreta.charAt(posicion)).toUpperCase();
        }
        return "";
    }

    /** La palabra con guiones bajos en las letras ocultas, por ejemplo "_ a _ a _ _ a". */
    public String getPalabraConGuiones() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < palabraSecreta.length(); i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(descubiertas[i] ? palabraSecreta.charAt(i) : '_');
        }
        return sb.toString();
    }

    public boolean estaTerminada() {
        return estado != EstadoPartida.EN_CURSO;
    }

    /** Resultado tal como se escribe en historial.txt. */
    public String getResultadoTexto() {
        return estado == EstadoPartida.VICTORIA ? "Victoria" : "Derrota";
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    public String getPalabraSecreta() {
        return palabraSecreta;
    }

    public int getLongitud() {
        return palabraSecreta.length();
    }

    public int getErrores() {
        return errores;
    }

    public int getIntentosRestantes() {
        return MAX_ERRORES - errores;
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    public int getApariciones() {
        return apariciones;
    }

    public Set<Character> getLetrasProbadas() {
        return Set.copyOf(letrasProbadas);
    }

    /** Letras probadas en el orden en que se tecleó, separadas por espacio y en mayúscula. */
    public String getLetrasProbadasTexto() {
        StringBuilder sb = new StringBuilder();
        for (char letra : letrasProbadas) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(letra));
        }
        return sb.toString();
    }
}
