package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import vanier.com.programmingpatternslia.App.Controllers.CurrentUser.CurrentUser;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import java.util.List;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;

import java.io.IOException;
import java.util.Locale;
import java.util.ResourceBundle;

public class SideBarController implements LocaleModifier {
    @FXML
    public Button profSide, regSide, confSide, waitSide, homeSide, adminSide, signOutButton;
    @FXML
    public ComboBox<String> langCombo;

    private final ChangeListener<Locale> localeListener =
            (observable, oldLocale, newLocale) -> updateLanguage();

    @FXML
    public void initialize() {
        adminSide.setVisible(CurrentUser.isAdmin());
        adminSide.managedProperty().bind(adminSide.visibleProperty());
        langCombo.setItems(FXCollections.observableArrayList(
                GlobalLocale.getLanguages().keySet()));

        for (String language : GlobalLocale.getLanguages().keySet()) {
            if (GlobalLocale.getLanguages().get(language).getLanguage().equals(
                    GlobalLocale.getCurrentLocale().getLanguage())) {
                langCombo.setValue(language);
                break;
            }
        }

        langCombo.setOnAction(event -> {
            if (langCombo.getValue() != null) {
                GlobalLocale.setCurrentLocale(
                        GlobalLocale.getLanguages().get(langCombo.getValue()));
            }
        });

        GlobalLocale.currentLocaleProperty().addListener(
                new WeakChangeListener<>(localeListener));

        updateLanguage();
    }

    private void switchScene(ActionEvent event, String file) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/vanier/com/programmingpatternslia/UI/" + file
        ));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.getScene().setRoot(loader.load());
    }

    @FXML
    public void onHomeButtonClick(ActionEvent event) throws IOException {
        switchScene(event, "UserHome.fxml");
    }

    @FXML
    public void onConferencesButtonClick(ActionEvent event) throws IOException {
        switchScene(event, "ConfList.fxml");
    }

    @FXML
    public void onRegistrationButtonClick(ActionEvent event) throws IOException {
        switchScene(event, "MyRegistrations.fxml");
    }

    @FXML
    public void onWaitListButtonClick(ActionEvent event) throws IOException {
        switchScene(event, "WaitingList.fxml");
    }

    @FXML
    public void onProfileButtonClick(ActionEvent event) throws IOException {
        switchScene(event, "Profile.fxml");
    }

    @FXML
    public void onAdminButtonClick(ActionEvent event) throws IOException {
        if (CurrentUser.isAdmin()) switchScene(event, "AdminPanel.fxml");
    }

    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file",
                GlobalLocale.getCurrentLocale());

        signOutButton.setText(bundle.getString("button.signout"));
        adminSide.setText(bundle.getString("button.admin"));
        profSide.setText(bundle.getString("button.profile"));
        regSide.setText(bundle.getString("button.myregistrations"));
        confSide.setText(bundle.getString("button.conferences"));
        waitSide.setText(bundle.getString("button.waitinglist"));
        homeSide.setText(bundle.getString("button.home"));
    }
    @FXML
    private void signOut() throws IOException {
        Stage main = (Stage) signOutButton.getScene().getWindow();
        while (main.getOwner() instanceof Stage owner) main = owner;
        AuthNavigation.open(main, "Login.fxml", "button.login");
        CurrentUser.setCurrentUser(null);
        CurrentUser.setEmail(null);
        for (Window window : List.copyOf(Window.getWindows())) {
            if (window != main && window instanceof Stage) window.hide();
        }
    }
}