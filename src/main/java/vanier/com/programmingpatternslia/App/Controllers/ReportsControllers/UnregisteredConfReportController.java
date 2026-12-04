package vanier.com.programmingpatternslia.App.Controllers.ReportsControllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.App.Application.Reports;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.DataBase.Conference.ConferenceDAO;
import vanier.com.programmingpatternslia.DataBase.Registration.RegistrationDAO;
import vanier.com.programmingpatternslia.Model.Conference;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Lists conferences that have no registrations at all.
 */
public class UnregisteredConfReportController implements Reports {

    @FXML
    private AnchorPane outputScrollPane;

    private final ChangeListener<Locale> localeListener =
            (observable, oldLocale, newLocale) -> showUnregistered();

    @FXML
    private void initialize() {
        showUnregistered();
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
    }

    private void showUnregistered() {
        try {
            List<Conference> empty = new ArrayList<>();
            for (Conference conference : ConferenceDAO.get().getAllConferences()) {
                if (RegistrationDAO.get().findByConference(conference.getId()).isEmpty()) {
                    empty.add(conference);
                }
            }
            empty.sort(ReportOutput.BY_SCHEDULE);

            List<String> lines = new ArrayList<>();
            for (Conference conference : empty) {
                lines.add(ReportOutput.conferenceLine(
                        conference,
                        ReportOutput.text("report.capacity") + " " + conference.getCapacity()));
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
