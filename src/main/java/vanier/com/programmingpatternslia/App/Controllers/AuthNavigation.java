package vanier.com.programmingpatternslia.App.Controllers;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;

import java.io.IOException;

final class AuthNavigation {
    private AuthNavigation() {}

    static void open(Stage stage, String file, String titleKey) throws IOException {
        Parent root = FXMLLoader.load(AuthNavigation.class.getResource(
                "/vanier/com/programmingpatternslia/UI/" + file));
        stage.setMaximized(false);
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        stage.setResizable(false);
        stage.getScene().setRoot(root);
        stage.setTitle(GlobalLocale.getTexts().get(titleKey) + " - Confy Rence");
        stage.sizeToScene();
    }
}
