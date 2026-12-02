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

public class ReportsController implements LocaleModifier {
    @FXML
    public Button confOccupancyButton,participantRegistrationButton,waitingListButton,confParticipantButton,confOverviewButton,unregisteredConfButton;
    @FXML
    public Label adminRepLBL;
    private final ChangeListener<Locale> localeListener = (observable, oldLocale, newLocale) -> updateLanguage();
    @FXML
    public void initialize() {
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
        updateLanguage();
    }

    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file",
                GlobalLocale.getCurrentLocale()
        );
        confOccupancyButton.setText(bundle.getString("button.conferenceoccupancy"));
        participantRegistrationButton.setText(bundle.getString("button.participantregistration"));
        waitingListButton.setText(bundle.getString("button.waitinglist"));
        confParticipantButton.setText(bundle.getString("button.conferenceparticipant"));
        confOverviewButton.setText(bundle.getString("button.conferenceoverview"));
        unregisteredConfButton.setText(bundle.getString("button.unregisteredconference"));
        adminRepLBL.setText(bundle.getString("label.adminreport"));
    }

    //todo need to link to correct fxml
    @FXML
    private void openConfOverview(ActionEvent actionEvent) throws IOException{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vanier/com/programmingpatternslia/UI/ConfCreate.fxml"));
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.getScene().setRoot(loader.load());
    }
    @FXML
    private void openConfParticipant(ActionEvent actionEvent) throws IOException{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vanier/com/programmingpatternslia/UI/ConfCreate.fxml"));
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.getScene().setRoot(loader.load());
    }
    @FXML
    private void openWaitingList(ActionEvent actionEvent) throws IOException{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vanier/com/programmingpatternslia/UI/WaitingList.fxml"));
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.getScene().setRoot(loader.load());
    }
    @FXML
    private void openParticipantRegis(ActionEvent actionEvent) throws IOException{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vanier/com/programmingpatternslia/UI/ConfCreate.fxml"));
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.getScene().setRoot(loader.load());
    }
    @FXML
    private void openConfOcc(ActionEvent actionEvent) throws IOException{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vanier/com/programmingpatternslia/UI/ConfCreate.fxml"));
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.getScene().setRoot(loader.load());
    }
    @FXML
    private void openUnregConf(ActionEvent actionEvent) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vanier/com/programmingpatternslia/UI/ConfCreate.fxml"));
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.getScene().setRoot(loader.load());
    }
}
