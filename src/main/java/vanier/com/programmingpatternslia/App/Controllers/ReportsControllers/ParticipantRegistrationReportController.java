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
import vanier.com.programmingpatternslia.DataBase.User.UserDAO;
import vanier.com.programmingpatternslia.Error.UserError;
import vanier.com.programmingpatternslia.Model.Conference;
import vanier.com.programmingpatternslia.Model.Registration;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;

/**
 * Lists the conferences registered to the participant id typed into the field.
 */
public class ParticipantRegistrationReportController implements Reports {

    @FXML
    private TextField searchParticipantTextField;
    @FXML
    private AnchorPane outputScrollPane;

    private final ChangeListener<Locale> localeListener =
            (observable, oldLocale, newLocale) -> showParticipant(searchParticipantTextField.getText());

    @FXML
    private void initialize() {
        searchParticipantTextField.textProperty().addListener(
                (observable, oldText, newText) -> showParticipant(newText));
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
    }

    private void showParticipant(String text) {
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

        try {
            UserDAO.getInstance().getUserById(id.getAsInt());
        } catch (UserError e) {
            ReportOutput.show(outputScrollPane, List.of(ReportOutput.text("report.noParticipant")));
            return;
        } catch (SQLException e) {
            ReportOutput.show(outputScrollPane, List.of(ReportOutput.text("report.lookupFailed")));
            return;
        }

        try {
            List<Conference> conferences = new ArrayList<>();
            List<Registration> registrations = RegistrationDAO.get().findByUser(id.getAsInt());
            for (Registration registration : registrations) {
                Conference conference = ConferenceDAO.get().findByID(registration.getConferenceId());
                if (conference != null) {
                    conferences.add(conference);
                }
            }
            conferences.sort(ReportOutput.BY_SCHEDULE);

            List<String> lines = new ArrayList<>();
            for (Conference conference : conferences) {
                String status = statusOf(registrations, conference.getId());
                lines.add(ReportOutput.conferenceLine(conference, status));
            }
            if (lines.isEmpty()) {
                lines.add(ReportOutput.text("report.none"));
            }
            ReportOutput.show(outputScrollPane, lines);
        } catch (SQLException e) {
            ReportOutput.show(outputScrollPane, List.of(ReportOutput.text("report.lookupFailed")));
        }
    }

    private static String statusOf(List<Registration> registrations, int conferenceId) {
        for (Registration registration : registrations) {
            if (registration.getConferenceId() == conferenceId) {
                return registration.getStatus();
            }
        }
        return "";
    }

    @Override
    public void setStage(Stage stage) {
    }

    @Override
    public void openWindow(String[] args) {
    }
}
