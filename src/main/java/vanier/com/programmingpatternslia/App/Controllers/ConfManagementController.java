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
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;
import vanier.com.programmingpatternslia.DataBase.Conference.ConferenceDAO;
import vanier.com.programmingpatternslia.Model.Conference;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class ConfManagementController implements LocaleModifier {
    @FXML
    public Button viewConfButton,editConfButton,deleteConfButton;
    @FXML
    public Label title;
    @FXML
    private TableView<Conference> conferencesTableView;
    @FXML
    private TableColumn<Conference, String> endTimeCol,locationCol,startTimeCol,dateCol,titleCol;
    @FXML
    private TableColumn<Conference, Integer> capacityCol,availableSeatsCol,idCol;
    @FXML
    private TextField searchConfTextField;
    private final ChangeListener<Locale> localeListener = (observable, oldLocale, newLocale) -> updateLanguage();

    @FXML
    private Label confyRenceLabel,homeLabel, confLabel, myRegistrationsLabel, waitingListLabel, profileLabel;

    private ConferenceDAO cD = new ConferenceDAO();

    @FXML
    public void initialize(){
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
        updateLanguage();
        loadConferences();
    }

    @FXML
    public void viewConferenceDetails(ActionEvent event) throws IOException {
        Conference selectedConference = conferencesTableView.getSelectionModel().getSelectedItem();
        if(selectedConference != null){
            int selectedId = selectedConference.getId();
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
    @FXML
    public void editConference(ActionEvent event) throws IOException {
        Conference selectedConference = conferencesTableView.getSelectionModel().getSelectedItem();
        if (selectedConference == null) {
            showAlert("No Selection", "Please select a conference to edit.", Alert.AlertType.WARNING);
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/vanier/com/programmingpatternslia/UI/EditConf.fxml"));
        Parent root = loader.load();

        EditConfController editController = loader.getController();
        editController.retrieveConference(selectedConference);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.show();

    }

    @FXML
    public void deleteConference(ActionEvent event){
        Conference selectedConference = conferencesTableView.getSelectionModel().getSelectedItem();
        if (selectedConference == null) {
            showAlert("No Selection", "Please select a conference to delete.", Alert.AlertType.WARNING);
            return;
        }
        int registeredCount = cD.getRegistrationCount(selectedConference.getId());

        if (registeredCount > 0) {
            showAlert("Cannot Delete",
                    "This conference cannot be deleted because there are " + registeredCount + " registered attendee(s).",
                    Alert.AlertType.ERROR);
        } else {
            cD.removeConference(selectedConference.getId());
            loadConferences(); // Refresh table view
            showAlert("Success", "Conference deleted successfully.", Alert.AlertType.INFORMATION);
        }
    }

    private void showAlert(String title, String message, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file",
                GlobalLocale.getCurrentLocale()
        );
        title.setText(bundle.getString("button.manageconferences"));
        endTimeCol.setText(bundle.getString("create.end"));
        locationCol.setText(bundle.getString("label.location"));
        startTimeCol.setText(bundle.getString("create.start"));
        dateCol.setText(bundle.getString("label.dateno"));
        titleCol.setText(bundle.getString("label.titleno"));
        capacityCol.setText(bundle.getString("label.capacity"));
        availableSeatsCol.setText(bundle.getString("label.availableseats"));
        idCol.setText(bundle.getString("label.id"));
        viewConfButton.setText(bundle.getString("button.view"));
        editConfButton.setText(bundle.getString("button.edit"));
        deleteConfButton.setText(bundle.getString("button.delete"));
        searchConfTextField.setPromptText(bundle.getString("textbox.searchconference"));
    }
}
