package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.App.Controllers.CurrentUser.CurrentUser;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;
import vanier.com.programmingpatternslia.DataBase.DataBaseCore;
import vanier.com.programmingpatternslia.DataBase.Credential.CredentialDAO;
import vanier.com.programmingpatternslia.DataBase.User.UserDAO;
import vanier.com.programmingpatternslia.Model.User;

import java.io.IOException;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SignUpController implements LocaleModifier {

    @FXML
    public Button Login, switchForm;
    @FXML
    public PasswordField passfield, passcheckfield;
    @FXML
    public TextField agefield, mailfield, userfield;
    @FXML
    public ComboBox<String> languagecombo;
    @FXML
    public ImageView backImage;

    private final UserDAO user = UserDAO.getInstance();
    private final CredentialDAO credentials = CredentialDAO.getInstance();

    private static final Logger LOGGER =
            Logger.getLogger(SignUpController.class.getName());

    private final ChangeListener<Locale> localeListener =
            (observable, oldLocale, newLocale) -> updateLanguage();

    @FXML
    public void initialize() {
        if (backImage != null) {
            backImage.setImage(new Image(
                    Objects.requireNonNull(getClass().getResource(
                            "/vanier/com/programmingpatternslia/assets/Background.gif"
                    )).toExternalForm(),
                    650, 366, true, true
            ));
        }

        languagecombo.setItems(FXCollections.observableArrayList(
                GlobalLocale.getLanguages().keySet()));

        for (String language : GlobalLocale.getLanguages().keySet()) {
            if (GlobalLocale.getLanguages().get(language).getLanguage().equals(
                    GlobalLocale.getCurrentLocale().getLanguage())) {

                languagecombo.setValue(language);
                break;
            }
        }

        languagecombo.setOnAction(event -> {
            Locale locale = GlobalLocale.getLanguages()
                    .get(languagecombo.getValue());

            if (locale != null) GlobalLocale.setCurrentLocale(locale);

        });

        GlobalLocale.currentLocaleProperty().addListener(
                new WeakChangeListener<>(localeListener));

        updateLanguage();
    }

    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file",
                GlobalLocale.getCurrentLocale()
        );

        userfield.setPromptText(bundle.getString("textbox.fullname"));
        mailfield.setPromptText(bundle.getString("textbox.email"));
        agefield.setPromptText(bundle.getString("textbox.age"));
        passfield.setPromptText(bundle.getString("textbox.password"));
        passcheckfield.setPromptText(bundle.getString("textbox.passwordcheck"));
        switchForm.setText(bundle.getString("button.login"));
        Login.setText(bundle.getString("button.signup"));
    }

    @FXML
    public void loginButtonOnClick(ActionEvent event) {
        String fname = userfield.getText().trim();
        String mail = mailfield.getText().trim();
        String age = agefield.getText().trim();
        String pass = passfield.getText();
        String passcheck = passcheckfield.getText();

        if (fname.isBlank() || mail.isBlank() || age.isBlank()
                || pass.isBlank() || passcheck.isBlank()) {

            showAlert("Please fill every field");
            return;
        }

        if (!mail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            showAlert("Please enter a valid email address");
            return;
        }

        if (pass.length() < 8) {
            showAlert("Password must contain at least 8 characters");
            return;
        }

        if (!pass.equals(passcheck)) {
            showAlert("Passwords don't match");
            return;
        }

        int userAge;

        try {
            userAge = Integer.parseInt(age);
        } catch (NumberFormatException e) {
            showAlert("Enter a valid age");
            return;
        }

        if (userAge < 0 || userAge > 100) {
            showAlert("Age has to be between 0 and 100");
            return;
        }

        int userId;

        try (Connection conn = DataBaseCore.getConnection()) {
            conn.setAutoCommit(false);

            try {
                if (emailExists(conn, mail)) {
                    conn.rollback();
                    showAlert("This email is already registered");
                    return;
                }

                userId = user.createUser(
                        conn, fname, userAge, "USER");

                credentials.createPassword(
                        conn, userId, mail, pass);

                conn.commit();

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException | RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Account creation failed", e);
            showAlert("Unable to create your account");
            return;
        }

        CurrentUser.setCurrentUser(
                new User(userId, fname, userAge, "USER"));

        CurrentUser.setEmail(mail);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/vanier/com/programmingpatternslia/UI/UserHome.fxml"));

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();
            stage.setResizable(true);
            stage.getScene().setRoot(loader.load());

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Unable to load UserHome.fxml", e);
            showAlert("Account created, but unable to open the dashboard");
        }
    }

    private boolean emailExists(Connection conn, String email)
            throws SQLException {

        String sql = "SELECT 1 FROM CREDENTIALS WHERE Email = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    @FXML
    private void switchFormOnClick() throws IOException {
        AuthNavigation.open((Stage) switchForm.getScene().getWindow(), "Login.fxml", "button.login");
    }
}