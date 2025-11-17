import javafx.scene.layout.Pane;
import javafx.scene.text.Text;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Iterator;

public class WordManager {
    private final Pane root;
    private final ArrayList<FallingWord> words = new ArrayList<>();
    private int tick = 0;

    public WordManager(Pane root) {
        this.root = root;
        spawnWord();
    }

    public void update() {
        tick++;
        if (tick % 60 == 0) spawnWord();

        Iterator<FallingWord> it = words.iterator();
        while (it.hasNext()) {
            FallingWord word = it.next();
            word.fall();
            if (word.outOfScreen()) {
                root.getChildren().remove(word.text);
                it.remove();
            }
        }
    }

    public void handleKey(String input, StatsManager stats) {
        for (FallingWord word : words) {
            if (word.match(input)) {
                root.getChildren().remove(word.text);
                words.remove(word);
                stats.incrementWPM();
                return;
            }
        }
        stats.incrementMistakes();
    }

    private void spawnWord() {
        FallingWord word = new FallingWord("star", Math.random() * 700);
        root.getChildren().add(word.text);
        words.add(word);
    }

    static class FallingWord {
        String content;
        Text text;
        double y = 0;

        FallingWord(String word, double x) {
            this.content = word;
            this.text = new Text(x, y, word);
            this.text.setFill(Color.WHITE);
            this.text.setStyle("-fx-font-size: 24px;");
        }

        void fall() {
            y += 2;
            text.setY(y);
        }

        boolean match(String input) {
            return content.equals(input.trim());
        }

        boolean outOfScreen() {
            return y > 600;
        }
    }
}