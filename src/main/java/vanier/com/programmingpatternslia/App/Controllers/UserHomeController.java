package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;

import java.io.IOException;
import java.util.Locale;
import java.util.ResourceBundle;

public class UserHomeController implements LocaleModifier {
    @FXML
    public Button viewProf,viewWait,viewReg,viewConf;
    @FXML
    public Label dashLBL;

    private final ChangeListener<Locale> localeListener =
            (observable, oldLocale, newLocale) -> updateLanguage();

    @FXML
    public void initialize() {
        GlobalLocale.currentLocaleProperty().addListener(
                new WeakChangeListener<>(localeListener));

        updateLanguage();
    }
    private void switchScene(ActionEvent event, String file) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vanier/com/programmingpatternslia/UI/" + file));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.getScene().setRoot(loader.load());
    }
    @FXML
    public void onConferencesButtonClick(ActionEvent event) throws IOException {switchScene(event, "ConfList.fxml");}
    @FXML
    public void onRegistrationButtonClick(ActionEvent event) throws IOException {switchScene(event, "MyRegistrations.fxml");}
    @FXML
    public void onWaitListButtonClick(ActionEvent event) throws IOException {switchScene(event, "WaitingList.fxml");}
    @FXML
    public void onProfileButtonClick(ActionEvent event) throws IOException {switchScene(event, "Profile.fxml");}

    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle("vanier.com.programmingpatternslia.Internalization.file", GlobalLocale.getCurrentLocale());
        viewProf.setText(bundle.getString("button.profile"));
        viewWait.setText(bundle.getString("button.waitinglist"));
        viewReg.setText(bundle.getString("button.myregistrations"));
        viewConf.setText(bundle.getString("button.viewconferences"));
        dashLBL.setText(bundle.getString("label.dashboard"));
    }
}
