package org.example.hangman;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.hangman.controller.HangmanController;

import java.io.IOException;

public class HangmanApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HangmanApplication.class.getResource("hangman-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());

        // El teclado se escucha en toda la escena, así no hace falta escribir en un campo.
        HangmanController controlador = fxmlLoader.getController();
        controlador.configurarTeclado(scene);

        stage.setTitle("Hangman · El ahorcado");
        stage.setScene(scene);
        stage.show();
    }
}
