module com.example.hangman {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.zaxxer.hikari;
    requires java.sql;
    requires javafx.graphics;


    opens com.example.hangman to javafx.fxml;
    opens com.example.hangman.controller to javafx.fxml;
    exports com.example.hangman;
}