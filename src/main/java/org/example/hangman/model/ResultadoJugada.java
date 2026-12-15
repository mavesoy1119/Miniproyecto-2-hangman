package org.example.hangman.model;

/**
 * Lo que ocurrió al procesar una tecla.
 * El controlador usa este valor para decidir qué mensaje mostrar.
 */
public enum ResultadoJugada {
    /** La letra estaba en la palabra y se revelaron sus posiciones. */
    ACIERTO,
    /** La letra se probó por primera vez y no está en la palabra: se descuenta un intento. */
    FALLO,
    /** La letra ya se había probado antes: no se descuenta nada. */
    REPETIDA,
    /** El dato no es una letra (número, símbolo, tilde, Enter...): no se descuenta nada. */
    INVALIDA,
    /** La partida ya terminó (o no ha empezado): la jugada se ignora. */
    PARTIDA_TERMINADA
}
