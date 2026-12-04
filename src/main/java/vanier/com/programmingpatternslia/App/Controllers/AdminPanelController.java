package vanier.com.programmingpatternslia.App.Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import java.io.IOException;

public class AdminPanelController {
    @FXML
    public Button viewReportsButton, createConfButton, manageConfButton;

    private void open(ActionEvent event, String file) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/vanier/com/programmingpatternslia/UI/" + file));
        ((Button) event.getSource()).getScene().setRoot(loader.load());
    }

    @FXML
    public void createConf(ActionEvent event) throws IOException {
        open(event, "ConfCreate.fxml");
    }

    @FXML
    public void manageConf(ActionEvent event) throws IOException {
        open(event, "ConfManagement.fxml");
    }

    @FXML
    public void viewReports(ActionEvent event) throws IOException {
        open(event, "Reports.fxml");
    }

    @FXML
    public void manageParticipants(ActionEvent event) throws IOException {
        open(event, "Participants.fxml");
    }

    @FXML
    public void manageWaitingList(ActionEvent event) throws IOException {
        open(event, "WaitingListAdmin.fxml");
    }
}
