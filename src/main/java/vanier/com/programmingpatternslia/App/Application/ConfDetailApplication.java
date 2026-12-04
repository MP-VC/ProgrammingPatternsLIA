package vanier.com.programmingpatternslia.App.Application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Opens the conference detail screen on its own.
 * The conference list normally opens that screen itself and passes the selected conference.
 */
public class ConfDetailApplication extends Application {
    /**
     * Shows the conference detail window.
     *
     * @param stage the window supplied by JavaFX
     * @throws IOException if the detail screen cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(ConfDetailApplication.class.getResource("/vanier/com/programmingpatternslia/UI/ConfDetail.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }
}
