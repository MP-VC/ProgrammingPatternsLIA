package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;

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
    public void backToConferences(ActionEvent event){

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
}
