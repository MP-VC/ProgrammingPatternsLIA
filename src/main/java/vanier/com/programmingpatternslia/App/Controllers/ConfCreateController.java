package vanier.com.programmingpatternslia.App.Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Application.VerifyConfCredentials;
import vanier.com.programmingpatternslia.DataBase.Conference.ConferenceDAO;
import vanier.com.programmingpatternslia.Model.Conference;

public class ConfCreateController {
    @FXML
    private TextField titleTextField, dateTextField, startTimeTextField, endTimeTextField, capacityTextField, locationTextField;



    @FXML
    public void createConference(ActionEvent event){
        String title = titleTextField.getText();
        String date = dateTextField.getText();
        String startTime = startTimeTextField.getText();
        String endTime = endTimeTextField.getText();
        String capacity = capacityTextField.getText();
        String location = locationTextField.getText();

        if(!VerifyConfCredentials.verifyConfDate(date) || !VerifyConfCredentials.verifyConfTime(startTime, endTime) || !VerifyConfCredentials.verifyCapacity(capacity)){
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(GlobalLocale.getTexts().get("create.invalid"));
            alert.setHeaderText(GlobalLocale.getTexts().get("create.invalidHeader"));
            alert.setContentText(GlobalLocale.getTexts().get("create.invalidHint"));
            alert.showAndWait();
        }
        else{
            Conference conf = new Conference(title, Integer.parseInt(capacity), date, startTime, endTime,  location);
            ConferenceDAO confDao = new ConferenceDAO();
            confDao.addConference(conf);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(GlobalLocale.getTexts().get("create.success"));
            alert.setHeaderText(GlobalLocale.getTexts().get("create.successHeader"));
            alert.showAndWait();
        }
    }

}
