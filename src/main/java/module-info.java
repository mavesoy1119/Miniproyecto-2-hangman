module org.example.hangman {
    requires javafx.controls;
    requires javafx.fxml;

    opens org.example.hangman to javafx.fxml;
    opens org.example.hangman.controller to javafx.fxml;
    exports org.example.hangman;
    exports org.example.hangman.model;
    // La tabla del historial (PropertyValueFactory) lee los getters de RegistroPartida por reflexion
    opens org.example.hangman.model to javafx.base;
}
