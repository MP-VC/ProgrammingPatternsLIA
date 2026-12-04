package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.App.Application.ConfCreateApplication;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;
import vanier.com.programmingpatternslia.DataBase.Conference.ConferenceDAO;
import vanier.com.programmingpatternslia.Model.Conference;

import java.io.IOException;
import java.util.Locale;
import java.util.ResourceBundle;

public class ConfDetailController implements LocaleModifier {
    @FXML
    public TextField titlefield,datefield,startfield,endfield,capacityfield,regisfield;
    @FXML
    public TextArea descriptionArea;
    @FXML
    public Button registerButton,backButton;
    @FXML
    public Label confTitleLabel, confDateLabel, confStartTimeLabel, confEndTimeLabel, confCapacityLabel, confRegisteredLabel, arrowLabel,confDescriptionLabel;

    private final ChangeListener<Locale> localeListener =
            (observable, oldLocale, newLocale) -> updateLanguage();

    private int selectedId = 0;
    @FXML
    public void initialize() {
        GlobalLocale.currentLocaleProperty().addListener(
                new WeakChangeListener<>(localeListener));

        updateLanguage();
    }

    @FXML
    public void registerForConference(ActionEvent event){

    }

    @FXML
    public void backToConferences(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(ConfCreateApplication.class.getResource("ConfList.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        Stage stage = new Stage();
        stage.setTitle("Conferences");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle("vanier.com.programmingpatternslia.Internalization.file",GlobalLocale.getCurrentLocale());
        confCapacityLabel.setText(bundle.getString("label.capacity"));
        confRegisteredLabel.setText(bundle.getString("label.registered"));
        confDateLabel.setText(bundle.getString("label.date"));
        confStartTimeLabel.setText(bundle.getString("label.start"));
        confEndTimeLabel.setText(bundle.getString("label.end"));
        confTitleLabel.setText(bundle.getString("label.title"));
        confDescriptionLabel.setText(bundle.getString("label.description"));
        registerButton.setText(bundle.getString("button.register"));
        backButton.setText(bundle.getString("button.back"));
    }

    public void retrieveId(int sentId){
        this.selectedId = sentId;
    }

    public void loadConferenceInfo(){
        ConferenceDAO cD = new ConferenceDAO();
        Conference selectedConference = cD.findByID(selectedId);

        titlefield.setText(selectedConference.getTitle());
        datefield.setText(selectedConference.getC_date());
        startfield.setText(selectedConference.getStart_time());
        endfield.setText(selectedConference.getEnd_time());
        capacityfield.setText(String.valueOf(selectedConference.getCapacity()));
        regisfield.setText(String.valueOf(selectedConference.getAvailableSeatsPercentage()));
    }
}
