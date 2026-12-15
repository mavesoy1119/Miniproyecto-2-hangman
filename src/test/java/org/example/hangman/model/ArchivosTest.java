package org.example.hangman.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de palabras.txt e historial.txt usando una carpeta temporal,
 * para no tocar los archivos reales del juego.
 */
class ArchivosTest {

    @TempDir
    Path carpeta;

    // ---------- palabras.txt ----------

    @Test
    void leePalabrasIgnorandoLineasEnBlanco() throws Exception {
        Path ruta = carpeta.resolve("palabras.txt");
        Files.writeString(ruta, "palabra\n\n  banana  \nsol\n", StandardCharsets.UTF_8);

        List<String> palabras = new ArchivoPalabras(ruta).leerPalabras();
        assertEquals(List.of("palabra", "banana", "sol"), palabras);
    }

    @Test
    void archivoDeUnaSolaPalabraSiempreEligeEsaPalabra() throws Exception {
        Path ruta = carpeta.resolve("palabras.txt");
        Files.writeString(ruta, "palabra\n", StandardCharsets.UTF_8);

        ArchivoPalabras archivo = new ArchivoPalabras(ruta);
        for (int i = 0; i < 20; i++) {
            assertEquals("palabra", archivo.elegirPalabraAlAzar());
        }
    }

    @Test
    void palabrasAusenteDaError() {
        ArchivoPalabras archivo = new ArchivoPalabras(carpeta.resolve("no-existe.txt"));
        ArchivoException e = assertThrows(ArchivoException.class, archivo::leerPalabras);
        assertTrue(e.getMessage().contains("No se encontró"));
    }

    @Test
    void palabrasVacioDaError() throws Exception {
        Path ruta = carpeta.resolve("palabras.txt");
        Files.writeString(ruta, "\n   \n", StandardCharsets.UTF_8);

        ArchivoException e = assertThrows(ArchivoException.class, new ArchivoPalabras(ruta)::leerPalabras);
        assertTrue(e.getMessage().contains("vacío"));
    }

    @Test
    void palabrasIlegibleDaError() throws Exception {
        // Una carpeta con el nombre del archivo no se puede leer como texto: simula un archivo inaccesible.
        Path ruta = carpeta.resolve("palabras.txt");
        Files.createDirectory(ruta);

        ArchivoException e = assertThrows(ArchivoException.class, new ArchivoPalabras(ruta)::leerPalabras);
        assertTrue(e.getMessage().contains("No se pudo leer"));
    }

    // ---------- historial.txt ----------

    @Test
    void historialAgregaUnaLineaPorPartidaYConservaLasAnteriores() throws Exception {
        Path ruta = carpeta.resolve("historial.txt");
        ArchivoHistorial historial = new ArchivoHistorial(ruta);
        assertFalse(historial.existe());

        historial.agregarRegistro(new RegistroPartida("Sara", "palabra", "Victoria", 2));
        historial.agregarRegistro(new RegistroPartida("Juan", "banana", "Derrota", 6));

        List<String> lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
        assertEquals(List.of("Sara,palabra,Victoria,2", "Juan,banana,Derrota,6"), lineas);

        List<RegistroPartida> registros = historial.leerRegistros();
        assertEquals(2, registros.size());
        assertEquals("Sara", registros.get(0).getNombre());
        assertEquals(6, registros.get(1).getErrores());
    }

    @Test
    void registroSeArmaDesdeUnaPartidaTerminada() {
        Partida partida = new Partida("Sara", "sol");
        partida.procesarLetra("x");
        partida.procesarLetra("s");
        partida.procesarLetra("o");
        partida.procesarLetra("l");
        assertEquals("Sara,sol,Victoria,1", RegistroPartida.desde(partida).aLinea());
    }

    @Test
    void lineasMalFormadasSeOmitenAlLeer() throws Exception {
        Path ruta = carpeta.resolve("historial.txt");
        Files.writeString(ruta, "Sara,palabra,Victoria,2\nlinea rota\n\nAna,sol,Derrota,x\n",
                StandardCharsets.UTF_8);

        List<RegistroPartida> registros = new ArchivoHistorial(ruta).leerRegistros();
        assertEquals(1, registros.size());
    }

    @Test
    void falloAlGuardarHistorialDaError() throws Exception {
        // Si historial.txt es una carpeta, no se puede escribir: simula el fallo de guardado.
        Path ruta = carpeta.resolve("historial.txt");
        Files.createDirectory(ruta);

        ArchivoHistorial historial = new ArchivoHistorial(ruta);
        ArchivoException e = assertThrows(ArchivoException.class,
                () -> historial.agregarRegistro(new RegistroPartida("Sara", "sol", "Victoria", 0)));
        assertTrue(e.getMessage().contains("No se pudo guardar"));
    }
}
