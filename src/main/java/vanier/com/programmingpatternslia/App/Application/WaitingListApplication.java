package vanier.com.programmingpatternslia.App.Application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.DataBase.DataBaseCore;

import java.io.IOException;

public class WaitingListApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(WaitingListApplication.class.getResource("/vanier/com/programmingpatternslia/UI/WaitingList.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Waiting List");
        stage.setScene(scene);
        stage.setResizable(false);
        DataBaseCore.StartUp();
        stage.show();
    }
}
