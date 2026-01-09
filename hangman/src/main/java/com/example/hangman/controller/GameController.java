package com.example.hangman.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import com.example.hangman.model.Word;
import com.example.hangman.service.GameService;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class GameController {

    @FXML
    private Label wordLabel;

    @FXML
    private Label messageLabel;

    @FXML
    private Label coinsLabel;

    @FXML
    private GridPane lettersGrid;

    @FXML
    private Canvas hangmanCanvas;

    @FXML
    private Label categoryLabel;

    @FXML
    private Label levelLabel;

    @FXML
    private Label difficultyLabel;


    private Word currentWord;
    private String difficulty;

    private GraphicsContext gc;

    private GameService gameService;

    public void setGameService(GameService gameService) {
        this.gameService = gameService;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
        startNewGame(difficulty);
    }

    public void startNewGame(String difficulty) {
        this.difficulty = difficulty;
        currentWord = gameService.startGame(difficulty);

        if (currentWord == null) {
            handleDifficultyCompletion();
            return;
        }

        updateWordLabel();
        createAlphabetButtons();
        drawHangmanBase();
        difficultyLabel.setText("Difficulty: " +
                difficulty.substring(0, 1).toUpperCase() + difficulty.substring(1).toLowerCase());
        coinsLabel.setText("💰 Coins: " + gameService.getCoins());
        messageLabel.setText("");
        if (difficulty.equalsIgnoreCase("hard")) {
            categoryLabel.setText("Category:???");
        } else {
            categoryLabel.setText("Category: " + currentWord.getCategory());
        }
        levelLabel.setText("Level " + gameService.getCurrentLevel());
    }

    private void updateWordLabel() {
        char[] hidden = currentWord.getHiddenWord();
        String spaced = String.valueOf(hidden)
                .replace("", " ")
                .trim();
        wordLabel.setText(spaced);
    }

    private void createAlphabetButtons() {
        lettersGrid.getChildren().clear();
        int col = 0, row = 0;

        for (char letter = 'A'; letter <= 'Z'; letter++) {
            Button btn = new Button(String.valueOf(letter));
            btn.setOnAction(e -> handleLetterClick(btn));
            lettersGrid.add(btn, col, row);

            col++;
            if (col == 7) {
                col = 0;
                row++;
            }
        }
        lettersGrid.setDisable(false);
    }

    private void drawHangmanBase() {
        gc = hangmanCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, hangmanCanvas.getWidth(), hangmanCanvas.getHeight());

        // base
        gc.strokeLine(20, 280, 180, 280);
        // pole
        gc.strokeLine(50, 280, 50, 20);
        // top bar
        gc.strokeLine(50, 20, 130, 20);
        // rope
        gc.strokeLine(130, 20, 130, 50);
    }

    private void handleLetterClick(Button btn) {
        char letter = btn.getText().charAt(0);
        btn.setDisable(true);

        boolean correct = gameService.guessLetter(letter);
        updateWordLabel();
        drawHangman();

        if (gameService.isWordCompleted()) {
            gameService.levelCompleted();
            gameService.rewardPlayer();
            coinsLabel.setText("💰 Coins: " + gameService.getCoins());
            gameService.checkAndMarkDifficultyCompleted(difficulty);

            if (!gameService.hasMoreWordsInDifficulty(difficulty)) {
                handleDifficultyCompletion();
                return;
            }
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("🏆 Level Complete!");
            alert.setHeaderText("🎉 Victory!");
            alert.setContentText(
                    "Great job! You guessed the word.\n\n" +
                            "What would you like to do next?"
            );

            ButtonType nextLevel = new ButtonType("➡ Next Level");
            ButtonType goHome = new ButtonType("🏠 Home");

            alert.getButtonTypes().setAll(nextLevel, goHome);

            styleAlert(alert);
            Optional<ButtonType> result = alert.showAndWait();

            if (result.isPresent() && result.get() == nextLevel) {
                gameService.nextLevel();
                levelLabel.setText("Level " + gameService.getCurrentLevel());
                startNewGame(this.difficulty);
            } else {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/DifficultySelection.fxml"));
                    Parent root = loader.load();
                    Stage stage = (Stage) wordLabel.getScene().getWindow();
                    stage.setScene(new Scene(root));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } else if (gameService.isGameOver()) {
            lettersGrid.setDisable(true);

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("💀 Game Over");
            alert.setHeaderText("You were defeated!");
            alert.setContentText(
                    "The word was:\n\n" +
                            "👉 " + currentWord.getValue() + "\n\n" +
                            "Want to give it another try?"
            );

            ButtonType tryAgain = new ButtonType("🔄 Try Again");
            ButtonType home = new ButtonType("🏠 Home");

            alert.getButtonTypes().setAll(tryAgain, home);

            styleAlert(alert);
            Optional<ButtonType> result = alert.showAndWait();

            if (result.isPresent() && result.get() == tryAgain) {
                startNewGame(this.difficulty);
            } else {
                try {
                    FXMLLoader loader = new FXMLLoader(
                            getClass().getResource("/views/DifficultySelection.fxml"));
                    Parent root = loader.load();
                    Stage stage = (Stage) wordLabel.getScene().getWindow();
                    stage.setScene(new Scene(root));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void handleDifficultyCompletion() {

        boolean easyDone = gameService.isDifficultyFinished("easy");
        boolean mediumDone = gameService.isDifficultyFinished("medium");
        boolean hardDone = gameService.isDifficultyFinished("hard");

        boolean allDone = easyDone && mediumDone && hardDone;

        if (allDone) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("👑 Champion!");
            alert.setHeaderText("🎉 You finished ALL difficulties!");
            alert.setContentText(
                    "Amazing work!\n\n" +
                            "You have officially beaten the game.\n" +
                            "Thanks for playing ❤️"
            );
            styleAlert(alert);
            alert.showAndWait();

            goBackHome();
            return;
        }

        String nextDifficulty = switch (difficulty.toLowerCase()) {
            case "easy" -> "medium";
            case "medium" -> "hard";
            default -> null;
        };

        if (nextDifficulty != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("⭐ Difficulty Complete!");
            alert.setHeaderText("You mastered " + difficulty.toUpperCase() + "!");
            alert.setContentText(
                    "All levels cleared 🎯\n\n" +
                            "Ready to face the next challenge?"
            );

            ButtonType next = new ButtonType("🔥 Next Difficulty");
            ButtonType home = new ButtonType("🏠 Home");

            alert.getButtonTypes().setAll(next, home);

            styleAlert(alert);
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == next) {
                startNewGame(nextDifficulty);
            } else {
                goBackHome();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("🏁 Journey Complete");
            alert.setHeaderText("You finished " + difficulty + "!");
            alert.setContentText(
                    "There are no more difficulties left.\n\n" +
                            "You did great 👏"
            );
            styleAlert(alert);
            alert.showAndWait();

            goBackHome();
        }
    }
    private void goBackHome() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/DifficultySelection.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) wordLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void drawHangman() {
        int attemptsLeft = gameService.getAttemptsLeft();
        int wrongGuesses = 6 - attemptsLeft;

        switch (wrongGuesses) {
            case 1 -> gc.strokeOval(120, 50, 20, 20);          // head
            case 2 -> gc.strokeLine(130, 70, 130, 130);        // body
            case 3 -> gc.strokeLine(130, 80, 110, 100);        // left arm
            case 4 -> gc.strokeLine(130, 80, 150, 100);        // right arm
            case 5 -> gc.strokeLine(130, 130, 110, 160);       // left leg
            case 6 -> gc.strokeLine(130, 130, 150, 160);       // right leg
        }
    }
    private void checkWinAfterUpdate() {
        if (!gameService.isWordCompleted()) return;

        gameService.levelCompleted();
        gameService.rewardPlayer();
        coinsLabel.setText("💰 Coins: " + gameService.getCoins());

        if (!gameService.hasMoreWordsInDifficulty(difficulty)) {
            handleDifficultyCompletion();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Level Completed!");
        alert.setHeaderText("🎉 You WON! Not that fair but it's okay. Everyone needs a little help");
        alert.setContentText("Do you want to move on to the next level or go back to home?");

        ButtonType nextLevel = new ButtonType("Next Level");
        ButtonType goHome = new ButtonType("Home");

        alert.getButtonTypes().setAll(nextLevel, goHome);

        styleAlert(alert);
        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == nextLevel) {
            gameService.nextLevel();
            levelLabel.setText("Level " + gameService.getCurrentLevel());
            startNewGame(difficulty);
        } else {
            goBackHome();
        }
    }

    @FXML
    private void handleHint() {
        boolean used = gameService.useHint(currentWord);

        if (!used) {
            messageLabel.setText("❌ Not enough coins!");
            return;
        }

        updateWordLabel();
        coinsLabel.setText("💰 Coins: " + gameService.getCoins());

        checkWinAfterUpdate();
    }
    @FXML
    private void goHome() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/DifficultySelection.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) wordLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private void styleAlert(Alert alert) {
        alert.getDialogPane().setStyle(
                "-fx-background-color: #1e1e2f;" +
                        "-fx-font-family: 'Segoe UI';"
        );

        alert.getDialogPane().lookup(".header-panel").setStyle(
                "-fx-background-color: linear-gradient(to right, #ff512f, #dd2476);" +
                        "-fx-padding: 15;"
        );

        alert.getDialogPane().lookup(".header-panel .label").setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;"
        );

        alert.getDialogPane().lookup(".content.label").setStyle(
                "-fx-text-fill: #dddddd;" +
                        "-fx-font-size: 14px;" +
                        "-fx-padding: 10 0 10 0;"
        );

        alert.getDialogPane().lookupAll(".button").forEach(btn ->
                btn.setStyle(
                        "-fx-background-color: #ff512f;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 20;" +
                                "-fx-padding: 8 18;"
                )
        );
    }

}
