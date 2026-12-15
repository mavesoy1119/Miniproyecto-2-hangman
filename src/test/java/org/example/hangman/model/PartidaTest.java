package org.example.hangman.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas del modelo con palabras controladas (sin interfaz).
 * Corresponden a las filas "Modelo" de docs/matriz_pruebas.md.
 */
class PartidaTest {

    @Test
    void nuevaPartidaEmpiezaConCasillasVaciasYSeisIntentos() {
        Partida partida = new Partida("Sara", "palabra");
        assertEquals(7, partida.getLongitud());
        assertEquals("_ _ _ _ _ _ _", partida.getPalabraConGuiones());
        assertEquals(6, partida.getIntentosRestantes());
        assertEquals(EstadoPartida.EN_CURSO, partida.getEstado());
        for (int i = 0; i < partida.getLongitud(); i++) {
            assertEquals("", partida.getLetraCasilla(i));
        }
    }

    @Test
    void letraRepetidaEnLaPalabraSeRevelaEnTodasSusPosiciones() {
        Partida partida = new Partida("Sara", "palabra");
        assertEquals(ResultadoJugada.ACIERTO, partida.procesarLetra("a"));
        assertEquals("_ a _ a _ _ a", partida.getPalabraConGuiones());
        assertEquals(3, partida.getApariciones());
        assertEquals(6, partida.getIntentosRestantes());
    }

    @Test
    void mayusculaCuentaComoLaMismaLetra() {
        Partida partida = new Partida("Sara", "palabra");
        assertEquals(ResultadoJugada.ACIERTO, partida.procesarLetra("A"));
        assertEquals("_ a _ a _ _ a", partida.getPalabraConGuiones());
        assertEquals(ResultadoJugada.REPETIDA, partida.procesarLetra("a"));
    }

    @Test
    void letraIncorrectaPorPrimeraVezDescuentaUnIntento() {
        Partida partida = new Partida("Sara", "palabra");
        assertEquals(ResultadoJugada.FALLO, partida.procesarLetra("z"));
        assertEquals(5, partida.getIntentosRestantes());
        assertEquals(1, partida.getErrores());
    }

    @Test
    void letraYaProbadaNoDescuentaIntentos() {
        Partida partida = new Partida("Sara", "palabra");
        partida.procesarLetra("z");
        assertEquals(ResultadoJugada.REPETIDA, partida.procesarLetra("z"));
        assertEquals(5, partida.getIntentosRestantes());

        partida.procesarLetra("p");
        assertEquals(ResultadoJugada.REPETIDA, partida.procesarLetra("p"));
        assertEquals(5, partida.getIntentosRestantes());
    }

    @Test
    void datoInvalidoNoDescuentaIntentos() {
        Partida partida = new Partida("Sara", "palabra");
        String[] invalidos = {"5", "#", " ", "á", "\r", "\b", "", "ab"};
        for (String dato : invalidos) {
            assertEquals(ResultadoJugada.INVALIDA, partida.procesarLetra(dato), "dato: " + dato);
        }
        assertEquals(6, partida.getIntentosRestantes());
        assertTrue(partida.getLetrasProbadas().isEmpty());
    }

    @Test
    void victoriaAlRevelarTodaLaPalabra() {
        Partida partida = new Partida("Sara", "palabra");
        partida.procesarLetra("x"); // 1 error
        partida.procesarLetra("p");
        partida.procesarLetra("a");
        partida.procesarLetra("l");
        partida.procesarLetra("b");
        assertFalse(partida.estaTerminada());
        assertEquals(ResultadoJugada.ACIERTO, partida.procesarLetra("r"));
        assertEquals(EstadoPartida.VICTORIA, partida.getEstado());
        assertEquals("Victoria", partida.getResultadoTexto());
        assertEquals(1, partida.getErrores());
    }

    @Test
    void derrotaAlSextoErrorYSeRevelaLaPalabra() {
        Partida partida = new Partida("Sara", "palabra");
        String[] errores = {"q", "w", "e", "t", "y"};
        for (String letra : errores) {
            partida.procesarLetra(letra);
        }
        assertFalse(partida.estaTerminada());
        assertEquals(1, partida.getIntentosRestantes());

        assertEquals(ResultadoJugada.FALLO, partida.procesarLetra("u"));
        assertEquals(EstadoPartida.DERROTA, partida.getEstado());
        assertEquals("Derrota", partida.getResultadoTexto());
        assertEquals(0, partida.getIntentosRestantes());
        // Al terminar, todas las casillas muestran la palabra secreta.
        assertEquals("P", partida.getLetraCasilla(0));
        assertEquals("R", partida.getLetraCasilla(5));
    }

    @Test
    void despuesDelResultadoNoSeProcesanMasJugadas() {
        Partida partida = new Partida("Sara", "sol");
        partida.procesarLetra("s");
        partida.procesarLetra("o");
        partida.procesarLetra("l");
        assertEquals(EstadoPartida.VICTORIA, partida.getEstado());

        assertEquals(ResultadoJugada.PARTIDA_TERMINADA, partida.procesarLetra("z"));
        assertEquals(EstadoPartida.VICTORIA, partida.getEstado());
        assertEquals(0, partida.getErrores());
        assertEquals(3, partida.getLetrasProbadas().size());
    }

    @Test
    void validacionDelNombre() {
        assertNotNull(Partida.validarNombre(""));
        assertNotNull(Partida.validarNombre("   "));
        assertNotNull(Partida.validarNombre(null));
        assertNotNull(Partida.validarNombre("Sara,Lopez"));
        assertNull(Partida.validarNombre("Sara"));
        assertNull(Partida.validarNombre("Juan Angel"));
    }

    @Test
    void letrasProbadasSeMuestranEnOrden() {
        Partida partida = new Partida("Sara", "palabra");
        partida.procesarLetra("z");
        partida.procesarLetra("a");
        partida.procesarLetra("z");
        assertEquals("Z A", partida.getLetrasProbadasTexto());
    }
}
