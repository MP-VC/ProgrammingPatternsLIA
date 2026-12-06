package vanier.com.programmingpatternslia.App.Controllers;

import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Objects;

public class BackButton extends Button {
    public BackButton() {
        setOnAction(event -> {
            try {
                getScene().setRoot(FXMLLoader.load(Objects.requireNonNull(getClass().getResource(
                        "/vanier/com/programmingpatternslia/UI/" + getUserData()))));
            } catch (IOException ex) {
                throw new UncheckedIOException(ex);
            }
        });
    }
}
