
package vanier.com.programmingpatternslia.DataBase.Registration;

import vanier.com.programmingpatternslia.DataBase.DataBaseCore;
import vanier.com.programmingpatternslia.Model.Registration;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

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

    static RegistrationDAO forTesting(String url) {
        return new RegistrationDAO(url);
    }

    private Connection openConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(path);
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

    public void add(int conferenceID, int userID, String status) throws SQLException {
        String value = validStatus(status);

        String sql = "INSERT INTO REGISTRATION(C_ID, U_ID, Status, WaitingList, WaitingListPosition) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, conferenceID);
            pstmt.setInt(2, userID);
            pstmt.setString(3, value);
            pstmt.setInt(4, value.equals("WAITLISTED") ? 1 : 0);
            pstmt.setInt(5, 0);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not add registration", e);
            throw e;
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

    public int getAvailableSpots(int conferenceId) throws SQLException {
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

        try (Connection conn = openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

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

    public record WaitlistEntry(int id, String title, int position) {}

    public record FullConference(int id, String title) {
        @Override public String toString() { return title + " (#" + id + ")"; }
    }

    private static final String ELIGIBLE_FOR_WAITLIST = """
            FROM CONFERENCE c
            WHERE (SELECT COUNT(*) FROM REGISTRATION r
                   WHERE r.C_ID = c.C_ID AND r.Status = 'CONFIRMED') >= c.Capacity
              AND NOT EXISTS (SELECT 1 FROM REGISTRATION r WHERE r.C_ID = c.C_ID AND r.U_ID = ?)
            """;

    public List<FullConference> fullConferencesFor(int userId) throws SQLException {
        List<FullConference> options = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT c.C_ID, c.Title " + ELIGIBLE_FOR_WAITLIST + " ORDER BY c.Title, c.C_ID")) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) options.add(new FullConference(rs.getInt(1), rs.getString(2)));
            }
        }
        return options;
    }

    public boolean joinWaitlist(int conferenceId, int userId) throws SQLException {
        String sql = """
                INSERT INTO REGISTRATION(C_ID, U_ID, Status, WaitingList, WaitingListPosition)
                SELECT c.C_ID, ?, 'WAITLISTED', 1,
                       (SELECT COALESCE(MAX(r.WaitingListPosition), 0) + 1 FROM REGISTRATION r
                        WHERE r.C_ID = c.C_ID AND r.Status = 'WAITLISTED')
                """ + ELIGIBLE_FOR_WAITLIST + " AND c.C_ID = ?";
        try (Connection conn = openConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            stmt.setInt(3, conferenceId);
            return stmt.executeUpdate() == 1;
        }
    }

    public List<WaitlistEntry> waitlistForUser(int userId) throws SQLException {
        String sql = """
                WITH queue AS (
                    SELECT R_ID, C_ID, U_ID, ROW_NUMBER() OVER
                        (PARTITION BY C_ID ORDER BY WaitingListPosition, R_ID) AS position
                    FROM REGISTRATION WHERE Status = 'WAITLISTED'
                )
                SELECT q.R_ID, c.Title, q.position FROM queue q JOIN CONFERENCE c ON c.C_ID = q.C_ID
                WHERE q.U_ID = ? ORDER BY c.Title, q.C_ID
                """;
        List<WaitlistEntry> entries = new ArrayList<>();
        try (Connection conn = openConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) entries.add(new WaitlistEntry(rs.getInt(1), rs.getString(2), rs.getInt(3)));
            }
        }
        return entries;
    }

    public void leaveWaitlist(int registrationId, int userId) throws SQLException {
        try (Connection conn = openConnection(); PreparedStatement stmt = conn.prepareStatement(
                "DELETE FROM REGISTRATION WHERE R_ID = ? AND U_ID = ? AND Status = 'WAITLISTED'")) {
            stmt.setInt(1, registrationId);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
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

    public record WaitlistConference(int id, String title) {
        @Override
        public String toString() {
            return title;
        }
    }

    public record AdminWaitlistEntry(
            int id,
            int position,
            String participant,
            String status
    ) {}

    public List<WaitlistConference> waitlistConferences() throws SQLException {
        String sql = """
            SELECT DISTINCT c.C_ID, c.Title
            FROM CONFERENCE c
            JOIN REGISTRATION r ON r.C_ID = c.C_ID
            WHERE r.Status = 'WAITLISTED'
            ORDER BY c.Title, c.C_ID
            """;

        List<WaitlistConference> conferences = new ArrayList<>();

        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                conferences.add(new WaitlistConference(
                        rs.getInt(1),
                        rs.getString(2)
                ));
            }
        }

        return conferences;
    }


    public boolean promoteWaitlist(int registrationId) throws SQLException {
        String sql = """
            UPDATE REGISTRATION
            SET Status = 'CONFIRMED',
                WaitingList = 0,
                WaitingListPosition = 0
            WHERE R_ID = ?
              AND Status = 'WAITLISTED'
              AND (
                  SELECT COUNT(*)
                  FROM REGISTRATION r
                  WHERE r.C_ID = REGISTRATION.C_ID
                    AND r.Status = 'CONFIRMED'
              ) < (
                  SELECT c.Capacity
                  FROM CONFERENCE c
                  WHERE c.C_ID = REGISTRATION.C_ID
              )
            """;

        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, registrationId);
            return stmt.executeUpdate() == 1;
        }
    }

    public void skipWaitlist(int registrationId) throws SQLException {
        String sql = """
            UPDATE REGISTRATION
            SET WaitingListPosition = (
                SELECT COALESCE(MAX(r.WaitingListPosition), 0) + 1
                FROM REGISTRATION r
                WHERE r.C_ID = REGISTRATION.C_ID
                  AND r.Status = 'WAITLISTED'
            )
            WHERE R_ID = ?
              AND Status = 'WAITLISTED'
            """;

        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, registrationId);
            stmt.executeUpdate();
        }
    }

    public List<AdminWaitlistEntry> adminWaitlist(int conferenceId)
            throws SQLException {

        String sql = """
            SELECT r.R_ID,
                   ROW_NUMBER() OVER (
                       ORDER BY r.WaitingListPosition, r.R_ID
                   ) AS position,
                   u.FullName,
                   r.Status
            FROM REGISTRATION r
            JOIN USER u ON u.U_ID = r.U_ID
            WHERE r.C_ID = ?
              AND r.Status = 'WAITLISTED'
            ORDER BY position
            """;

        List<AdminWaitlistEntry> entries = new ArrayList<>();

        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, conferenceId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    entries.add(new AdminWaitlistEntry(
                            rs.getInt("R_ID"),
                            rs.getInt("position"),
                            rs.getString("FullName"),
                            rs.getString("Status")
                    ));
                }
            }
        }

        return entries;
    }
}
