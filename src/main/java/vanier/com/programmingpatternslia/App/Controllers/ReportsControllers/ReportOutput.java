package vanier.com.programmingpatternslia.App.Controllers.ReportsControllers;

import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.DataBase.User.UserDAO;
import vanier.com.programmingpatternslia.Model.Conference;
import vanier.com.programmingpatternslia.Model.User;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalInt;

/**
 * Shared layout and lookup helpers for the administrative report screens.
 */
final class ReportOutput {

    static final Comparator<Conference> BY_SCHEDULE = Comparator
            .comparing(ReportOutput::date, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(ReportOutput::start, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(conference -> conference.getTitle() == null ? "" : conference.getTitle(),
                    String.CASE_INSENSITIVE_ORDER);

    private ReportOutput() {
    }

    static void show(AnchorPane pane, List<String> lines) {
        VBox box = new VBox(8);
        for (String line : lines) {
            Label label = new Label(line);
            label.setWrapText(true);
            label.setMaxWidth(Double.MAX_VALUE);
            box.getChildren().add(label);
        }
        AnchorPane.setTopAnchor(box, 0.0);
        AnchorPane.setLeftAnchor(box, 0.0);
        AnchorPane.setRightAnchor(box, 0.0);
        pane.getChildren().setAll(box);
    }

    static String text(String key) {
        return GlobalLocale.getTexts().getOrDefault(key, key);
    }

    /**
     * @param raw the text from an id field
     * @return the id, or empty when the field is blank
     * @throws NumberFormatException when the text is not a whole number
     */
    static OptionalInt readId(String raw) {
        if (raw == null || raw.isBlank()) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(Integer.parseInt(raw.trim()));
    }

    static String person(int userId) {
        try {
            User user = UserDAO.getInstance().getUserById(userId);
            String email = UserDAO.getInstance().getEmailByUserId(userId);
            if (email == null || email.isBlank()) {
                return user.getFullName();
            }
            return user.getFullName() + " — " + email;
        } catch (RuntimeException | SQLException e) {
            return "User " + userId;
        }
    }

    static String conferenceLine(Conference conference, String extra) {
        StringBuilder line = new StringBuilder(
                conference.getTitle() == null ? "" : conference.getTitle());
        String when = when(conference);
        if (!when.isBlank()) {
            line.append(" — ").append(when);
        }
        if (conference.getLocation() != null && !conference.getLocation().isBlank()) {
            line.append(" — ").append(conference.getLocation());
        }
        if (extra != null && !extra.isBlank()) {
            line.append(" — ").append(extra);
        }
        return line.toString();
    }

    private static String when(Conference conference) {
        String date = conference.getC_date() == null ? "" : conference.getC_date();
        String start = conference.getStart_time() == null ? "" : conference.getStart_time();
        String end = conference.getEnd_time() == null ? "" : conference.getEnd_time();
        if (start.isBlank() && end.isBlank()) {
            return date;
        }
        return (date + " " + start + "–" + end).trim();
    }

    private static LocalDate date(Conference conference) {
        try {
            return conference.getC_date() == null || conference.getC_date().isBlank()
                    ? null
                    : LocalDate.parse(conference.getC_date());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static LocalTime start(Conference conference) {
        try {
            return conference.getStart_time() == null || conference.getStart_time().isBlank()
                    ? null
                    : LocalTime.parse(conference.getStart_time());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
