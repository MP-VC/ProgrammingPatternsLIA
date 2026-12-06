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

import javax.swing.*;
import java.io.IOException;
import java.util.*;

public class ConfListController implements LocaleModifier {
    @FXML
    public Label conflistLBL;
    @FXML
    private Button viewConfButton;
    @FXML
    private TableView<Conference> conferencesTableView;
    @FXML
    private TableColumn<Conference, Integer> idCol,capacityCol,availableSeatsCol;
    @FXML
    private TableColumn<Conference, String> titleCol,startTimeCol,dateCol,endTimeCol,locationCol;
    @FXML
    private TextField searchConfTextField;
    @FXML
    private Label homeLabel, confLabel, myRegistrationsLabel, waitingListLabel, profileLabel;
    private final ConferenceDAO cD = new ConferenceDAO();
    private static int selectedId = 0;
    private final ChangeListener<Locale> localeListener =
            (observable, oldLocale, newLocale) -> updateLanguage();
    @FXML
    public void initialize(){
        loadConferences();
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
        updateLanguage();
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vanier/com/programmingpatternslia/UI/ConfDetail.fxml"));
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
            if (c.getTitle().toLowerCase().contains(title.toLowerCase()))matchedConferences.add(c);
        }
        if (matchedConferences.isEmpty()) {
            conferencesTableView.getItems().clear();
            searchConfTextField.setText("Could not find conference.");
        } else {
            conferencesTableView.getItems().setAll(matchedConferences);
        }
    }

    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file",
                GlobalLocale.getCurrentLocale()
        );
        titleCol.setText(bundle.getString("label.titleno"));
        startTimeCol.setText(bundle.getString("create.start"));
        dateCol.setText(bundle.getString("label.date"));
        endTimeCol.setText(bundle.getString("create.end"));
        locationCol.setText(bundle.getString("label.location"));
        idCol.setText(bundle.getString("label.id"));
        capacityCol.setText(bundle.getString("report.capacity"));
        availableSeatsCol.setText(bundle.getString("label.availableseats"));
        conflistLBL.setText(bundle.getString("label.conferencelist"));
        viewConfButton.setText(bundle.getString("button.view"));
    }
}

