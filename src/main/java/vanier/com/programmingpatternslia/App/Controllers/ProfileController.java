package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.App.Controllers.CurrentUser.CurrentUser;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.DataBase.Credential.CredentialDAO;
import vanier.com.programmingpatternslia.DataBase.User.UserDAO;
import vanier.com.programmingpatternslia.Model.User;

import java.sql.SQLException;
import java.util.Locale;
import java.util.ResourceBundle;

public class ProfileController extends BasePlateController {
    @FXML
    public Label myProfileLBL,fnameLBL,emailLBL,ageLBL,passLBL;
    @FXML
    public TextField fnameTXTBox,emailTXTBox,ageTXTBox,visiblePassField;
    @FXML
    public PasswordField passField;
    @FXML
    public Button updateBTN,backBTN,lowBut,addBut,showPassField;
    @FXML
    public VBox sidebar;
    private final ChangeListener<Locale> localeListener =
            (observable, oldLocale, newLocale) -> updateLanguage();
    private User selectedUser = null;
    @FXML
    public void initialize() {
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
        updateLanguage();
        if (selectedUser != null) loadSelectedUser();
        else loadCurrentUser();
    }

    @FXML
    public void updateBTNOnClick() {
        if (selectedUser == null) return;
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText("");
        try {
            int age = Integer.parseInt(ageTXTBox.getText());
            if (age < 0 || age > 100 || fnameTXTBox.getText().isBlank() || emailTXTBox.getText().isBlank()) {
                alert.setHeaderText("Incorrect information");
                alert.showAndWait();
                return;
            }
            selectedUser.setFullName(fnameTXTBox.getText());
            selectedUser.setAge(age);
            UserDAO.getInstance().updateUser(selectedUser);
            CredentialDAO.getInstance().updateEmail(selectedUser.getUserId(),emailTXTBox.getText());
            alert.setHeaderText("Participant updated successfully!");
            alert.showAndWait();
        } catch (NumberFormatException e) {
            alert.setHeaderText("Age must be a number.");
            alert.showAndWait();
        } catch (SQLException e) {
            alert.setHeaderText("Could not update participant: " + e.getMessage());
            alert.showAndWait();
        }
    }
    @FXML
    public void backBTNOnClick() {
        Stage stage = (Stage) backBTN.getScene().getWindow();
        stage.close();
    }
    @FXML
    public void lowBTNOnClick() {
        ageTXTBox.setText(String.valueOf(Integer.parseInt(ageTXTBox.getText().replaceAll("\\D",""))-1));
    }
    @FXML
    public void addBTNOnClick() {
        ageTXTBox.setText(String.valueOf(Integer.parseInt(ageTXTBox.getText().replaceAll("\\D",""))+1));
    }
    @FXML
    public void showPassFieldOnClick() {
        visiblePassField.setVisible(true);
        visiblePassField.setText(passField.getText());
        passField.setVisible(false);
    }
    @FXML
    public void hidePassFieldOnRelease() {
        passField.setVisible(true);
        visiblePassField.setVisible(false);
    }
    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file",
                GlobalLocale.getCurrentLocale()
        );
        myProfileLBL.setText(bundle.getString("label.myprofile"));
        fnameLBL.setText(bundle.getString("textbox.fullname"));
        emailLBL.setText(bundle.getString("textbox.email"));
        ageLBL.setText(bundle.getString("textbox.age"));
        passLBL.setText(bundle.getString("textbox.password"));
        updateBTN.setText(bundle.getString("button.update"));
        backBTN.setText(bundle.getString("button.back"));
        showPassField.setText(bundle.getString("button.show"));
        if(CurrentUser.getCurrentUser() != null) {
            fnameTXTBox.setText(CurrentUser.getCurrentUser().getFullName());
            ageTXTBox.setText(String.valueOf(CurrentUser.getCurrentUser().getAge()));
        }
    }
    public void setSelectedUser(User user, String email) {
        this.selectedUser = user;
        fnameTXTBox.setText(user.getFullName());
        emailTXTBox.setText(email);
        ageTXTBox.setText(String.valueOf(user.getAge()));
        loadSelectedUser();
    }
    private void loadCurrentUser() {
        User user = CurrentUser.getCurrentUser();
        if (user == null) return;
        fnameTXTBox.setText(user.getFullName());
        ageTXTBox.setText(String.valueOf(user.getAge()));
        try {
            emailTXTBox.setText(UserDAO.getInstance().getEmailByUserId(user.getUserId()));
        }
        catch (SQLException e) {throw new RuntimeException(e);}
    }
    private void loadSelectedUser() {
        fnameTXTBox.setText(selectedUser.getFullName());
        ageTXTBox.setText(String.valueOf(selectedUser.getAge()));
        passLBL.setVisible(false);
        passLBL.setManaged(false);
        passField.setVisible(false);
        passField.setManaged(false);
        visiblePassField.setVisible(false);
        visiblePassField.setManaged(false);
        showPassField.setVisible(false);
        showPassField.setManaged(false);
    }
}