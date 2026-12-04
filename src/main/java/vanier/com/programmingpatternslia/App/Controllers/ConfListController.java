package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;
import vanier.com.programmingpatternslia.DataBase.Conference.ConferenceDAO;
import vanier.com.programmingpatternslia.Model.Conference;

import javax.swing.*;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class ConfListController implements LocaleModifier {

    @FXML
    public Button viewConfButton;
    @FXML
    public TableView<Conference> conferencesTableView;
    @FXML
    public TableColumn<Conference, String> titleCol,dateCol,startTimeCol,endTimeCol,locationCol;
    @FXML
    public TableColumn<Conference, Integer> idCol,capacityCol,availableSeatsCol;
    @FXML
    public TextField searchConfTextField;
    @FXML
    public Label conflistLBL,homeLabel, confLabel, myRegistrationsLabel, waitingListLabel, profileLabel;

    ConferenceDAO cD = new ConferenceDAO();
    private final ChangeListener<Locale> localeListener = (observable, oldLocale, newLocale) -> updateLanguage();
    public void initialize() {
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
        updateLanguage();
    }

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

    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file",
                GlobalLocale.getCurrentLocale()
        );
        viewConfButton.setText(bundle.getString("button.view"));
        searchConfTextField.setText(bundle.getString("textbox.search"));
        conflistLBL.setText(bundle.getString("label.conferencelist"));
        titleCol.setText(bundle.getString("label.titleno"));
        startTimeCol.setText(bundle.getString("create.start"));
        endTimeCol.setText(bundle.getString("create.end"));
        locationCol.setText(bundle.getString("label.location"));
        availableSeatsCol.setText(bundle.getString("label.availableseats"));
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
