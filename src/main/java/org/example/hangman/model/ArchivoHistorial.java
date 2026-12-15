package org.example.hangman.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Guarda y lee historial.txt.
 *
 * Para conservar los registros anteriores se abre el archivo en modo APPEND:
 * la nueva línea se escribe al final y nunca se reescribe lo que ya existe.
 * CREATE hace que el archivo se cree la primera vez.
 */
public class ArchivoHistorial {

    private final Path ruta;

    public ArchivoHistorial() {
        this(Paths.get("historial.txt"));
    }

    public ArchivoHistorial(Path ruta) {
        this.ruta = ruta;
    }

    /** Agrega una sola línea al final del archivo. */
    public void agregarRegistro(RegistroPartida registro) throws ArchivoException {
        String linea = registro.aLinea() + System.lineSeparator();
        try {
            Files.writeString(ruta, linea, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new ArchivoException("No se pudo guardar el resultado en "
                    + ruta.getFileName() + ".", e);
        }
    }

    /** Indica si ya hay un historial guardado. */
    public boolean existe() {
        return Files.exists(ruta);
    }

    /**
     * Lee todos los registros válidos del archivo, en el orden en que se guardaron.
     * Las líneas en blanco o con formato incorrecto se omiten.
     */
    public List<RegistroPartida> leerRegistros() throws ArchivoException {
        List<String> lineas;
        try {
            lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ArchivoException("No se pudo leer " + ruta.getFileName() + ".", e);
        }

        List<RegistroPartida> registros = new ArrayList<>();
        for (String linea : lineas) {
            if (linea.isBlank()) {
                continue;
            }
            RegistroPartida registro = RegistroPartida.desdeLinea(linea);
            if (registro != null) {
                registros.add(registro);
            }
        }
        return registros;
    }
}
