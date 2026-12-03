package vanier.com.programmingpatternslia.App.Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.App.Application.VerifyConfCredentials;
import vanier.com.programmingpatternslia.DataBase.Conference.ConferenceDAO;
import vanier.com.programmingpatternslia.Model.Conference;

import java.util.Optional;

public class ConfCreateController {
    @FXML
    private Button createConfButton, cancelConfButton;

    @FXML
    private TextField titleTextField, dateTextField, startTimeTextField, endTimeTextField, capacityTextField, locationTextField;

    @FXML
    private Alert alert;

    @FXML
    public void createConference(ActionEvent event){
        String title = titleTextField.getText();
        String date = dateTextField.getText();
        String startTime = startTimeTextField.getText();
        String endTime = endTimeTextField.getText();
        String capacity = capacityTextField.getText();
        String location = locationTextField.getText();

        if(!VerifyConfCredentials.verifyConfDate(date) && !VerifyConfCredentials.verifyConfTime(startTime, endTime) && !VerifyConfCredentials.verifyCapacity(capacity)){
            alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Invalid Credentials");
            alert.setHeaderText("Date, Time, or Capacity Incorrect");
            alert.setContentText("The date must be in the YYYY-MM-DD format. \n" +
                    "The start time must be before the end time. " +
                    "\nThe capacity must be a positive number.");
            alert.showAndWait();
        }
        else{
            Conference conf = new Conference(title, Integer.parseInt(capacity), date, startTime, endTime,  location);
            ConferenceDAO confDao = new ConferenceDAO();
            confDao.addConference(conf);

            alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Conference Created");
            alert.setHeaderText("Conference Created Successfully");
            alert.showAndWait();
        }
    }

    @FXML
    public void cancelConference(ActionEvent event){
        alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Cancellation");
        alert.setHeaderText("Are you sure you want to cancel?");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {

            titleTextField.clear();
            dateTextField.clear();
            startTimeTextField.clear();
            endTimeTextField.clear();
            capacityTextField.clear();
            locationTextField.clear();

            Stage stage = (Stage) cancelConfButton.getScene().getWindow();
            stage.close();
        }

    }
}
