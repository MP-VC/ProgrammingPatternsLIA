package vanier.com.programmingpatternslia.App.Application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.DataBase.DataBaseCore;

import java.io.IOException;

public class AdminPanelApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(SignUpApplication.class.getResource("/vanier/com/programmingpatternslia/UI/AdminPanel.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Admin Panel");
        stage.setScene(scene);
        stage.setResizable(false);
        DataBaseCore.StartUp();
        stage.show();
    }
}
