package com.triviagame;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;
import java.util.concurrent.*;
import java.util.Random;
import java.util.ArrayList;

/**
 * GUI class for our trivia game using the JavaFX library.
 * Manages the user interface, game flow, and interactions for our game.
 * Includes setup, gameplay, and results screens, along with features like timers, mystery boxes, and feedback popups.
 *
 * @author Nilesh, Aditi, Samuel
 * @version 1.0
 * @since 2025-05-30
 */
public class GUI extends Application {
    private Player[] players = new Player[2];
    private String topic;
    private String difficulty;
    private QuestionManager questionManager;
    private int currentPlayerIndex = 0;
    private int questionCount = 0;
    private final int QUESTIONS_PER_PLAYER = 5;
    private final int TOTAL_QUESTIONS = QUESTIONS_PER_PLAYER * 2;
    private Question currentQuestion;
    private Label timerLabel;
    private ProgressBar timerBar;
    private StackPane rootLayout;
    private VBox mainLayout;
    private ScheduledExecutorService timerExecutor;
    private int timeLeft;
    private boolean isMultiplierActive;
    private boolean isHintActive;
    private ArrayList<Integer> remainingOptionIndices;
    private Random random = new Random();
    private boolean isPopupActive;

    /**
     * Starts the JavaFX application
     * Sets up the primary stage and displays the setup screen.
     *
     * @param primaryStage the primary stage for this application
     */
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Trivia");

        rootLayout = new StackPane();
        rootLayout.setAlignment(Pos.CENTER);

        mainLayout = new VBox(25);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(30));
        mainLayout.setStyle("-fx-background-color: rgba(255, 255, 255, 0);");

        rootLayout.getChildren().add(mainLayout);

        showSetupScreen();

        Scene scene = new Scene(rootLayout, 1200, 900);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    /**
     * Displays the setup screen where players enter their names, select a trivia topic, and choose a difficulty level.
     * checks input fields
     * initializes the game before proceeding to the game screen.
     */
    private void showSetupScreen() {
        mainLayout.getChildren().clear();

        Label title = new Label("TriviaGPT!");
        title.setFont(Font.font("Roboto", FontWeight.BOLD, 36));
        title.setTextFill(Color.BLACK);
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 5, 0, 0, 2);");

        TextField player1Field = new TextField();
        player1Field.setPromptText("Player 1 Name");
        player1Field.setMaxWidth(350);
        player1Field.setStyle("-fx-background-radius: 10; -fx-padding: 12; -fx-font-size: 16px; -fx-font-family: 'Roboto'; -fx-background-color: #FFFFFF; -fx-border-color: #000000; -fx-border-radius: 10; -fx-border-width: 1;");

        TextField player2Field = new TextField();
        player2Field.setPromptText("Player 2 Name");
        player2Field.setMaxWidth(350);
        player2Field.setStyle("-fx-background-radius: 10; -fx-padding: 12; -fx-font-size: 16px; -fx-font-family: 'Roboto'; -fx-background-color: #FFFFFF; -fx-border-color: #000000; -fx-border-radius: 10; -fx-border-width: 1;");

        TextField topicField = new TextField();
        topicField.setPromptText("Trivia Topic");
        topicField.setMaxWidth(350);
        topicField.setStyle("-fx-background-radius: 10; -fx-padding: 12; -fx-font-size: 16px; -fx-font-family: 'Roboto'; -fx-background-color: #FFFFFF; -fx-border-color: #000000; -fx-border-radius: 10; -fx-border-width: 1;");

        ComboBox<String> difficultyCombo = new ComboBox<>();
        difficultyCombo.getItems().addAll("Easy", "Medium", "Hard");
        difficultyCombo.setPromptText("Select Difficulty");
        difficultyCombo.setMaxWidth(350);
        difficultyCombo.setStyle("-fx-background-radius: 10; -fx-padding: 10; -fx-font-size: 16px; -fx-font-family: 'Roboto'; -fx-background-color: #FFFFFF; -fx-border-color: #000000; -fx-border-radius: 10; -fx-border-width: 1;");

        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.BLACK);
        errorLabel.setFont(Font.font("Roboto", FontWeight.MEDIUM, 14));

        Button startButton = new Button("Start Game");
        startButton.setStyle("-fx-background-color: #000000; -fx-text-fill: #FFFFFF; -fx-font-size: 18px; -fx-padding: 12 30; -fx-background-radius: 12; -fx-font-family: 'Roboto'; -fx-font-weight: bold; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);");
        startButton.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), startButton);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
        });
        startButton.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), startButton);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
        startButton.setOnAction(e -> {
            if (player1Field.getText().isEmpty() || player2Field.getText().isEmpty() ||
                topicField.getText().isEmpty() || difficultyCombo.getValue() == null) {
                errorLabel.setText("Please complete all fields.");
                ScaleTransition st = new ScaleTransition(Duration.millis(100), errorLabel);
                st.setToX(1.1);
                st.setToY(1.1);
                st.setCycleCount(2);
                st.setAutoReverse(true);
                st.play();
                return;
            }
            players[0] = new Player(player1Field.getText());
            players[1] = new Player(player2Field.getText());
            topic = topicField.getText();
            difficulty = difficultyCombo.getValue().toLowerCase();
            questionManager = new QuestionManager(topic, difficulty);
            questionCount = 0;
            currentPlayerIndex = 0;
            isMultiplierActive = false;
            isPopupActive = false;
            showGameScreen();
        });

        mainLayout.getChildren().addAll(title, player1Field, player2Field, topicField, difficultyCombo, errorLabel, startButton);
    }

    /**
     * game screen is displayed, players take turns answering trivia questions.
     * screen includes the current player's name, scores, question text, answer options, a timer, and a mystery box button.
     */
    private void showGameScreen() {
        mainLayout.getChildren().clear();

        fetchQuestion();

        isMultiplierActive = false;
        isHintActive = false;
        isPopupActive = false;
        remainingOptionIndices = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            remainingOptionIndices.add(i);
        }

        HBox splitLayout = new HBox(20);
        splitLayout.setAlignment(Pos.CENTER);
        splitLayout.setPadding(new Insets(20));
        splitLayout.setStyle("-fx-background-color: rgba(255, 255, 255, 0);");

        VBox leftPane = new VBox(20);
        leftPane.setAlignment(Pos.CENTER);
        leftPane.setPrefWidth(600);
        leftPane.setStyle("-fx-background-color: rgba(255, 255, 255, 0.7); -fx-border-color: #000000; -fx-border-width: 1; -fx-border-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);");

        Label playerLabel = new Label(players[currentPlayerIndex].getName() + "'s Turn");
        playerLabel.setFont(Font.font("Roboto", FontWeight.BOLD, 28));
        playerLabel.setTextFill(Color.BLACK);
        playerLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);");

        Label scoreLabel = new Label(String.format("Score — %s: %d | %s: %d",
            players[0].getName(), players[0].getScore(),
            players[1].getName(), players[1].getScore()));
        scoreLabel.setFont(Font.font("Roboto", FontWeight.MEDIUM, 18));
        scoreLabel.setTextFill(Color.BLACK);

        Label questionLabel = new Label(currentQuestion.getQuestionText());
        questionLabel.setFont(Font.font("Roboto", FontWeight.MEDIUM, 20));
        questionLabel.setTextFill(Color.BLACK);
        questionLabel.setWrapText(true);
        questionLabel.setMaxWidth(550);
        questionLabel.setStyle("-fx-background-color: #F0F0F0; -fx-padding: 20; -fx-background-radius: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);");

        leftPane.getChildren().addAll(playerLabel, scoreLabel, questionLabel);

        VBox rightPane = new VBox(20);
        rightPane.setAlignment(Pos.CENTER);
        rightPane.setPrefWidth(600);
        rightPane.setStyle("-fx-background-color: rgba(255, 255, 255, 0.7); -fx-border-color: #000000; -fx-border-width: 1; -fx-border-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);");

        VBox optionsBox = new VBox(15);
        String[] options = currentQuestion.getOptions();
        for (int i : remainingOptionIndices) {
            Button optionButton = new Button(String.format("%c. %s", 'A' + i, options[i]));
            optionButton.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #000000; -fx-font-size: 16px; -fx-padding: 12 30; -fx-background-radius: 10; -fx-font-family: 'Roboto'; -fx-font-weight: bold; -fx-border-color: #000000; -fx-border-width: 1; -fx-border-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);");
            optionButton.setMaxWidth(550);
            optionButton.setOnMouseEntered(e -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(200), optionButton);
                st.setToX(1.03);
                st.setToY(1.03);
                st.play();
            });
            optionButton.setOnMouseExited(e -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(200), optionButton);
                st.setToX(1.0);
                st.setToY(1.0);
                st.play();
            });
            final String answer = String.valueOf((char) ('A' + i));
            optionButton.setOnAction(e -> {
                if (!isPopupActive) {
                    handleAnswer(answer);
                }
            });
            optionsBox.getChildren().add(optionButton);
        }
        optionsBox.setAlignment(Pos.CENTER);

        timerLabel = new Label("Time Left: 20s");
        timerLabel.setFont(Font.font("Roboto", FontWeight.MEDIUM, 16));
        timerLabel.setTextFill(Color.BLACK);

        timerBar = new ProgressBar(1.0);
        timerBar.setPrefWidth(550);
        timerBar.setStyle("-fx-accent: #000000; -fx-background-radius: 10; -fx-border-radius: 10; -fx-control-inner-background: #E5E7EB;");

        HBox bottomRow = new HBox(10);
        bottomRow.setAlignment(Pos.CENTER_RIGHT);
        bottomRow.setPadding(new Insets(0, 20, 0, 0));

        if (players[currentPlayerIndex].getMysteryBoxesUsed() < 2) {
            Button mysteryBoxButton = new Button("Mystery Box (" + (2 - players[currentPlayerIndex].getMysteryBoxesUsed()) + "/2)");
            mysteryBoxButton.setStyle("-fx-background-color: #CCCCCC; -fx-text-fill: #000000; -fx-font-size: 14px; -fx-padding: 8 20; -fx-background-radius: 8; -fx-font-family: 'Roboto'; -fx-font-weight: bold; -fx-border-color: #000000; -fx-border-width: 1; -fx-border-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);");
            mysteryBoxButton.setOnMouseEntered(e -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(200), mysteryBoxButton);
                st.setToX(1.03);
                st.setToY(1.03);
                st.play();
            });
            mysteryBoxButton.setOnMouseExited(e -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(200), mysteryBoxButton);
                st.setToX(1.0);
                st.setToY(1.0);
                st.play();
            });
            mysteryBoxButton.setOnAction(e -> {
                if (!isPopupActive) {
                    handleMysteryBox();
                }
            });
            bottomRow.getChildren().add(mysteryBoxButton);
        }

        rightPane.getChildren().addAll(optionsBox, timerLabel, timerBar, bottomRow);

        splitLayout.getChildren().addAll(leftPane, rightPane);
        mainLayout.getChildren().add(splitLayout);

        if (timerExecutor != null) {
            timerExecutor.shutdownNow();
        }
        timeLeft = 20;
        startTimer();
    }

    /**
     * Handles logic for using a mystery box during the game.
     * Mystery boxes can grant a score multiplier, a hint, or add/remove points.
     * Each player gets two mystery boxes per game.
     */
    private void handleMysteryBox() {
        if (!players[currentPlayerIndex].canUseMysteryBox()) {
            if (timerExecutor != null) {
                timerExecutor.shutdownNow();
            }
            showFeedbackPopup("❌ No Mystery Boxes left!", () -> startTimer());
            return;
        }

        players[currentPlayerIndex].useMysteryBox();
        if (timerExecutor != null) {
            timerExecutor.shutdownNow();
        }
        int effect = random.nextInt(4);

        switch (effect) {
            case 0: 
                isMultiplierActive = true;
                showFeedbackPopup("🎉 Mystery Box: x2 Score Multiplier for this question!", () -> startTimer());
                break;
            case 1: 
                if (!isHintActive) {
                    isHintActive = true;
                    showFeedbackPopup("💡 Mystery Box: Hint - " + currentQuestion.getHint(), () -> startTimer());
                } else {
                    showFeedbackPopup("⚠️ Mystery Box: Hint already used for this question!", () -> startTimer());
                }
                break;
            case 2: 
                players[currentPlayerIndex].addPoints(1);
                showFeedbackPopup("🎁 Mystery Box: +1 point!", () -> showGameScreen());
                break;
            case 3: 
                players[currentPlayerIndex].addPoints(-1);
                showFeedbackPopup("🎁 Mystery Box: -1 point!", () -> showGameScreen());
                break;
        }
    }

    /**
     * gets new trivia question from the QuestionManager file.
     * checks if it is a valid question, and then proceeds.
     */
    private void fetchQuestion() {
        currentQuestion = null;
        while (currentQuestion == null) {
            currentQuestion = questionManager.generateQuestion();
        }
    }

    /**
     * Starts a 20-second timer for the current question.
     * Updates the timer and progress bar every second.
     * when timer runs out, it will apply a penalty and will show a popup with the correct answer and explanation.
     */
    private void startTimer() {
        timerLabel.setText("Time Left: " + timeLeft + "s");
        timerBar.setProgress(timeLeft / 20.0);

        if (timerExecutor != null) {
            timerExecutor.shutdownNow();
        }
        timerExecutor = Executors.newScheduledThreadPool(1);
        timerExecutor.scheduleAtFixedRate(() -> {
            Platform.runLater(() -> {
                if (timeLeft > 0) {
                    timeLeft--;
                    timerLabel.setText("Time Left: " + timeLeft + "s");
                    timerBar.setProgress(timeLeft / 20.0);
                }
                if (timeLeft <= 0) {
                    timerExecutor.shutdown();
                    
                    if (isMultiplierActive) {
                        players[currentPlayerIndex].addPoints(-2);
                    } else {
                        players[currentPlayerIndex].decrementScore();
                    }
                    
                    showFeedbackPopup("⏰ Time's up! The correct answer was " + currentQuestion.getCorrectAnswer() +
                        ". Explanation: " + currentQuestion.getExplanation(), () -> proceedToNextQuestion());
                }
            });
        }, 0, 1, TimeUnit.SECONDS);
    }

    /**
     * shows a popup with a message and the button for "Next".
     * 
     *
     * @param message the message to display in the popup
     * @param onNext  the action to perform when the "Next" button is clicked, can be null
     */
    private void showFeedbackPopup(String message, Runnable onNext) {
        if (isPopupActive) {
            return;
        }
        isPopupActive = true;

        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");
        overlay.setPrefSize(1200, 900);
        overlay.setAlignment(Pos.CENTER);

        VBox popupPane = new VBox(8);
        popupPane.setAlignment(Pos.CENTER);
        popupPane.setPadding(new Insets(8));
        if (message.contains("Incorrect")) {
            popupPane.setMaxWidth(800);
            popupPane.setMinHeight(500);
            popupPane.setMaxHeight(500);
            popupPane.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000; -fx-border-width: 3; -fx-background-radius: 15; -fx-border-radius: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 5);");
        } else {
            popupPane.setMaxWidth(600);
            popupPane.setMinHeight(400);
            popupPane.setMaxHeight(400);
            popupPane.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000; -fx-border-width: 3; -fx-background-radius: 15; -fx-border-radius: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 5);");
        }

        Label feedbackLabel = new Label(message);
        feedbackLabel.setFont(Font.font("Roboto", FontWeight.BOLD, 16));
        feedbackLabel.setTextFill(Color.BLACK);
        feedbackLabel.setWrapText(true);
        feedbackLabel.setMaxWidth(message.contains("Incorrect") ? 700 : 500);
        feedbackLabel.setAlignment(Pos.CENTER);
        feedbackLabel.setStyle("-fx-padding: 8; -fx-text-alignment: center;");

        Button nextButton = new Button("Next");
        nextButton.setStyle("-fx-background-color: #000000; -fx-text-fill: #FFFFFF; -fx-font-size: 16px; -fx-padding: 12 30; -fx-background-radius: 10; -fx-font-family: 'Roboto'; -fx-font-weight: bold; -fx-border-color: #000000; -fx-border-width: 1; -fx-border-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);");
        nextButton.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), nextButton);
            st.setToX(1.03);
            st.setToY(1.03);
            st.play();
        });
        nextButton.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), nextButton);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
        nextButton.setOnAction(e -> {
            rootLayout.getChildren().remove(overlay);
            isPopupActive = false;
            if (onNext != null) {
                onNext.run();
            }
        });

        popupPane.getChildren().addAll(feedbackLabel, nextButton);
        overlay.getChildren().add(popupPane);
        rootLayout.getChildren().add(overlay);

        ScaleTransition st = new ScaleTransition(Duration.millis(200), popupPane);
        st.setFromX(0.8);
        st.setFromY(0.8);
        st.setToX(1.0);
        st.setToY(1.0);
        st.play();
    }

    /**
     * deals with player's answer on the current question.
     * Updates the player's score whether the question answered correctly or not and any active multiplier given from mystery box.
     * will show a popup indicating if answered correctly or incorrectly.
     *
     * @param answer the selected answer (e.g., "A", "B", "C", or "D")
     */
    private void handleAnswer(String answer) {
        if (isPopupActive) {
            return;
        }
        if (timerExecutor != null) {
            timerExecutor.shutdown();
        }

        boolean isCorrect = answer.equals(currentQuestion.getCorrectAnswer());
        if (isCorrect) {
            if (isMultiplierActive) {
                players[currentPlayerIndex].addPoints(2);
            } else {
                players[currentPlayerIndex].incrementScore();
            }
            showFeedbackPopup("✅ Correct!", () -> proceedToNextQuestion());
        } else {
            if (isMultiplierActive) {
                players[currentPlayerIndex].addPoints(-2);
            } else {
                players[currentPlayerIndex].decrementScore();
            }
            showFeedbackPopup("❌ Incorrect. The correct answer was " + currentQuestion.getCorrectAnswer() +
                ". Explanation: " + currentQuestion.getExplanation(), () -> proceedToNextQuestion());
        }
    }

    /**
     * Advances the game to the next question or ends the game if all questions have been answered.
     * Switches between players and resets certain game variables as seen below.
     */
    private void proceedToNextQuestion() {
        questionCount++;
        if (questionCount < TOTAL_QUESTIONS) {
            currentPlayerIndex = (currentPlayerIndex + 1) % 2;
            isMultiplierActive = false;
            isPopupActive = false;
            showGameScreen();
        } else {
            showResultsScreen();
        }
    }

    /**
     * Displays the results at the end of the game.
     * Shows both players scores
     * displays who won or if it is a tie
     * provides an option to play again.
     */
    private void showResultsScreen() {
        mainLayout.getChildren().clear();

        Label title = new Label("🎉 Game Over!");
        title.setFont(Font.font("Roboto", FontWeight.BOLD, 36));
        title.setTextFill(Color.BLACK);
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 5, 0, 0, 2);");

        Label score1 = new Label(players[0].getName() + "'s Score: " + players[0].getScore());
        score1.setFont(Font.font("Roboto", FontWeight.MEDIUM, 20));
        score1.setTextFill(Color.BLACK);

        Label score2 = new Label(players[1].getName() + "'s Score: " + players[1].getScore());
        score2.setFont(Font.font("Roboto", FontWeight.MEDIUM, 20));
        score2.setTextFill(Color.BLACK);

        Label winner = new Label();
        winner.setFont(Font.font("Roboto", FontWeight.BOLD, 24));
        winner.setTextFill(Color.BLACK);
        if (players[0].getScore() > players[1].getScore()) {
            winner.setText("🏆 " + players[0].getName() + " wins!");
        } else if (players[1].getScore() > players[0].getScore()) {
            winner.setText("🏆 " + players[1].getName() + " wins!");
        } else {
            winner.setText("It's a tie!");
        }

        Button playAgain = new Button("Play Again");
        playAgain.setStyle("-fx-background-color: #000000; -fx-text-fill: #FFFFFF; -fx-font-size: 18px; -fx-padding: 12 30; -fx-background-radius: 12; -fx-font-family: 'Roboto'; -fx-font-weight: bold; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);");
        playAgain.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), playAgain);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
        });
        playAgain.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), playAgain);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
        playAgain.setOnAction(e -> showSetupScreen());

        mainLayout.getChildren().addAll(title, score1, score2, winner, playAgain);
    }

    /**
     * Stops the application and shuts down the timer.
     */
    //@Override
    public void stop() {
        if (timerExecutor != null) {
            timerExecutor.shutdownNow();
        }
    }
}