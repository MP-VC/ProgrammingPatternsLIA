package vanier.com.programmingpatternslia.App.Controllers;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;

import java.io.IOException;

final class AuthNavigation {
    private AuthNavigation() {}

    static void open(Stage stage, String file, String titleKey) throws IOException {
        Parent root = FXMLLoader.load(AuthNavigation.class.getResource(
                "/vanier/com/programmingpatternslia/UI/" + file));
        stage.setMaximized(false);
        stage.setResizable(false);
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        stage.setScene(new Scene(root, root.prefWidth(-1), root.prefHeight(-1)));
        stage.sizeToScene();
        stage.centerOnScreen();
        stage.setTitle(GlobalLocale.getTexts().get(titleKey) + " - Confy Rence");
    }

    static void openHome(Stage stage) throws IOException {
        Parent root = FXMLLoader.load(AuthNavigation.class.getResource(
                "/vanier/com/programmingpatternslia/UI/UserHome.fxml"));
        stage.setMaximized(false);
        stage.setResizable(true);
        stage.setMinWidth(906);
        stage.setMinHeight(589);
        stage.setScene(new Scene(root));
        stage.sizeToScene();
        stage.centerOnScreen();
    }
}
