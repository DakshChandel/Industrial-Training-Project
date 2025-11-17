import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.*;

public class Main extends Application {

    private final List<WordObject> fallingWords = new ArrayList<>();
    private final Random random = new Random();
    private long lastSpawn = 0;
    private final String[] wordPoolEasy = {"cat", "dog", "sun", "sky", "run", "bug", "hat", "pen", "key", "box"};
    private final String[] wordPoolMedium = {"apple", "banana", "galaxy", "planet", "rocket", "coding", "pirate", "jungle", "yellow", "violet"};
    private final String[] wordPoolHard = {"asteroid", "satellite", "hypertext", "telepathy", "vortexing", "algorithm", "technology", "transcend", "machinery", "synthesis"};
    private StringBuilder inputBuffer = new StringBuilder();
    private ImageView shipView;
    private boolean gameOver = false;
    private Text inputDisplay;
    private long gameStartTime;
    private int totalTypedChars = 0;
    private int correctChars = 0;
    private int incorrectChars = 0;
    private int correctWords = 0;
    private int totalAttempts = 0;
    private int missedWords = 0;
    private int longestWordLength = 0;
    private String longestWord = "";
    private double fastestTime = Double.MAX_VALUE;
    private String fastestWord = "";
    private long wordStartTime = 0;
    private Label gameOverStats;
    private AnimationTimer timer;
    private Pane root;
    private int waveCount = 0;
    private int wordsThisWave = 0;
    private boolean waveBreak = false;
    private long waveBreakStartTime = 0;
    private Label waveLabel;

    private double fallingSpeed = 0.8;
    private final List<ImageView> stars = new ArrayList<>();

    @Override
    public void start(Stage primaryStage) {
        root = new Pane();

        Image bg = new Image("file:assets/space_bg.png");
        ImageView bgView = new ImageView(bg);
        bgView.setFitWidth(800);
        bgView.setFitHeight(600);
        root.getChildren().add(bgView);

        for (int i = 0; i < 30; i++) {
            ImageView star = new ImageView(new Image("file:assets/star.png"));
            star.setLayoutX(random.nextInt(800));
            star.setLayoutY(random.nextInt(600));
            star.setFitWidth(2);
            star.setFitHeight(2);
            stars.add(star);
            root.getChildren().add(star);
        }

        Image shipImage = new Image("file:assets/spaceship.png");
        shipView = new ImageView(shipImage);
        shipView.setFitWidth(80);
        shipView.setFitHeight(80);
        shipView.setLayoutX(360);
        shipView.setLayoutY(500);
        root.getChildren().add(shipView);

        inputDisplay = new Text();
        inputDisplay.setFont(Font.font("Courier New", FontWeight.BOLD, FontPosture.REGULAR, 22));
        inputDisplay.setFill(Color.LIME);
        inputDisplay.setLayoutX(370);
        inputDisplay.setLayoutY(495);
        root.getChildren().add(inputDisplay);

        gameOverStats = new Label();
        gameOverStats.setTextFill(Color.YELLOW);
        gameOverStats.setFont(Font.font("OCR A Extended", FontWeight.BOLD, 20));
        gameOverStats.setLayoutX(120);
        gameOverStats.setLayoutY(100);
        gameOverStats.setVisible(false);
        root.getChildren().add(gameOverStats);

        waveLabel = new Label();
        waveLabel.setTextFill(Color.AQUA);
        waveLabel.setFont(Font.font("OCR A Extended", FontWeight.BOLD, 26));
        waveLabel.setLayoutX(250);
        waveLabel.setLayoutY(20);
        waveLabel.setVisible(false);
        root.getChildren().add(waveLabel);

        gameStartTime = System.currentTimeMillis();
        wordStartTime = System.currentTimeMillis();
        startNewWave();

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (gameOver) return;

                for (ImageView star : stars) {
                    star.setLayoutY(star.getLayoutY() + 0.2);
                    if (star.getLayoutY() > 600) star.setLayoutY(0);
                }

                if (waveBreak) {
                    if (System.currentTimeMillis() - waveBreakStartTime > 3000) {
                        waveLabel.setVisible(false);
                        waveBreak = false;
                        startNewWave();
                    }
                    return;
                }

                if (wordsThisWave < 15 && now - lastSpawn > 1_000_000_000) {
                    String[] currentPool = waveCount < 2 ? wordPoolEasy : waveCount < 4 ? wordPoolMedium : wordPoolHard;
                    String randomWord = currentPool[random.nextInt(currentPool.length)];

                    if (randomWord.length() > longestWordLength) {
                        longestWordLength = randomWord.length();
                        longestWord = randomWord;
                    }

                    Image asteroidImage = new Image("file:assets/asteroid.png");
                    ImageView asteroidView = new ImageView(asteroidImage);
                    asteroidView.setFitWidth(100);
                    asteroidView.setFitHeight(40);
                    asteroidView.setLayoutX(random.nextInt(700));
                    asteroidView.setLayoutY(0);

                    Text wordText = new Text(randomWord);
                    wordText.setFont(Font.font("Consolas", FontWeight.EXTRA_BOLD, 18));
                    wordText.setFill(Color.ORANGE);
                    wordText.setLayoutX(asteroidView.getLayoutX() + 15);
                    wordText.setLayoutY(asteroidView.getLayoutY() + 25);

                    boolean isTargetingShip = random.nextBoolean();
                    WordObject wordObj = new WordObject(wordText, asteroidView, isTargetingShip);
                    fallingWords.add(wordObj);

                    root.getChildren().addAll(asteroidView, wordText);
                    wordsThisWave++;
                    lastSpawn = now;
                }

                Iterator<WordObject> iterator = fallingWords.iterator();
                while (iterator.hasNext()) {
                    WordObject wordObj = iterator.next();
                    wordObj.asteroid.setLayoutY(wordObj.asteroid.getLayoutY() + fallingSpeed);
                    wordObj.text.setLayoutY(wordObj.asteroid.getLayoutY() + 25);
                    wordObj.text.setLayoutX(wordObj.asteroid.getLayoutX() + 15);

                    if (wordObj.asteroid.getLayoutY() > 600) {
                        missedWords++;
                        root.getChildren().removeAll(wordObj.asteroid, wordObj.text);
                        iterator.remove();
                        continue;
                    }

                    if (wordObj.isTargetingShip && wordObj.asteroid.getBoundsInParent().intersects(shipView.getBoundsInParent())) {
                        gameOver = true;
                        this.stop();
                        showGameOverStats();
                        return;
                    }
                }

                if (wordsThisWave == 15 && fallingWords.isEmpty()) {
                    waveBreak = true;
                    waveBreakStartTime = System.currentTimeMillis();
                    waveLabel.setText("Next wave approaching...");
                    waveLabel.setVisible(true);
                }
            }
        };
        timer.start();

        Scene scene = new Scene(root, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Typing Speed Game - Retro Mode");
        primaryStage.show();

        scene.setOnKeyTyped(event -> {
            if (gameOver || waveBreak) return;
            String character = event.getCharacter();
            if (character.equals("\b") && inputBuffer.length() > 0) {
                inputBuffer.setLength(inputBuffer.length() - 1);
                incorrectChars++;
            } else if (character.matches("[a-zA-Z]")) {
                inputBuffer.append(character.toLowerCase());
                totalTypedChars++;
                correctChars++;
            }
            inputDisplay.setText(inputBuffer.toString());
            updateShipTilt();

            Iterator<WordObject> iterator = fallingWords.iterator();
            while (iterator.hasNext()) {
                WordObject wordObj = iterator.next();
                if (wordObj.text.getText().equalsIgnoreCase(inputBuffer.toString())) {
                    correctWords++;
                    totalAttempts++;
                    double duration = (System.currentTimeMillis() - wordStartTime) / 1000.0;
                    if (duration < fastestTime) {
                        fastestTime = duration;
                        fastestWord = wordObj.text.getText();
                    }
                    root.getChildren().removeAll(wordObj.asteroid, wordObj.text);
                    iterator.remove();
                    inputBuffer.setLength(0);
                    inputDisplay.setText("");
                    shipView.setRotate(0);
                    wordStartTime = System.currentTimeMillis();
                    return;
                }
            }

            if (fallingWords.stream().noneMatch(w -> w.text.getText().startsWith(inputBuffer.toString()))) {
                totalAttempts++;
                incorrectChars++;
                inputBuffer.setLength(0);
                inputDisplay.setText("");
                shipView.setRotate(0);
            }
        });

        scene.setOnKeyPressed(e -> {
            if (gameOver && e.getCode().toString().equals("SPACE")) {
                restartGame();
            }
        });
    }

    private void startNewWave() {
        waveCount++;
        wordsThisWave = 0;
        fallingSpeed = 0.8 + (waveCount * 0.4);
    }

    private void showGameOverStats() {
        long timePlayed = (System.currentTimeMillis() - gameStartTime) / 1000;
        double minutes = timePlayed / 60.0;
        double wpm = (correctWords / minutes);
        double netWPM = (correctChars / 5.0) / minutes;
        double accuracy = totalTypedChars > 0 ? (correctChars * 100.0 / totalTypedChars) : 0;

        String stats = String.format(
                "GAME OVER\n-----------\nTime: %d sec\nFinal Score: %d\nAvg WPM: %.2f\nNet WPM: %.2f\nAccuracy: %.2f%%\nAsteroids Destroyed: %d\nMistakes: %d\nWords Missed: %d\nLongest Word: %s (%d)\nFastest Word: %s (%.2f sec)\nWave: %d\n\nPress SPACE to restart",
                timePlayed, correctWords * 10, wpm, netWPM, accuracy, correctWords, incorrectChars, missedWords,
                longestWord, longestWordLength, fastestWord, fastestTime, waveCount);

        gameOverStats.setText(stats);
        gameOverStats.setVisible(true);
    }

    private void restartGame() {
        fallingWords.clear();
        root.getChildren().removeIf(node -> node instanceof ImageView && node != shipView && !stars.contains(node) && node != root.getChildren().get(0));
        root.getChildren().removeIf(node -> node instanceof Text && node != inputDisplay);
        inputBuffer.setLength(0);
        inputDisplay.setText("");
        shipView.setRotate(0);
        gameOverStats.setVisible(false);
        waveLabel.setVisible(false);

        totalTypedChars = 0;
        correctChars = 0;
        incorrectChars = 0;
        correctWords = 0;
        totalAttempts = 0;
        missedWords = 0;
        waveCount = 0;
        longestWordLength = 0;
        longestWord = "";
        fastestTime = Double.MAX_VALUE;
        fastestWord = "";
        gameStartTime = System.currentTimeMillis();
        wordStartTime = System.currentTimeMillis();
        gameOver = false;
        timer.start();
        startNewWave();
    }

    private void updateShipTilt() {
        if (inputBuffer.length() == 0) {
            shipView.setRotate(0);
            return;
        }

        for (WordObject wordObj : fallingWords) {
            if (wordObj.text.getText().startsWith(inputBuffer.toString())) {
                double wordX = wordObj.text.getLayoutX();
                double shipCenterX = shipView.getLayoutX() + shipView.getFitWidth() / 2;
                double dx = wordX - shipCenterX;
                double tilt = Math.max(-25, Math.min(25, dx / 10));
                shipView.setRotate(tilt);
                return;
            }
        }
        shipView.setRotate(0);
    }

    public static void main(String[] args) {
        launch(args);
    }

    static class WordObject {
        Text text;
        ImageView asteroid;
        boolean isTargetingShip;

        WordObject(Text text, ImageView asteroid, boolean isTargetingShip) {
            this.text = text;
            this.asteroid = asteroid;
            this.isTargetingShip = isTargetingShip;
        }
    }
}