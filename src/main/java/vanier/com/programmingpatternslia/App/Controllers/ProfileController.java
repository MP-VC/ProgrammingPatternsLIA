package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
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

    @FXML
    public void initialize() {
        GlobalLocale.currentLocaleProperty().addListener(
                new WeakChangeListener<>(localeListener));
        updateLanguage();
    }

    @FXML
    public void updateBTNOnClick() throws SQLException {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText("");
        if(!CredentialDAO.getInstance().verifyPassword(emailTXTBox.getText(), passField.getText())) {
            alert.setHeaderText("Wrong Password");
            alert.showAndWait();
            return;
        }
        int age = Integer.parseInt(ageTXTBox.getText().replaceAll("\\D",""));
        String role = CurrentUser.getCurrentUser().getRole();
        if((age >= 0 && age <= 100) && (role.equalsIgnoreCase("ADMIN") || role.equalsIgnoreCase("PARTICIPANT")))
            UserDAO.getInstance().updateUser(new User(CurrentUser.getCurrentUser().getUserId(),fnameTXTBox.getText(),age,role));
        else {
            alert.setHeaderText("Incorrect information");
            alert.showAndWait();
        }
    }
    @FXML
    public void backBTNOnClick() {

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
}