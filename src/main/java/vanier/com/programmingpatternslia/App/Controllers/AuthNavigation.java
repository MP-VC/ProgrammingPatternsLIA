package vanier.com.programmingpatternslia.App.Controllers;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;

import java.io.IOException;

/**
 * Switches the main window between the login screen, the sign-up screen, and home.
 */
final class AuthNavigation {
    private AuthNavigation() {}

    /**
     * Shows a login or sign-up screen at its own size.
     *
     * @param stage the window to reuse
     * @param file the screen file under the UI folder, such as {@code Login.fxml}
     * @param titleKey the language key used in the window title
     * @throws IOException if the screen cannot be loaded
     */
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

    /**
     * Opens the home screen at the main application size.
     *
     * @param stage the window to reuse
     * @throws IOException if the home screen cannot be loaded
     */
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
