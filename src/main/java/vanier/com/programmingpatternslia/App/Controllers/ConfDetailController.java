package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.App.Controllers.CurrentUser.CurrentUser;
import vanier.com.programmingpatternslia.Error.RegistrationConflictException;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;
import vanier.com.programmingpatternslia.DataBase.Conference.ConferenceDAO;
import vanier.com.programmingpatternslia.DataBase.Registration.RegistrationDAO;
import vanier.com.programmingpatternslia.Model.Conference;
import vanier.com.programmingpatternslia.Model.Registration;
import vanier.com.programmingpatternslia.Model.User;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Shows one conference and lets the signed-in user register for it.
 * The conference list opens this screen by calling {@link #retrieveId(int)}.
 */
public class ConfDetailController implements LocaleModifier {
    @FXML
    public TextField titlefield,datefield,startfield,endfield,capacityfield,regisfield;
    @FXML
    public TextArea descriptionArea;
    @FXML
    public Button registerButton,backButton;
    @FXML
    public Label confTitleLabel, confDateLabel, confStartTimeLabel, confEndTimeLabel, confCapacityLabel, confRegisteredLabel, arrowLabel,confDescriptionLabel, ConfDetailHeadLBL;

    private final ChangeListener<Locale> localeListener =
            (observable, oldLocale, newLocale) -> updateLanguage();

    private int selectedId = 0;
    /**
     * Applies the current language and keeps the labels updated when it changes.
     */
    @FXML
    public void initialize() {
        GlobalLocale.currentLocaleProperty().addListener(
                new WeakChangeListener<>(localeListener));

        updateLanguage();
    }

    /**
     * Registers the signed-in user for the conference on screen.
     * Registration is refused when the user is already registered, the conference is full,
     * or it overlaps another registration on the same day.
     *
     * @param event the Register button action
     */
    @FXML
    public void registerForConference(ActionEvent event) {
        User user = CurrentUser.getCurrentUser();
        if (user == null) {
            showAlert("Sign in before registering for a conference.");
            return;
        }
        if (selectedId <= 0) {
            showAlert("Open a conference before registering.");
            return;
        }

        try {
            ConferenceDAO conferences = new ConferenceDAO();
            Conference conference = conferences.findByID(selectedId);
            if (conference == null) {
                showAlert("Could not load this conference.");
                return;
            }

            for (Registration registration : RegistrationDAO.get().findByUser(user.getUserId())) {
                if (registration.getConferenceId() == selectedId) {
                    showAlert("You are already registered for this conference.");
                    return;
                }

            }

            if (conferences.getRegistrationCount(selectedId) >= conference.getCapacity()) {
                showAlert("This conference is full.");
                return;
            }

            RegistrationDAO.get().add(selectedId, user.getUserId(), "CONFIRMED");
            loadConferenceInfo();
            showAlert("You are registered for this conference.");
        } catch (RegistrationConflictException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Could not register for this conference.");
        }
    }

    /**
     * Returns to the conference list in the same window.
     *
     * @param event the Back button action
     * @throws IOException if the conference list screen cannot be loaded
     */
    @FXML
    public void backToConferences(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/vanier/com/programmingpatternslia/UI/ConfList.fxml"));
        Parent root = loader.load();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setMinWidth(906);
        stage.setMinHeight(589);
        stage.getScene().setRoot(root);
    }

    /**
     * Replaces the on-screen labels with the text for the current language.
     */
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

    /**
     * Selects the conference to display and fills the form.
     *
     * @param sentId the conference id chosen from the conference list
     */
    public void retrieveId(int sentId){
        this.selectedId = sentId;
        loadConferenceInfo();
    }

    /**
     * Loads the selected conference into the title, date, time, capacity, and registration fields.
     */
    public void loadConferenceInfo(){
        Conference selectedConference = new ConferenceDAO().findByID(selectedId);
        if (selectedConference == null) {
            showAlert("Could not load this conference.");
            return;
        }

        titlefield.setText(selectedConference.getTitle());
        datefield.setText(selectedConference.getC_date());
        startfield.setText(selectedConference.getStart_time());
        endfield.setText(selectedConference.getEnd_time());
        capacityfield.setText(String.valueOf(selectedConference.getCapacity()));
        regisfield.setText(String.valueOf(new ConferenceDAO().getRegistrationCount(selectedId)));
        descriptionArea.clear();
        ConfDetailHeadLBL.setText(selectedConference.getTitle());
    }

    private void showAlert(String message) {
        showMessage(Alert.AlertType.INFORMATION, message);
    }

    private void showError(String message) {
        showMessage(Alert.AlertType.ERROR, message);
    }

    private void showMessage(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
