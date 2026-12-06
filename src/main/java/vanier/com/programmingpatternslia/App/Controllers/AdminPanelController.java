package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;

import java.io.IOException;
import java.util.Locale;
import java.util.ResourceBundle;

public class AdminPanelController implements LocaleModifier {
    @FXML
    public Button viewReportsButton, createConfButton, manageConfButton,manageParticipantsButton,manageWaitingListButton;
    @FXML
    public Label adminpanel;
    private final ChangeListener<Locale> localeListener = (observable, oldLocale, newLocale) -> updateLanguage();

    @FXML
    private void initialize() {
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
        updateLanguage();
    }

    private void open(ActionEvent event, String file) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/vanier/com/programmingpatternslia/UI/" + file));
        ((Button) event.getSource()).getScene().setRoot(loader.load());
    }

    @FXML
    public void createConf(ActionEvent event) throws IOException {
        open(event, "ConfCreate.fxml");
    }

    @FXML
    public void manageConf(ActionEvent event) throws IOException {
        open(event, "ConfManagement.fxml");
    }

    @FXML
    public void viewReports(ActionEvent event) throws IOException {
        open(event, "Reports.fxml");
    }

    @FXML
    public void manageParticipants(ActionEvent event) throws IOException {
        open(event, "Participants.fxml");
    }

    @FXML
    public void manageWaitingList(ActionEvent event) throws IOException {
        open(event, "WaitingListAdmin.fxml");
    }

    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file",
                GlobalLocale.getCurrentLocale()
        );
        adminpanel.setText(bundle.getString("label.adminpanel"));
        createConfButton.setText(bundle.getString("button.createconferences"));
        manageConfButton.setText(bundle.getString("button.manageconferences"));
        viewReportsButton.setText(bundle.getString("button.viewreports"));
        manageParticipantsButton.setText(bundle.getString("admin.participants"));
        manageWaitingListButton.setText(bundle.getString("admin.waitlists"));
    }
}
