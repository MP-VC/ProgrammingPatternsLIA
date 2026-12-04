package vanier.com.programmingpatternslia.App.Controllers;

import javafx.application.ConditionalFeature;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.DataBase.Conference.ConferenceDAO;
import vanier.com.programmingpatternslia.Model.Conference;

import javax.swing.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class ConfListController {
    @FXML
    private Button viewConfButton;

    @FXML
    private TableView<Conference> conferencesTableView;

    @FXML
    private TableColumn<Conference, Integer> idCol;
    @FXML
    private TableColumn<Conference, String> titleCol;
    @FXML
    private TableColumn<Conference, String> dateCol;
    @FXML
    private TableColumn<Conference, String> startTimeCol;
    @FXML
    private TableColumn<Conference, String> endTimeCol;
    @FXML
    private TableColumn<Conference, Integer> capacityCol;
    @FXML
    private TableColumn<Conference, Integer> availableSeatsCol;
    @FXML
    private TableColumn<Conference, String> locationCol;

    @FXML
    private TextField searchConfTextField;

    @FXML
    private Label homeLabel, confLabel, myRegistrationsLabel, waitingListLabel, profileLabel;

    private ConferenceDAO cD = new ConferenceDAO();
    private static int selectedId = 0;

    @FXML
    public void initialize(){
        loadConferences();
    }

    /**
     * Opens the detail screen for the conference selected in the table.
     * Does nothing when no row is selected.
     *
     * @param event the View button action
     * @throws IOException if the detail screen cannot be loaded
     */
    @FXML
    public void viewConferenceDetails(ActionEvent event) throws IOException {
        Conference selectedConference = conferencesTableView.getSelectionModel().getSelectedItem();
        if(selectedConference != null){
            selectedId = selectedConference.getId();
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/vanier/com/programmingpatternslia/UI/ConfDetail.fxml"));
            Parent root = loader.load();

            ConfDetailController detailController = loader.getController();
            detailController.retrieveId(selectedId);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            double width = Math.max(stage.getScene().getWidth(), 906);
            double height = Math.max(stage.getScene().getHeight(), 589);
            stage.setResizable(true);
            stage.setMinWidth(906);
            stage.setMinHeight(589);
            stage.setScene(new Scene(root, width, height));
            stage.show();
        }
        else{
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("No Selection");
            alert.setHeaderText(null);
            alert.setContentText("Please select a conference to view");
            alert.showAndWait();

        }
    }

    @FXML
    public void loadConferences(){
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("c_date"));
        startTimeCol.setCellValueFactory(new PropertyValueFactory<>("start_time"));
        endTimeCol.setCellValueFactory(new PropertyValueFactory<>("end_time"));
        capacityCol.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));

        // Custom cell factory for available seats percentage column
        availableSeatsCol.setCellValueFactory(new PropertyValueFactory<>("id")); // or custom property
        availableSeatsCol.setCellFactory(column -> new TableCell<Conference, Integer>() {

            @Override
            protected void updateItem(Integer conferenceId, boolean empty) {
                super.updateItem(conferenceId, empty);
                if (empty || conferenceId == null) {
                    setText(null);
                } else {
                    Conference conf = getTableView().getItems().get(getIndex());
                    int registered = cD.getRegistrationCount(conf.getId());
                    double percentage = (conf.getCapacity() > 0) ? ((double) registered / conf.getCapacity()) * 100 : 0;

                    setText(String.format("%.1f%% (%d/%d)", percentage, registered, conf.getCapacity()));
                }
            }
        });

        List<Conference> conferences = cD.getAllConferences();
        conferencesTableView.getItems().setAll(conferences);
    }

    @FXML
    public void searchConferences(ActionEvent event){
        String title = searchConfTextField.getText().trim();

        if (title.isEmpty()) {
            loadConferences();
            return;
        }

        List<Conference> allConferences = cD.getAllConferences();
        List<Conference> matchedConferences = new ArrayList<>();

        for (Conference c : allConferences) {
            if (c.getTitle().toLowerCase().contains(title.toLowerCase())) {
                matchedConferences.add(c);
            }
        }

        if (matchedConferences.isEmpty()) {
            conferencesTableView.getItems().clear();
            searchConfTextField.setText("Could not find conference.");
        } else {
            conferencesTableView.getItems().setAll(matchedConferences);
        }
    }

}

