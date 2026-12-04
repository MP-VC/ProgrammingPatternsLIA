package vanier.com.programmingpatternslia.App.Controllers.ReportsControllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.App.Application.Reports;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.DataBase.Conference.ConferenceDAO;
import vanier.com.programmingpatternslia.DataBase.Registration.RegistrationDAO;
import vanier.com.programmingpatternslia.Model.Conference;
import vanier.com.programmingpatternslia.Model.Registration;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;

/**
 * Lists the confirmed participants for the conference id typed into the field.
 */
public class ConfParticipationReportController implements Reports {

    @FXML
    private TextField searchIdTextField;
    @FXML
    private AnchorPane outputScrollPane;

    private final ChangeListener<Locale> localeListener =
            (observable, oldLocale, newLocale) -> showConference(searchIdTextField.getText());

    @FXML
    private void initialize() {
        searchIdTextField.textProperty().addListener(
                (observable, oldText, newText) -> showConference(newText));
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
    }

    private void showConference(String text) {
        OptionalInt id;
        try {
            id = ReportOutput.readId(text);
        } catch (NumberFormatException e) {
            ReportOutput.show(outputScrollPane, List.of(ReportOutput.text("report.badId")));
            return;
        }
        if (id.isEmpty()) {
            ReportOutput.show(outputScrollPane, List.of());
            return;
        }

        Conference conference = ConferenceDAO.get().findByID(id.getAsInt());
        if (conference == null) {
            ReportOutput.show(outputScrollPane, List.of(ReportOutput.text("report.noConference")));
            return;
        }

        try {
            List<String> lines = new ArrayList<>();
            for (Registration registration : RegistrationDAO.get().findByConference(id.getAsInt())) {
                if ("CONFIRMED".equals(registration.getStatus())) {
                    lines.add(ReportOutput.person(registration.getUserId()));
                }
            }
            if (lines.isEmpty()) {
                lines.add(ReportOutput.text("report.none"));
            }
            ReportOutput.show(outputScrollPane, lines);
        } catch (SQLException e) {
            ReportOutput.show(outputScrollPane, List.of(ReportOutput.text("report.lookupFailed")));
        }
    }

    @Override
    public void setStage(Stage stage) {
    }

    @Override
    public void openWindow(String[] args) {
    }
}
