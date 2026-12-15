package org.example.hangman.model;

/**
 * Una línea de historial.txt: nombre,palabra,resultado,errores
 * Ejemplo: Sara,palabra,Victoria,2
 */
public class RegistroPartida {

    private final String nombre;
    private final String palabra;
    private final String resultado;
    private final int errores;

    public RegistroPartida(String nombre, String palabra, String resultado, int errores) {
        this.nombre = nombre;
        this.palabra = palabra;
        this.resultado = resultado;
        this.errores = errores;
    }

    /** Crea el registro a partir de una partida terminada. */
    public static RegistroPartida desde(Partida partida) {
        return new RegistroPartida(partida.getNombreJugador(), partida.getPalabraSecreta(),
                partida.getResultadoTexto(), partida.getErrores());
    }

    /**
     * Convierte una línea del archivo en registro.
     *
     * @return el registro, o null si la línea no tiene el formato esperado.
     */
    public static RegistroPartida desdeLinea(String linea) {
        String[] partes = linea.split(",");
        if (partes.length != 4) {
            return null;
        }
        try {
            int errores = Integer.parseInt(partes[3].trim());
            return new RegistroPartida(partes[0].trim(), partes[1].trim(), partes[2].trim(), errores);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Línea lista para escribir en historial.txt (sin salto de línea). */
    public String aLinea() {
        return nombre + "," + palabra + "," + resultado + "," + errores;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPalabra() {
        return palabra;
    }

    public String getResultado() {
        return resultado;
    }

    public int getErrores() {
        return errores;
    }
}
