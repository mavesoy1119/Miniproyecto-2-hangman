package org.example.hangman.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Lee palabras.txt (una palabra por línea) y elige una palabra al azar.
 * El archivo se vuelve a leer al iniciar cada partida, así que si se corrige
 * mientras el juego está abierto, basta con pulsar Nueva partida otra vez.
 */
public class ArchivoPalabras {

    private final Path ruta;
    private final Random random;

    /** Usa palabras.txt en la carpeta desde donde se ejecuta el juego (la raíz del proyecto). */
    public ArchivoPalabras() {
        this(Paths.get("palabras.txt"));
    }

    public ArchivoPalabras(Path ruta) {
        this.ruta = ruta;
        this.random = new Random();
    }

    /**
     * Lee todas las palabras del archivo como String.
     * Ignora líneas en blanco y quita espacios al inicio y al final.
     *
     * @throws ArchivoException si el archivo falta, no se puede leer o no tiene palabras.
     */
    public List<String> leerPalabras() throws ArchivoException {
        if (!Files.exists(ruta)) {
            throw new ArchivoException("No se encontró " + ruta.getFileName()
                    + ". Agrega el archivo y pulsa Nueva partida para reintentar.");
        }

        List<String> lineas;
        try {
            lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ArchivoException("No se pudo leer " + ruta.getFileName()
                    + ". Revisa el archivo y pulsa Nueva partida para reintentar.", e);
        }

        List<String> palabras = new ArrayList<>();
        for (String linea : lineas) {
            String palabra = linea.trim().toLowerCase();
            if (!palabra.isEmpty()) {
                palabras.add(palabra);
            }
        }

        if (palabras.isEmpty()) {
            throw new ArchivoException(ruta.getFileName()
                    + " está vacío. Agrega palabras y pulsa Nueva partida para reintentar.");
        }
        return palabras;
    }

    /** Lee el archivo y devuelve una de sus palabras al azar. */
    public String elegirPalabraAlAzar() throws ArchivoException {
        List<String> palabras = leerPalabras();
        return palabras.get(random.nextInt(palabras.size()));
    }
}
