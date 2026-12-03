package vanier.com.programmingpatternslia.App.Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import vanier.com.programmingpatternslia.DataBase.Conference.ConferenceDAO;
import vanier.com.programmingpatternslia.Model.Conference;

import javax.swing.*;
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

    ConferenceDAO cD = new ConferenceDAO();

    @FXML
    public void searchConferences(ActionEvent event){

    } //We lowkey don't need this

    @FXML
    public void viewConferenceDetails(ActionEvent event){

    }

    @FXML
    public void loadConferences(){
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        startTimeCol.setCellValueFactory(new PropertyValueFactory<>("start_time"));
        endTimeCol.setCellValueFactory(new PropertyValueFactory<>("end_time"));
        capacityCol.setCellValueFactory(new PropertyValueFactory<>("capacity"));

        //availableSeatsCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));

        List<Conference> conferences = cD.getAllConferences();
        conferencesTableView.getItems().setAll(conferences);
    }


    /*@FXML
    public void changeWindow(MouseEvent event){
        Labeled clickedControl = (Labeled) event.getSource();
        String windowLabel = clickedControl.getText();

        switch(windowLabel){
            case "Home":
                break;
            case "Conferences":
                break;
            case "My Registrations":
                break;
            case "Waiting List":
                break;
            case "Profile":
                break;
        }
    }*/
}
