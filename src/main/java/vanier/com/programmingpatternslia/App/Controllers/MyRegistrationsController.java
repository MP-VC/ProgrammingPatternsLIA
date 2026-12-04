package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import vanier.com.programmingpatternslia.App.Controllers.CurrentUser.CurrentUser;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;
import vanier.com.programmingpatternslia.DataBase.Conference.ConferenceDAO;
import vanier.com.programmingpatternslia.DataBase.Registration.RegistrationDAO;
import vanier.com.programmingpatternslia.Model.Conference;
import vanier.com.programmingpatternslia.Model.Registration;
import vanier.com.programmingpatternslia.Model.User;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Lists the signed-in user's registrations by conference date, earliest first.
 * Each row shows the conference, date, start, end, and status.
 */
public class MyRegistrationsController implements LocaleModifier {

    @FXML private Label welcomeText;
    @FXML private Button cancelButton;
    @FXML private TableView<Registration> table;
    @FXML private TableColumn<Registration, String> confCol;
    @FXML private TableColumn<Registration, String> dateCol;
    @FXML private TableColumn<Registration, String> startCol;
    @FXML private TableColumn<Registration, String> endCol;
    @FXML private TableColumn<Registration, String> statusCol;

    private final Map<Integer, Conference> conferences = new HashMap<>();
    private final ChangeListener<Locale> localeListener = (observable, oldLocale, newLocale) -> updateLanguage();

    /**
     * Builds the registration table and loads the signed-in user's rows.
     */
    @FXML
    public void initialize() {
        confCol.setCellValueFactory(cell -> {
            Conference conf = conferences.get(cell.getValue().getConferenceId());
            return new SimpleStringProperty(conf == null ? "Unknown" : conf.getTitle());
        });

        dateCol.setCellValueFactory(cell -> {
            Conference conf = conferences.get(cell.getValue().getConferenceId());
            return new SimpleStringProperty(conf == null || conf.getC_date() == null ? "" : conf.getC_date());
        });

        startCol.setCellValueFactory(cell -> {
            Conference conf = conferences.get(cell.getValue().getConferenceId());
            return new SimpleStringProperty(conf == null ? "" : conf.getStart_time());
        });

        endCol.setCellValueFactory(cell -> {
            Conference conf = conferences.get(cell.getValue().getConferenceId());
            return new SimpleStringProperty(conf == null ? "" : conf.getEnd_time());
        });

        statusCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getStatus()));

        cancelButton.setOnAction(event -> handleCancelButton());
        cancelButton.disableProperty().bind(
                table.getSelectionModel().selectedItemProperty().isNull()
        );

        User user = CurrentUser.getCurrentUser();

        if (user == null) {
            table.setPlaceholder(new Label("Sign in to view your registrations."));
            return;
        }

        welcomeText.setText("My Registrations - " + user.getFullName());
        table.setPlaceholder(new Label("You have no registrations yet."));
        loadUserRegistrations(user.getUserId());
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
        updateLanguage();
    }

    private void loadUserRegistrations(int userId) {
        try {
            List<Registration> registrations = RegistrationDAO.get().findByUser(userId);

            for (Registration registration : registrations) {
                int conferenceId = registration.getConferenceId();
                if (!conferences.containsKey(conferenceId)) {
                    Conference conference = ConferenceDAO.get().findByID(conferenceId);
                    conferences.put(conferenceId, conference);
                }
            }

            registrations.sort(Comparator
                    .comparing(this::conferenceDate, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(this::conferenceStart, Comparator.nullsLast(Comparator.naturalOrder())));
            table.getItems().setAll(registrations);
        } catch (SQLException e) {
            table.setPlaceholder(new Label("Could not load your registrations."));
            e.printStackTrace();
        }
    }

    private LocalDate conferenceDate(Registration registration) {
        Conference conference = conferences.get(registration.getConferenceId());
        if (conference == null || conference.getC_date() == null) {
            return null;
        }
        try {
            return LocalDate.parse(conference.getC_date());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private LocalTime conferenceStart(Registration registration) {
        Conference conference = conferences.get(registration.getConferenceId());
        if (conference == null || conference.getStart_time() == null) {
            return null;
        }
        try {
            return LocalTime.parse(conference.getStart_time());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Deletes the selected registration and removes it from the table.
     */
    @FXML
    public void handleCancelButton() {
        Registration selected = table.getSelectionModel().getSelectedItem();
        User user = CurrentUser.getCurrentUser();

        if (selected == null || user == null || selected.getUserId() != user.getUserId()) {
            return;
        }

        try {
            RegistrationDAO.get().cancelRegistration(selected.getRegistrationId());
            table.getItems().remove(selected);
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Could not cancel this registration.")
                    .showAndWait();
            e.printStackTrace();
        }
    }

    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file",
                GlobalLocale.getCurrentLocale()
        );
        welcomeText.setText(bundle.getString("label.welcome"));
        cancelButton.setText(bundle.getString("button.cancel"));
        confCol.setText(bundle.getString("button.conferences"));
        dateCol.setText(bundle.getString("label.date"));
        startCol.setText(bundle.getString("create.start"));
        endCol.setText(bundle.getString("create.end"));
        statusCol.setText(bundle.getString("wait.status"));
    }
}