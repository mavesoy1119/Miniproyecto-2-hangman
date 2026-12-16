package org.example.hangman.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.hangman.model.ArchivoException;
import org.example.hangman.model.ArchivoHistorial;
import org.example.hangman.model.ArchivoPalabras;
import org.example.hangman.model.EstadoPartida;
import org.example.hangman.model.Partida;
import org.example.hangman.model.RegistroPartida;
import org.example.hangman.model.ResultadoJugada;

import java.util.ArrayList;
import java.util.List;

/**
 * Controlador: recibe los eventos de JavaFX (botones y teclado), le pide al modelo
 * que procese la jugada y actualiza la vista con lo que el modelo responde.
 */
public class HangmanController {

    @FXML
    private VBox raiz;

    @FXML
    private TextField txtNombre;

    @FXML
    private Button btnNuevaPartida;

    @FXML
    private VBox panelPartida;

    @FXML
    private HBox hboxCasillas;

    @FXML
    private Label lblInstruccion;

    @FXML
    private Label lblIntentos;

    @FXML
    private Label lblMensaje;

    @FXML
    private Label lblLetrasProbadas;

    @FXML
    private Button btnVerHistorial;

    private final ArchivoPalabras archivoPalabras = new ArchivoPalabras();
    private final ArchivoHistorial archivoHistorial = new ArchivoHistorial();

    /** Partida actual; null si todavía no se ha iniciado ninguna. */
    private Partida partida;

    /** Una Label por letra de la palabra secreta. */
    private final List<Label> casillas = new ArrayList<>();

    /** Evita que el resultado de una misma partida se guarde dos veces en historial.txt. */
    private boolean resultadoGuardado;

    @FXML
    public void initialize() {
        lblInstruccion.setText("Escribe tu nombre y pulsa Nueva partida.");
        lblIntentos.setText("Intentos restantes: " + Partida.MAX_ERRORES + " de " + Partida.MAX_ERRORES);
        lblMensaje.setText("");
        lblLetrasProbadas.setText("");
    }

    /**
     * Registra el manejador de teclado en la escena. Se usa un filtro (addEventFilter)
     * para atender la tecla antes que cualquier control, sin campo de texto ni botón de confirmar.
     */
    public void configurarTeclado(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_TYPED, this::onTeclaEscrita);
    }

    @FXML
    private void onNuevaPartida() {
        String errorNombre = Partida.validarNombre(txtNombre.getText());
        if (errorNombre != null) {
            mostrarError(errorNombre);
            return;
        }

        String palabra;
        try {
            palabra = archivoPalabras.elegirPalabraAlAzar();
        } catch (ArchivoException e) {
            partida = null;
            casillas.clear();
            hboxCasillas.getChildren().clear();
            lblInstruccion.setText("No se pudo iniciar la partida.");
            lblLetrasProbadas.setText("");
            mostrarError(e.getMessage());
            return;
        }

        partida = new Partida(txtNombre.getText(), palabra);
        resultadoGuardado = false;
        crearCasillas();

        // Durante la partida el nombre no se edita, así las letras no terminan en el campo de texto.
        txtNombre.setDisable(true);
        lblInstruccion.getStyleClass().removeAll("resultado-victoria", "resultado-derrota");
        lblInstruccion.setText("Pulsa una letra en el teclado");
        mostrarMensaje("La palabra tiene " + partida.getLongitud() + " letras.");
        actualizarVista();

        // Se quita el foco del botón para que la barra espaciadora no inicie otra partida por accidente.
        panelPartida.requestFocus();
    }

    /** Se ejecuta con cada tecla escrita en cualquier parte de la ventana. */
    private void onTeclaEscrita(KeyEvent evento) {
        if (partida == null || partida.estaTerminada()) {
            return; // sin partida activa la tecla sigue su camino normal (por ejemplo, al campo del nombre)
        }
        evento.consume();

        String texto = evento.getCharacter();
        ResultadoJugada resultado = partida.procesarLetra(texto);

        switch (resultado) {
            case ACIERTO -> mostrarMensaje(textoAcierto(texto));
            case FALLO -> mostrarMensaje("La letra " + texto.toUpperCase()
                    + " no está en la palabra. Pierdes un intento.");
            case REPETIDA -> mostrarMensaje("Ya probaste la letra " + texto.toUpperCase()
                    + ". No se descuentan intentos.");
            case INVALIDA -> mostrarError(textoInvalido(texto) + " No se descuentan intentos.");
            case PARTIDA_TERMINADA -> {
                return;
            }
        }

        actualizarVista();

        if (partida.estaTerminada()) {
            terminarPartida();
        }
    }

    private String textoAcierto(String texto) {
        int veces = partida.getApariciones();
        return "La letra " + texto.toUpperCase() + " aparece " + veces + (veces == 1 ? " vez." : " veces.");
    }

    private String textoInvalido(String texto) {
        if (texto.isEmpty() || Character.isISOControl(texto.charAt(0)) || texto.isBlank()) {
            return "Esa tecla no es una letra.";
        }
        return "«" + texto + "» no es válido: usa letras de la A a la Z, sin tildes.";
    }

    /** Muestra el resultado, revela la palabra y guarda una sola línea en el historial. */
    private void terminarPartida() {
        boolean gano = partida.getEstado() == EstadoPartida.VICTORIA;
        lblInstruccion.setText(gano ? "Victoria" : "Derrota");
        lblInstruccion.getStyleClass().add(gano ? "resultado-victoria" : "resultado-derrota");
        lblIntentos.setText("La palabra era: " + partida.getPalabraSecreta().toUpperCase()
                + "   ·   Errores: " + partida.getErrores());
        txtNombre.setDisable(false);

        if (!resultadoGuardado) {
            resultadoGuardado = true;
            try {
                archivoHistorial.agregarRegistro(RegistroPartida.desde(partida));
                mostrarMensaje("Resultado guardado. Pulsa Nueva partida para jugar otra vez.");
            } catch (ArchivoException e) {
                // El resultado de la partida sigue visible en lblInstruccion y en las casillas.
                mostrarError(e.getMessage() + " El resultado de la partida no se perdió de la pantalla.");
            }
        }
    }

    private void crearCasillas() {
        casillas.clear();
        hboxCasillas.getChildren().clear();
        for (int i = 0; i < partida.getLongitud(); i++) {
            Label casilla = new Label();
            casilla.getStyleClass().add("casilla");
            casillas.add(casilla);
            hboxCasillas.getChildren().add(casilla);
        }
    }

    /** Copia el estado del modelo a la vista: casillas, intentos y letras probadas. */
    private void actualizarVista() {
        for (int i = 0; i < casillas.size(); i++) {
            Label casilla = casillas.get(i);
            String letraAntes = casilla.getText();
            String letra = partida.getLetraCasilla(i);
            casilla.setText(letra);
            // Al perder, las letras que no se adivinaron se muestran en otro color.
            if (partida.getEstado() == EstadoPartida.DERROTA && (letraAntes == null || letraAntes.isEmpty())
                    && !casilla.getStyleClass().contains("casilla-revelada")) {
                casilla.getStyleClass().add("casilla-revelada");
            }
        }
        lblIntentos.setText("Intentos restantes: " + partida.getIntentosRestantes() + " de " + Partida.MAX_ERRORES);
        String probadas = partida.getLetrasProbadasTexto();
        lblLetrasProbadas.setText(probadas.isEmpty() ? "" : "Letras probadas: " + probadas);
    }

    @FXML
    private void onVerHistorial() {
        if (!archivoHistorial.existe()) {
            mostrarAlerta("Historial", "Todavía no hay partidas guardadas.");
            return;
        }

        List<RegistroPartida> registros;
        try {
            registros = archivoHistorial.leerRegistros();
        } catch (ArchivoException e) {
            mostrarAlerta("Historial", e.getMessage());
            return;
        }
        if (registros.isEmpty()) {
            mostrarAlerta("Historial", "Todavía no hay partidas guardadas.");
            return;
        }

        TableView<RegistroPartida> tabla = new TableView<>(FXCollections.observableArrayList(registros));
        tabla.getColumns().add(crearColumna("Jugador", "nombre", 120));
        tabla.getColumns().add(crearColumna("Palabra", "palabra", 120));
        tabla.getColumns().add(crearColumna("Resultado", "resultado", 90));
        tabla.getColumns().add(crearColumna("Errores", "errores", 70));
        tabla.setPrefSize(420, 260);

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Historial");
        alerta.setHeaderText("Partidas guardadas: " + registros.size());
        alerta.getDialogPane().setContent(tabla);
        alerta.initOwner(raiz.getScene().getWindow());
        alerta.showAndWait();
    }

    private TableColumn<RegistroPartida, Object> crearColumna(String titulo, String propiedad, double ancho) {
        TableColumn<RegistroPartida, Object> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(new PropertyValueFactory<>(propiedad));
        columna.setPrefWidth(ancho);
        return columna;
    }

    private void mostrarMensaje(String texto) {
        lblMensaje.getStyleClass().remove("mensaje-error");
        lblMensaje.setText(texto);
    }

    private void mostrarError(String texto) {
        if (!lblMensaje.getStyleClass().contains("mensaje-error")) {
            lblMensaje.getStyleClass().add("mensaje-error");
        }
        lblMensaje.setText(texto);
    }

    private void mostrarAlerta(String titulo, String texto) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(texto);
        alerta.initOwner(raiz.getScene().getWindow());
        alerta.showAndWait();
    }
}
