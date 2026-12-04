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
 * Shows the saved details for the conference id typed into the field.
 */
public class ConfOverviewReportController implements Reports {

    @FXML
    private TextField searchIdTextField;
    @FXML
    private Label outputLabel;

    private final ChangeListener<Locale> localeListener =
            (observable, oldLocale, newLocale) -> showOverview(searchIdTextField.getText());

    @FXML
    private void initialize() {
        searchIdTextField.textProperty().addListener(
                (observable, oldText, newText) -> showOverview(newText));
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
    }

    private void showOverview(String text) {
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
        outputLabel.setText(String.join("\n",
                conference.getTitle() == null ? "" : conference.getTitle(),
                field("label.date", conference.getC_date()),
                field("label.start", conference.getStart_time()),
                field("label.end", conference.getEnd_time()),
                field("label.location", conference.getLocation()),
                field("label.capacity", String.valueOf(conference.getCapacity())),
                field("report.confirmedCount", String.valueOf(confirmed))));
    }

    private static String field(String key, String value) {
        String label = ReportOutput.text(key).trim();
        if (label.endsWith(":")) {
            label = label.substring(0, label.length() - 1).trim();
        }
        String shown = value == null || value.isBlank() ? "—" : value;
        return label + ": " + shown;
    }

    @Override
    public void setStage(Stage stage) {
    }

    @Override
    public void openWindow(String[] args) {
    }
}
