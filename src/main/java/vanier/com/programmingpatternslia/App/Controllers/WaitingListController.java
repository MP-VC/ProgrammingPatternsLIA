package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Alert;
import javafx.scene.control.TableView;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import vanier.com.programmingpatternslia.App.Controllers.CurrentUser.CurrentUser;
import vanier.com.programmingpatternslia.DataBase.Registration.RegistrationDAO;
import vanier.com.programmingpatternslia.DataBase.Registration.RegistrationDAO.WaitingEntry;
import java.sql.SQLException;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;

import java.util.Locale;
import java.util.ResourceBundle;

public class WaitingListController implements LocaleModifier {
    @FXML
    private TableView<WaitingEntry> table;
    @FXML
    public Label WaitingListLBL;
    @FXML
    private TableColumn<WaitingEntry, String> ConferenceTC, StatusTC;
    @FXML private TableColumn<WaitingEntry, Integer> PositionTC;
    @FXML
    public Button CancelBTN;
    private final ChangeListener<Locale> localeListener = (observable, oldLocale, newLocale) -> updateLanguage();

    public void initialize() {
        ConferenceTC.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().conferenceTitle()));
        PositionTC.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().position()));
        CancelBTN.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
        updateLanguage();
        refresh();
    }
    private void refresh() {
        var user = CurrentUser.getCurrentUser();
        if (user == null) return;
        try {
            table.getItems().setAll(RegistrationDAO.get().findWaitingByUser(user.getUserId()));
        } catch (SQLException e) {
            showDatabaseError();
        }
    }

    @FXML
    private void cancel() {
        var user = CurrentUser.getCurrentUser();
        WaitingEntry selected = table.getSelectionModel().getSelectedItem();
        if (selected == null || user == null) return;
        try {
            RegistrationDAO.get().leaveWaitingList(selected.registrationId(), user.getUserId());
            refresh();
        } catch (SQLException e) {
            showDatabaseError();
        }
    }

    private void showDatabaseError() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file", GlobalLocale.getCurrentLocale());
        new Alert(Alert.AlertType.ERROR, bundle.getString("wait.error")).showAndWait();
    }

    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file",
                GlobalLocale.getCurrentLocale()
        );
        table.setPlaceholder(new Label(bundle.getString("wait.empty")));
        StatusTC.setCellValueFactory(cell -> new SimpleStringProperty(bundle.getString("wait.status")));
        WaitingListLBL.setText(bundle.getString("label.waitinglist"));
        ConferenceTC.setText(bundle.getString("label.conference"));
        PositionTC.setText(bundle.getString("label.position"));
        StatusTC.setText(bundle.getString("label.status"));
        CancelBTN.setText(bundle.getString("button.cancel"));
    }
}
