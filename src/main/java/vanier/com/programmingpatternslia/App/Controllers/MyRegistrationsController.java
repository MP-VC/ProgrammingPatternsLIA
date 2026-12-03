package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import vanier.com.programmingpatternslia.DataBase.Conference.ConferenceDAO;
import vanier.com.programmingpatternslia.DataBase.Registration.RegistrationDAO;
import vanier.com.programmingpatternslia.Model.Conference;
import vanier.com.programmingpatternslia.Model.Registration;

import java.sql.SQLException;
import java.util.HashMap;

import java.util.List;
import java.util.Map;

public class MyRegistrationsController {
    @FXML
    public Button cancelButton;
    @FXML
    public TableView<Registration> table;

    @FXML
    public TableColumn<Registration, String> confCol;

    @FXML
    public TableColumn<Registration, String> startCol;

    @FXML
    public TableColumn<Registration, String> endCol;

    @FXML
    public TableColumn<Registration, String> statusCol;

    private final Map<Integer, Conference> conferenceCache = new HashMap<>();

    @FXML
    public void initialize() {
        confCol.setCellValueFactory(cellData -> {
            Conference conf = conferenceCache.get(cellData.getValue().getConferenceId());
            return new SimpleStringProperty(conf != null ? conf.getTitle() : "Unknown");
        });

        startCol.setCellValueFactory(cellData -> {
            Conference conf = conferenceCache.get(cellData.getValue().getConferenceId());
            return new SimpleStringProperty(conf != null ? conf.getStart_time() : "");
        });

        endCol.setCellValueFactory(cellData -> {
            Conference conf = conferenceCache.get(cellData.getValue().getConferenceId());
            return new SimpleStringProperty(conf != null ? conf.getEnd_time() : "");
        });

        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        loadUserRegistrations(1);
    }

    private void loadUserRegistrations(int userId) {
        try {
            List<Registration> registrations = RegistrationDAO.get().findByUser(userId);

            for (Registration reg : registrations) {
                int confId = reg.getConferenceId();
                if (!conferenceCache.containsKey(confId)) {
                    Conference conf = ConferenceDAO.get().findByID(confId);
                    conferenceCache.put(confId, conf);
                }
            }

            table.setItems(FXCollections.observableArrayList(registrations));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleCancelButton() {
        Registration selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        try {
            RegistrationDAO.get().cancelRegistration(selected.getRegistrationId());
            table.getItems().remove(selected);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
