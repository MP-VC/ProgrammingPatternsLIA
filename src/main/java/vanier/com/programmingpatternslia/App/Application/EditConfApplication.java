package vanier.com.programmingpatternslia.App.Application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.DataBase.DataBaseCore;

import java.io.IOException;

public class EditConfApplication extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws IOException {
        // Use the absolute path starting with '/' to locate the FXML file
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(
                "/vanier/com/programmingpatternslia/UI/EditConf.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Edit Conference");
        stage.setScene(scene);
        stage.setResizable(false);
        DataBaseCore.StartUp();
        stage.show();
    }
}
