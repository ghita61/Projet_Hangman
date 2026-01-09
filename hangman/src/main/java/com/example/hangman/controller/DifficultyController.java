package com.example.hangman.controller;

import com.example.hangman.service.GameService;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class DifficultyController {


    private final GameService gameService = new GameService();

    @FXML
    private Button easyButton;

    @FXML
    private Button mediumButton;

    @FXML
    private Button hardButton;

    @FXML
    private void quitGame() {
        Platform.exit();
    }

    @FXML
    private void startEasyGame(ActionEvent event) {
        handleDifficultySelection("easy", easyButton);
    }

    @FXML
    private void startMediumGame(ActionEvent event) {
        handleDifficultySelection("medium", mediumButton);
    }

    @FXML
    private void startHardGame(ActionEvent event) {
        handleDifficultySelection("hard", hardButton);
    }

    private void handleDifficultySelection(String difficulty, Button button) {

        boolean easyDone = gameService.isDifficultyFinished("easy");
        boolean mediumDone = gameService.isDifficultyFinished("medium");
        boolean hardDone = gameService.isDifficultyFinished("hard");

        if (easyDone && mediumDone && hardDone) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Congratulations!");
            alert.setHeaderText("🎉 You finished all difficulties!");
            alert.setContentText("Well done! You completed the game.");
            alert.showAndWait();
            return;
        }

        if (gameService.isDifficultyFinished(difficulty)) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Difficulty Already Completed");
            alert.setHeaderText("You already finished " + capitalize(difficulty) + "!");
            alert.setContentText("Do you want to replay it from level 1?");

            ButtonType yes = new ButtonType("Yes");
            ButtonType no = new ButtonType("No");
            alert.getButtonTypes().setAll(yes, no);

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == yes) {
                gameService.resetDifficultyProgress(difficulty);
                openGame(difficulty, button);
            }
        } else {
            openGame(difficulty, button);
        }
    }

    private void openGame(String difficulty, Button button) {
        try {
            Stage stage = (Stage) button.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/game.fxml"));
            Parent root = loader.load();

            GameController gameController = loader.getController();
            gameController.setGameService(gameService);
            gameController.setDifficulty(difficulty);

            stage.setScene(new Scene(root));
            stage.setTitle("Hangman - " + capitalize(difficulty));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String capitalize(String text) {
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }
}