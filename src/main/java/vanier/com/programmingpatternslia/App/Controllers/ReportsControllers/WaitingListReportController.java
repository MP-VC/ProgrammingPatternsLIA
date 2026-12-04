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
import vanier.com.programmingpatternslia.Model.Registration;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;

/**
 * Lists the waiting list for the conference id typed into the field.
 */
public class WaitingListReportController implements Reports {

    @FXML
    private TextField searchIdTextField;
    @FXML
    private AnchorPane outputScrollPane;

    private final ChangeListener<Locale> localeListener =
            (observable, oldLocale, newLocale) -> showWaitingList(searchIdTextField.getText());

    @FXML
    private void initialize() {
        searchIdTextField.textProperty().addListener(
                (observable, oldText, newText) -> showWaitingList(newText));
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
    }

    private void showWaitingList(String text) {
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

        if (ConferenceDAO.get().findByID(id.getAsInt()) == null) {
            ReportOutput.show(outputScrollPane, List.of(ReportOutput.text("report.noConference")));
            return;
        }

        try {
            List<Registration> waiting = RegistrationDAO.get().findWaitingList(id.getAsInt());
            List<String> lines = new ArrayList<>();
            for (int i = 0; i < waiting.size(); i++) {
                Registration registration = waiting.get(i);
                int place = registration.getWaitingListPosition() > 0
                        ? registration.getWaitingListPosition()
                        : i + 1;
                lines.add(place + ". " + ReportOutput.person(registration.getUserId()));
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
