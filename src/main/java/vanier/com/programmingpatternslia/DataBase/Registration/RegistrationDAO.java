
package vanier.com.programmingpatternslia.DataBase.Registration;

import vanier.com.programmingpatternslia.DataBase.DataBaseCore;
import vanier.com.programmingpatternslia.Error.RegistrationConflictException;
import vanier.com.programmingpatternslia.Model.Registration;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Reads and writes conference registrations.
 * Adding a registration is refused when it overlaps another registration
 * for the same user on the same day.
 */
public class RegistrationDAO {
    private static final Logger LOGGER = Logger.getLogger(RegistrationDAO.class.getName());
    private static RegistrationDAO registrationDAO;
    private final String path;

    private RegistrationDAO(String path) {
        this.path = path;
    }

    public static RegistrationDAO get() {
        if (!DataBaseCore.isInitialized()) {
            DataBaseCore.StartUp();
        }
        if (registrationDAO == null) {
            registrationDAO = new RegistrationDAO(DataBaseCore.getUrl());
        }
        return registrationDAO;
    }

    /**
     * @param url a JDBC URL for a database used only by tests
     * @return a DAO that reads and writes that database
     */
    public static RegistrationDAO forTesting(String url) {
        return new RegistrationDAO(url);
    }

    private Connection openConnection() throws SQLException {
        var options = new java.util.Properties();
        options.setProperty("transaction_mode", "IMMEDIATE");
        Connection conn = DriverManager.getConnection(path, options);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            conn.close();
            throw e;
        }
        return conn;
    }

    private static String validStatus(String status) {
        if (status == null) {
            throw new IllegalArgumentException("Status is required");
        }

        String value = status.toUpperCase(Locale.ROOT);

        if (!value.equals("CONFIRMED") && !value.equals("WAITLISTED")) {
            throw new IllegalArgumentException("Status must be CONFIRMED or WAITLISTED");
        }

        return value;
    }

    /**
     * Saves a registration.
     *
     * @param conferenceID the conference being joined
     * @param userID the user joining the conference
     * @param status {@code CONFIRMED} or {@code WAITLISTED}
     * @throws SQLException if the registration cannot be saved
     * @throws vanier.com.programmingpatternslia.Error.RegistrationConflictException
     *         if this user already has a registration on the same day whose time overlaps
     */
    public void add(int conferenceID, int userID, String status) throws SQLException {
        String value = validStatus(status);
        try (Connection conn = openConnection()) {
            conn.setAutoCommit(false);
            assertNoTimeConflict(conn, conferenceID, userID);
            insert(conn, conferenceID, userID, value);
            conn.commit();
        }
    }

    /** Confirms an available seat or adds the user to the end of the waiting list. */
    public String register(int conferenceID, int userID) throws SQLException {
        try (Connection conn = openConnection()) {
            conn.setAutoCommit(false);
            assertNoTimeConflict(conn, conferenceID, userID);
            String status = getAvailableSpots(conn, conferenceID) > 0 ? "CONFIRMED" : "WAITLISTED";
            insert(conn, conferenceID, userID, status);
            conn.commit();
            return status;
        }
    }

    private void insert(Connection conn, int conferenceID, int userID, String value) throws SQLException {

        String sql = """
                INSERT INTO REGISTRATION(C_ID, U_ID, Status, WaitingList, WaitingListPosition)
                SELECT ?, ?, ?, ?, CASE WHEN ? THEN COALESCE(MAX(WaitingListPosition), 0) + 1 ELSE 0 END
                FROM REGISTRATION WHERE C_ID = ? AND Status = 'WAITLISTED'
                """;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, conferenceID);
            pstmt.setInt(2, userID);
            pstmt.setString(3, value);
            pstmt.setInt(4, value.equals("WAITLISTED") ? 1 : 0);
            pstmt.setBoolean(5, value.equals("WAITLISTED"));
            pstmt.setInt(6, conferenceID);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not add registration", e);
            throw e;
        }
    }

    private void assertNoTimeConflict(Connection conn, int conferenceID, int userID) throws SQLException {
        String targetSql = "SELECT C_Date, Start_Time, End_Time FROM CONFERENCE WHERE C_ID = ?";
        String existingSql = """
                SELECT c.Title, c.C_Date, c.Start_Time, c.End_Time
                FROM REGISTRATION r
                JOIN CONFERENCE c ON c.C_ID = r.C_ID
                WHERE r.U_ID = ? AND c.C_ID <> ?
                """;

        String date;
        String start;
        String end;
        try (PreparedStatement target = conn.prepareStatement(targetSql)) {
            target.setInt(1, conferenceID);
            try (ResultSet rs = target.executeQuery()) {
                if (!rs.next()) {
                    return;
                }
                date = rs.getString("C_Date");
                start = rs.getString("Start_Time");
                end = rs.getString("End_Time");
            }
        }

        try (PreparedStatement existing = conn.prepareStatement(existingSql)) {
            existing.setInt(1, userID);
            existing.setInt(2, conferenceID);
            try (ResultSet rs = existing.executeQuery()) {
                while (rs.next()) {
                    if (timesOverlap(date, start, end,
                            rs.getString("C_Date"), rs.getString("Start_Time"), rs.getString("End_Time"))) {
                        throw new RegistrationConflictException(
                                "This conference overlaps with " + rs.getString("Title")
                                        + " (" + rs.getString("Start_Time") + " - " + rs.getString("End_Time") + ").");
                    }
                }
            }
        }
    }

    private static boolean timesOverlap(String date, String start, String end,
                                        String otherDate, String otherStart, String otherEnd) {
        try {
            if (!LocalDate.parse(date).equals(LocalDate.parse(otherDate))) {
                return false;
            }
            LocalTime startTime = LocalTime.parse(start);
            LocalTime endTime = LocalTime.parse(end);
            LocalTime otherStartTime = LocalTime.parse(otherStart);
            LocalTime otherEndTime = LocalTime.parse(otherEnd);
            return startTime.isBefore(otherEndTime) && otherStartTime.isBefore(endTime);
        } catch (DateTimeParseException | NullPointerException e) {
            return false;
        }
    }

    private Registration fromResult(ResultSet rs) throws SQLException {
        return new Registration(
                rs.getInt("R_ID"),
                rs.getInt("C_ID"),
                rs.getInt("U_ID"),
                rs.getInt("WaitingList"),
                rs.getString("Status"),
                rs.getInt("WaitingListPosition")
        );
    }

    public Registration findById(int registrationId) throws SQLException {
        String sql = "SELECT * FROM REGISTRATION WHERE R_ID = ?";

        try (Connection conn = openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, registrationId);

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? fromResult(rs) : null;
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not find registration", e);
            throw e;
        }
    }

    /**
     * @return every registration, oldest id first
     * @throws SQLException if the registrations cannot be read
     */
    public List<Registration> getAllRegistrations() throws SQLException {
        List<Registration> results = new ArrayList<>();
        String sql = "SELECT * FROM REGISTRATION ORDER BY R_ID";

        try (Connection conn = openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                results.add(fromResult(rs));
            }

            return results;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not list registrations", e);
            throw e;
        }
    }

    /**
     * Counts seats that are not taken by a confirmed registration.
     *
     * @param conferenceId the conference to check
     * @return capacity minus the number of confirmed registrations
     * @throws SQLException if the conference does not exist or the count cannot be read
     */
    public int getAvailableSpots(int conferenceId) throws SQLException {
        try (Connection conn = openConnection()) {
            return getAvailableSpots(conn, conferenceId);
        }
    }

    private int getAvailableSpots(Connection conn, int conferenceId) throws SQLException {
        String sql = """
                SELECT c.Capacity - (
                    SELECT COUNT(*)
                    FROM REGISTRATION r
                    WHERE r.C_ID = c.C_ID
                      AND r.Status = 'CONFIRMED'
                )
                FROM CONFERENCE c
                WHERE c.C_ID = ?
                """;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, conferenceId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Conference not found: " + conferenceId);
                }
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not check conference capacity", e);
            throw e;
        }
    }

    public List<Registration> findByConference(int conferenceID) throws SQLException {
        return findAll(
                "SELECT * FROM REGISTRATION WHERE C_ID = ? ORDER BY R_ID",
                conferenceID
        );
    }

    public List<Registration> findByUser(int userID) throws SQLException {
        return findAll(
                "SELECT * FROM REGISTRATION WHERE U_ID = ? ORDER BY R_ID",
                userID
        );
    }

    public List<Registration> findWaitingList(int conferenceID) throws SQLException {
        return findAll(
                "SELECT * FROM REGISTRATION WHERE C_ID = ? AND Status = 'WAITLISTED' ORDER BY WaitingListPosition, R_ID",
                conferenceID
        );
    }

    public record WaitingEntry(int registrationId, String conferenceTitle, int position, String participant) {}

    public List<WaitingEntry> findWaitingByUser(int userId) throws SQLException {
        return readWaitingEntries(userId);
    }

    public List<WaitingEntry> findAllWaitingEntries() throws SQLException {
        return readWaitingEntries(null);
    }

    private List<WaitingEntry> readWaitingEntries(Integer userId) throws SQLException {
        String sql = """
                WITH queue AS (
                    SELECT R_ID, C_ID, U_ID, ROW_NUMBER() OVER (
                        PARTITION BY C_ID ORDER BY WaitingListPosition, R_ID
                    ) AS position
                    FROM REGISTRATION WHERE Status = 'WAITLISTED'
                )
                SELECT q.R_ID, c.Title, q.position, u.FullName FROM queue q
                JOIN CONFERENCE c ON c.C_ID = q.C_ID
                JOIN USER u ON u.U_ID = q.U_ID
                """;
        if (userId != null) sql += " WHERE q.U_ID = ?";
        sql += " ORDER BY c.Title, q.C_ID, q.position";
        List<WaitingEntry> entries = new ArrayList<>();
        try (Connection conn = openConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (userId != null) stmt.setInt(1, userId);
            try (ResultSet rows = stmt.executeQuery()) {
                while (rows.next()) {
                    entries.add(new WaitingEntry(rows.getInt(1), rows.getString(2), rows.getInt(3), rows.getString(4)));
                }
            }
        }
        return entries;
    }

    public boolean leaveWaitingList(int registrationId, int userId) throws SQLException {
        String sql = "DELETE FROM REGISTRATION WHERE R_ID = ? AND U_ID = ? AND Status = 'WAITLISTED'";
        try (Connection conn = openConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, registrationId);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() == 1;
        }
    }
    private List<Registration> findAll(String sql, int id) throws SQLException {
        List<Registration> results = new ArrayList<>();

        try (Connection conn = openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(fromResult(rs));
                }
            }

            return results;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not list registrations", e);
            throw e;
        }
    }

    public void updateStatus(int registrationID, String newStatus, int newPosition) throws SQLException {
        String value = validStatus(newStatus);

        if (newPosition < 0) {
            throw new IllegalArgumentException("Waiting-list position cannot be negative");
        }

        if (value.equals("CONFIRMED") && newPosition != 0) {
            throw new IllegalArgumentException("Confirmed registrations must have position 0");
        }

        String sql = "UPDATE REGISTRATION SET Status = ?, WaitingList = ?, WaitingListPosition = ? WHERE R_ID = ?";

        try (Connection conn = openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, value);
            pstmt.setInt(2, value.equals("WAITLISTED") ? 1 : 0);
            pstmt.setInt(3, newPosition);
            pstmt.setInt(4, registrationID);

            if (pstmt.executeUpdate() == 0) {
                throw new SQLException("Registration not found: " + registrationID);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not update registration", e);
            throw e;
        }
    }

    public void cancelRegistration(int registrationID) throws SQLException {
        String sql = "DELETE FROM REGISTRATION WHERE R_ID = ?";

        try (Connection conn = openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, registrationID);

            if (pstmt.executeUpdate() == 0) {
                throw new SQLException("Registration not found: " + registrationID);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not cancel registration", e);
            throw e;
        }
    }

}
