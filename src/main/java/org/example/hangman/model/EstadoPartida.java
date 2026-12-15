package org.example.hangman.model;

/**
 * Estados posibles de una partida.
 * Solo en EN_CURSO se procesan letras.
 */
public enum EstadoPartida {
    EN_CURSO,
    VICTORIA,
    DERROTA
}
