package vanier.com.programmingpatternslia.App.Controllers.ReportsControllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.App.Application.Reports;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.DataBase.Conference.ConferenceDAO;
import vanier.com.programmingpatternslia.Model.Conference;

import java.util.Locale;
import java.util.OptionalInt;

/**
 * Shows how full one conference is: confirmed seats out of capacity, as a percentage.
 */
public class ConfOccupancyReportController implements Reports {

    @FXML
    private TextField searchIdTextField;
    @FXML
    private Label outputLabel;

    private final ChangeListener<Locale> localeListener =
            (observable, oldLocale, newLocale) -> showOccupancy(searchIdTextField.getText());

    @FXML
    private void initialize() {
        searchIdTextField.textProperty().addListener(
                (observable, oldText, newText) -> showOccupancy(newText));
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
    }

    private void showOccupancy(String text) {
        OptionalInt id;
        try {
            id = ReportOutput.readId(text);
        } catch (NumberFormatException e) {
            outputLabel.setText(ReportOutput.text("report.badId"));
            return;
        }
        if (id.isEmpty()) {
            outputLabel.setText("");
            return;
        }

        Conference conference = ConferenceDAO.get().findByID(id.getAsInt());
        if (conference == null) {
            outputLabel.setText(ReportOutput.text("report.noConference"));
            return;
        }

        int confirmed = ConferenceDAO.get().getRegistrationCount(conference.getId());
        int percent = (int) Math.round(conference.getAvailableSeatsPercentage());
        outputLabel.setText(conference.getTitle() + "\n"
                + String.format(ReportOutput.text("report.seats"), confirmed, conference.getCapacity())
                + "\n"
                + percent + "%");
    }

    @Override
    public void setStage(Stage stage) {
    }

    @Override
    public void openWindow(String[] args) {
    }
}
