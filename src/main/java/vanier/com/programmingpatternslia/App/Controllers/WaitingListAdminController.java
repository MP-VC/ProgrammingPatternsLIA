package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.sql.SQLException;

import vanier.com.programmingpatternslia.DataBase.Registration.RegistrationDAO;
import vanier.com.programmingpatternslia.DataBase.Registration.RegistrationDAO.AdminWaitlistEntry;
import vanier.com.programmingpatternslia.DataBase.Registration.RegistrationDAO.WaitlistConference;

public class WaitingListAdminController {

    @FXML public VBox sidebar;
    @FXML private Label welcomeText;

    @FXML private ComboBox<WaitlistConference> conferences;

    @FXML private TableView<AdminWaitlistEntry> table;

    @FXML private TableColumn<AdminWaitlistEntry, Integer> PositionTC;
    @FXML private TableColumn<AdminWaitlistEntry, String> ParticipantTC;
    @FXML private TableColumn<AdminWaitlistEntry, String> StatusTC;

    @FXML private Button PromoteBTN;
    @FXML private Button SkipBTN;

    public void initialize() {

        PositionTC.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().position()));

        ParticipantTC.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().participant()));

        StatusTC.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().status()));

        PromoteBTN.disableProperty().bind(
                table.getSelectionModel().selectedItemProperty().isNull());

        SkipBTN.disableProperty().bind(
                table.getSelectionModel().selectedItemProperty().isNull());

        table.setPlaceholder(new Label("No waiting participants"));

        loadConferences();
    }

    private void loadConferences() {
        try {
            conferences.getItems().setAll(
                    RegistrationDAO.get().waitlistConferences());

            if (!conferences.getItems().isEmpty()) {
                conferences.getSelectionModel().selectFirst();
            }

            refresh();

        } catch (SQLException ex) {
            showMessage("Could not load conferences.");
        }
    }

    @FXML
    private void refresh() {

        var conference = conferences.getValue();

        if (conference == null) {
            table.getItems().clear();
            return;
        }

        try {
            table.getItems().setAll(
                    RegistrationDAO.get()
                            .adminWaitlist(conference.id()));

        } catch (SQLException ex) {
            showMessage("Could not load waiting list.");
        }
    }

    @FXML
    private void promote() {

        var entry = table.getSelectionModel().getSelectedItem();

        if (entry == null) return;

        try {
            if (!RegistrationDAO.get().promoteWaitlist(entry.id())) {
                showMessage("Participant cannot be promoted.");
            }

            refresh();

        } catch (SQLException ex) {
            showMessage("Could not promote participant.");
        }
    }

    @FXML
    private void skip() {

        var entry = table.getSelectionModel().getSelectedItem();

        if (entry == null) return;

        try {
            RegistrationDAO.get().skipWaitlist(entry.id());
            refresh();

        } catch (SQLException ex) {
            showMessage("Could not skip participant.");
        }
    }

    private void showMessage(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }
}