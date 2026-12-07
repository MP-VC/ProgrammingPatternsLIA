package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.App.Application.VerifyConfCredentials;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;
import vanier.com.programmingpatternslia.DataBase.Conference.ConferenceDAO;
import vanier.com.programmingpatternslia.Model.Conference;

import java.io.IOException;
import java.util.Locale;
import java.util.ResourceBundle;

public class EditConfController implements LocaleModifier {
    @FXML
    public Label newvaluelbl,prevvaluelbl;
    public Label editconflbl;
    @FXML
    private ComboBox<String> editComboBox;
    @FXML
    private TextField oldValueTextField, newValueTextField;
    @FXML
    private Button exitButton, updateButton;
    private final ChangeListener<Locale> localeListener = (observable, oldLocale, newLocale) -> updateLanguage();

    @FXML
    public void initialize() {
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
        updateLanguage();
        editComboBox.getItems().addAll("Title", "Date", "Start Time", "End Time", "Capacity", "Location");
    }

    private Conference conf = null;
    private ConferenceDAO cD = new ConferenceDAO();


    public void retrieveConference(Conference retrieved){
        this.conf = retrieved;
    }

    public void updateConference(ActionEvent event){
        String value = editComboBox.getSelectionModel().getSelectedItem();
        if(value!=null){
            String newValue = "";
            switch(value){
                case "Title":
                    newValue = newValueTextField.getText();
                    cD.updateConference(conf.getId(), "title", newValue);
                    break;
                case "Date":
                    newValue = newValueTextField.getText();
                   if(VerifyConfCredentials.verifyConfDate(newValue)){
                       cD.updateConference(conf.getId(), "c_date", newValue);
                   }
                   else{
                       newValueTextField.setText("Invalid value");
                       return;
                   }
                    break;
                case "Start Time":
                    newValue = newValueTextField.getText();
                    if(VerifyConfCredentials.verifyConfTime(newValue, conf.getEnd_time())){
                        cD.updateConference(conf.getId(), "start_time", newValue);
                    }
                    else{
                        newValueTextField.setText("Invalid value");
                        return;
                    }
                    break;
                case "End Time":
                    newValue = newValueTextField.getText();
                    if(VerifyConfCredentials.verifyConfTime(conf.getStart_time(), newValue)){
                        cD.updateConference(conf.getId(), "end_time", newValue);
                    }
                    else{
                        newValueTextField.setText("Invalid value");
                        return;
                    }
                    break;
                case "Capacity":
                    newValue = newValueTextField.getText();
                    if(VerifyConfCredentials.verifyCapacity(newValue)){
                        cD.updateConference(conf.getId(), "capacity", newValue);
                    }
                    else {
                       newValueTextField.setText("Invalid value");
                       return;
                    }

                    break;
                case "Location":
                    newValue = newValueTextField.getText();
                    if(VerifyConfCredentials.verifyCapacity(newValue)){
                        cD.updateConference(conf.getId(), "location", newValue);
                    }
                    else {
                        newValueTextField.setText("Invalid value");
                        return;
                    }
                    break;
            }
        }
        else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Select a field to edit");
            alert.setHeaderText(null);
            alert.setContentText("To edit the conference, select a field.");
            alert.showAndWait();
        }
    }

    @FXML
    public void exitUpdate(ActionEvent event) throws IOException {
        // Change to absolute path pointing to the UI folder
        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/vanier/com/programmingpatternslia/UI/ConfManagement.fxml"));
        Parent root = loader.load();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.show();
    }

    @FXML
    private void setPreviousValueText(ActionEvent event){
        String value = editComboBox.getSelectionModel().getSelectedItem();
        if(value!=null){
            String newValue = "";
            switch(value){
                case "Title":
                    oldValueTextField.setText(conf.getTitle());
                    break;
                case "Date":
                    oldValueTextField.setText(conf.getC_date());
                    break;
                case "Start Time":
                    oldValueTextField.setText(conf.getStart_time());
                    break;
                case "End Time":
                    oldValueTextField.setText(conf.getEnd_time());
                    break;
                case "Capacity":
                    oldValueTextField.setText(String.valueOf(conf.getCapacity()));
                    break;
                case "Location":
                    oldValueTextField.setText(String.valueOf(conf.getLocation()));
                    break;
            }
        }
        else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Select a field to edit");
            alert.setHeaderText(null);
            alert.setContentText("To edit the conference, select a field.");
            alert.showAndWait();
        }
    }

    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file",
                GlobalLocale.getCurrentLocale()
        );
        editconflbl.setText(bundle.getString("label.editconf"));
        exitButton.setText(bundle.getString("button.back"));
        updateButton.setText(bundle.getString("button.update"));
        newvaluelbl.setText(bundle.getString("label.nextvalue"));
        prevvaluelbl.setText(bundle.getString("label.prevvalue"));
    }
}
