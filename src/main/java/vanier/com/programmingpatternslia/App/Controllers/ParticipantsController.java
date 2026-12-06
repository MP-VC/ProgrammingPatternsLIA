package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;
import vanier.com.programmingpatternslia.DataBase.User.UserDAO;
import vanier.com.programmingpatternslia.Model.User;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

public class ParticipantsController implements LocaleModifier {
    @FXML
    public Label participantLBL;
    @FXML
    private TableView<User> participantsTable;
    @FXML
    private TableColumn<User, String> nameColumn,emailColumn;
    @FXML
    private TableColumn<User, Integer> ageColumn;
    @FXML
    public Button editButton, deleteButton;
    @FXML
    private final ChangeListener<Locale> localeListener = (observable, oldLocale, newLocale) -> updateLanguage();

    public void initialize() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        ageColumn.setCellValueFactory(new PropertyValueFactory<>("age"));
        loadParticipants();
            GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
            updateLanguage();
    }
    private void loadParticipants() {
        try {
            Map<User, String> participants = UserDAO.getInstance().getAllParticipants();
            emailColumn.setCellValueFactory(cell ->
                    new javafx.beans.property.SimpleStringProperty(participants.get(cell.getValue())));
            participantsTable.setItems(FXCollections.observableArrayList(participants.keySet()));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    @FXML
    public void editBTNOnClick() {
        User selectedUser = participantsTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("");
            alert.setHeaderText("Please select a participant first.");
            alert.showAndWait();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vanier/com/programmingpatternslia/UI/Profile.fxml"));
            Parent root = loader.load();
            ProfileController controller = loader.getController();
            String email = UserDAO.getInstance().getEmailByUserId(selectedUser.getUserId());
            controller.setSelectedUser(selectedUser, email);
            Stage stage = new Stage();
            stage.setTitle("Edit Participant");
            stage.setScene(new Scene(root));
            stage.initOwner(participantsTable.getScene().getWindow());
            stage.show();
        } catch (IOException | SQLException e) {
            throw new RuntimeException(e);
        }
    }
    @FXML
    public void deleteBTNOnClick() {
        User selectedUser = participantsTable.getSelectionModel().getSelectedItem();
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("");
        if (selectedUser == null) {
            alert.setHeaderText("Please select a participant first.");
            alert.showAndWait();
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete Participant");
        confirmation.setHeaderText("Delete " + selectedUser.getFullName() + "?");
        confirmation.setContentText("This action cannot be undone.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                UserDAO.getInstance().deleteUser(selectedUser.getUserId());
                loadParticipants();
            } catch (SQLException e) {
                alert.setHeaderText("Could not delete participant.");
                alert.showAndWait();
            }
        }
    }

    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file",
                GlobalLocale.getCurrentLocale()
        );
        nameColumn.setText(bundle.getString("label.name"));
        emailColumn.setText(bundle.getString("label.email"));
        ageColumn.setText(bundle.getString("textbox.age"));
        editButton.setText(bundle.getString("button.edit"));
        deleteButton.setText(bundle.getString("button.delete"));
        participantLBL.setText(bundle.getString("label.participant"));
    }
}