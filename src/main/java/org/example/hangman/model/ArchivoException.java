package org.example.hangman.model;

/**
 * Error al leer o escribir uno de los archivos de texto del juego.
 * El mensaje ya viene listo para mostrarlo en la interfaz.
 */
public class ArchivoException extends Exception {

    public ArchivoException(String mensaje) {
        super(mensaje);
    }

    public ArchivoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
