package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import vanier.com.programmingpatternslia.App.Application.VerifyConfCredentials;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;
import vanier.com.programmingpatternslia.DataBase.Conference.ConferenceDAO;
import vanier.com.programmingpatternslia.Model.Conference;

import java.util.Locale;
import java.util.ResourceBundle;

public class ConfCreateController implements LocaleModifier {
    public Label welcomeText;
    public Button createConfButton;
    public BackButton backButton;
    @FXML
    private TextField titleTextField, dateTextField, startTimeTextField, endTimeTextField, capacityTextField, locationTextField;

    private final ChangeListener<Locale> localeListener =
            (observable, oldLocale, newLocale) -> updateLanguage();

    @FXML
    public void initialize() {
        GlobalLocale.currentLocaleProperty().addListener(
                new WeakChangeListener<>(localeListener)
        );
        updateLanguage();
    }

    @FXML
    public void createConference(ActionEvent event){
        String title = titleTextField.getText();
        String date = dateTextField.getText();
        String startTime = startTimeTextField.getText();
        String endTime = endTimeTextField.getText();
        String capacity = capacityTextField.getText();
        String location = locationTextField.getText();

        if(!VerifyConfCredentials.verifyConfDate(date) || !VerifyConfCredentials.verifyConfTime(startTime, endTime) || !VerifyConfCredentials.verifyCapacity(capacity)){
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(GlobalLocale.getTexts().get("create.invalid"));
            alert.setHeaderText(GlobalLocale.getTexts().get("create.invalidHeader"));
            alert.setContentText(GlobalLocale.getTexts().get("create.invalidHint"));
            alert.showAndWait();
        }
        else{
            Conference conf = new Conference(title, Integer.parseInt(capacity), date, startTime, endTime,  location);
            ConferenceDAO confDao = new ConferenceDAO();
            confDao.addConference(conf);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(GlobalLocale.getTexts().get("create.success"));
            alert.setHeaderText(GlobalLocale.getTexts().get("create.successHeader"));
            alert.showAndWait();
        }
    }

    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file",
                GlobalLocale.getCurrentLocale()
        );

        welcomeText.setText(bundle.getString("create.heading"));

        titleTextField.setPromptText(bundle.getString("label.title"));
        dateTextField.setPromptText(bundle.getString("label.date"));
        startTimeTextField.setPromptText(bundle.getString("create.start"));
        endTimeTextField.setPromptText(bundle.getString("create.end"));
        capacityTextField.setPromptText(bundle.getString("label.capacity"));
        locationTextField.setPromptText(bundle.getString("label.location"));

        backButton.setText(bundle.getString("button.back"));
        createConfButton.setText(bundle.getString("button.create"));
    }
}
