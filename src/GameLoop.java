import javafx.animation.AnimationTimer;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;

public class GameLoop extends AnimationTimer {

    private Pane root;
    private TextField input;

    public GameLoop(Pane root, TextField input) {
        this.root = root;
        this.input = input;
    }

    @Override
    public void handle(long now) {
        // Game loop logic goes here
    }
}
