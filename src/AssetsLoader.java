import javafx.scene.image.Image;
import javafx.scene.media.AudioClip;

public class AssetsLoader {
    public static Image loadImage(String fileName) {
        return new Image("file:assets/" + fileName);
    }

    public static AudioClip loadSound(String fileName) {
        return new AudioClip("file:assets/" + fileName);
    }
}
