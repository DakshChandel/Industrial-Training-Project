import javafx.scene.layout.Pane;
import javafx.scene.text.Text;
import javafx.scene.paint.Color;

public class StatsManager {
    private final Text wpmText;
    private final Text mistakesText;
    private int wpm = 0;
    private int mistakes = 0;

    public StatsManager(Pane root) {
        wpmText = new Text(10, 20, "WPM: 0");
        mistakesText = new Text(10, 40, "Mistakes: 0");

        wpmText.setFill(Color.YELLOW);
        mistakesText.setFill(Color.RED);
        wpmText.setStyle("-fx-font-size: 16px;");
        mistakesText.setStyle("-fx-font-size: 16px;");

        root.getChildren().addAll(wpmText, mistakesText);
    }

    public void incrementWPM() {
        wpm++;
        wpmText.setText("WPM: " + wpm);
    }

    public void incrementMistakes() {
        mistakes++;
        mistakesText.setText("Mistakes: " + mistakes);
    }
}
