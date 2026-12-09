package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableView;
import vanier.com.programmingpatternslia.App.Controllers.CurrentUser.CurrentUser;
import vanier.com.programmingpatternslia.DataBase.Registration.RegistrationDAO;
import vanier.com.programmingpatternslia.DataBase.Registration.RegistrationDAO.WaitingEntry;
import java.sql.SQLException;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;

import java.util.Locale;
import java.util.ResourceBundle;

public class WaitingListAdminController implements LocaleModifier{
    @FXML
    private TableView<WaitingEntry> table;
    @FXML
    public Button Skip,Promote;
    @FXML
    private TableColumn<WaitingEntry, String> conference, Participant, Status;
    @FXML private TableColumn<WaitingEntry, Integer> Position;
    private boolean loadFailed;
    private final ChangeListener<Locale> localeListener = (observable, oldLocale, newLocale) -> updateLanguage();
    @FXML
    public Label WaitingList;
    @FXML
    public void initialize() {
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
        conference.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().conferenceTitle()));
        Participant.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().participant()));
        Position.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().position()));
        if (CurrentUser.isAdmin()) {
            try {
                table.getItems().setAll(RegistrationDAO.get().findAllWaitingEntries());
            } catch (SQLException e) {
                loadFailed = true;
            }
        }
        updateLanguage();
    }


    @FXML
    private void onPromote() {
        changeWaiting(true);
    }

    @FXML
    private void onSkip() {
        changeWaiting(false);
    }

    private void changeWaiting(boolean promote) {
        WaitingEntry selected = table.getSelectionModel().getSelectedItem();
        if (selected == null || !CurrentUser.isAdmin()) return;

        try {
            var dao = RegistrationDAO.get();
            var registration = dao.findById(selected.registrationId());
            if (registration == null || !"WAITLISTED".equals(registration.getStatus())) {
                table.getItems().setAll(dao.findAllWaitingEntries());
                return;
            }
            int conferenceId = registration.getConferenceId();
            if (promote) {
                if (dao.getAvailableSpots(conferenceId) <= 0) {
                    new javafx.scene.control.Alert(
                            javafx.scene.control.Alert.AlertType.WARNING,
                            "This conference is full.").showAndWait();
                    return;
                }
                dao.updateStatus(selected.registrationId(), "CONFIRMED", 0);
            } else {
                int lastPosition = 0;
                for (var entry : dao.findWaitingList(conferenceId)) {
                    lastPosition = Math.max(lastPosition, entry.getWaitingListPosition());
                }
                // int lastPosition = dao.findWaitingList(conferenceId)
                //         .stream()
                //         .mapToInt(entry -> entry.getWaitingListPosition())
                //         .max()
                //         .orElse(0);
                dao.updateStatus(selected.registrationId(), "WAITLISTED", lastPosition + 1);
            }
            table.getItems().setAll(dao.findAllWaitingEntries());
        } catch (SQLException e) {
            new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR,
                    "Could not update the waiting list.").showAndWait();
        }
    }

    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file",
                GlobalLocale.getCurrentLocale()
        );
        table.setPlaceholder(new Label(bundle.getString(loadFailed ? "wait.error" : "report.none")));
        conference.setText(bundle.getString("label.conference"));
        Status.setCellValueFactory(cell -> new SimpleStringProperty(bundle.getString("wait.status")));
        WaitingList.setText(bundle.getString("label.waitinglist"));
        Skip.setText(bundle.getString("button.skip"));
        Promote.setText(bundle.getString("button.promote"));
        Participant.setText(bundle.getString("label.participant"));
        Position.setText(bundle.getString("label.position"));
        Status.setText(bundle.getString("label.status"));
    }
}