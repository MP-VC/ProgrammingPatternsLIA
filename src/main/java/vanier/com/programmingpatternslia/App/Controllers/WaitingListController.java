
package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.*;
import java.sql.SQLException;
import vanier.com.programmingpatternslia.App.Controllers.CurrentUser.CurrentUser;
import vanier.com.programmingpatternslia.DataBase.Registration.RegistrationDAO;
import vanier.com.programmingpatternslia.DataBase.Registration.RegistrationDAO.WaitlistEntry;
import javafx.scene.layout.VBox;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;

import java.util.Locale;
import java.util.ResourceBundle;

public class WaitingListController implements LocaleModifier {

    @FXML public VBox sidebar;
    @FXML public Label WaitingListLBL;
    @FXML private TableColumn<WaitlistEntry, String> ConferenceTC, StatusTC;
    @FXML private TableColumn<WaitlistEntry, Integer> PositionTC;
    @FXML private TableView<WaitlistEntry> table;
    @FXML public Button CancelBTN;

    private final Label placeholder = new Label();

    private final ChangeListener<Locale> localeListener =
            (observable, oldLocale, newLocale) -> updateLanguage();

    public void initialize() {
        GlobalLocale.currentLocaleProperty()
                .addListener(new WeakChangeListener<>(localeListener));

        ConferenceTC.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().title()));

        PositionTC.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().position()));

        StatusTC.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(GlobalLocale.getTexts().get("wait.status")));

        table.setPlaceholder(placeholder);

        CancelBTN.disableProperty().bind(
                table.getSelectionModel().selectedItemProperty().isNull());

        updateLanguage();
        refresh();
    }

    private void refresh() {
        if (CurrentUser.getCurrentUser() == null) return;

        int userId = CurrentUser.getCurrentUser().getUserId();

        try {
            table.getItems().setAll(
                    RegistrationDAO.get().waitlistForUser(userId));
        } catch (SQLException ex) {
            showMessage("wait.error");
        }
    }

    @FXML
    private void leave() {
        var user = CurrentUser.getCurrentUser();
        var entry = table.getSelectionModel().getSelectedItem();

        if (user == null || entry == null) return;

        try {
            RegistrationDAO.get().leaveWaitlist(
                    entry.id(), user.getUserId());

            refresh();
        } catch (SQLException ex) {
            showMessage("wait.error");
        }
    }

    private void showMessage(String key) {
        new Alert(Alert.AlertType.INFORMATION,
                GlobalLocale.getTexts().get(key)).showAndWait();
    }

    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file",
                GlobalLocale.getCurrentLocale()
        );

        WaitingListLBL.setText(bundle.getString("label.waitinglist"));
        ConferenceTC.setText(bundle.getString("label.conference"));
        PositionTC.setText(bundle.getString("label.position"));
        StatusTC.setText(bundle.getString("label.status"));
        placeholder.setText(bundle.getString("wait.empty"));
        CancelBTN.setText(bundle.getString("button.cancel"));

        table.refresh();
    }
}
