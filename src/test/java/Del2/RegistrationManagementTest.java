package Del2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vanier.com.programmingpatternslia.DataBase.Registration.RegistrationDAO;
import vanier.com.programmingpatternslia.Model.Registration;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Admin and manager registration checks, kept outside the application module
 * so they can be run one at a time from the IDE.
 */
class RegistrationManagementTest {

    @TempDir
    Path directory;

    private RegistrationDAO dao;

    @BeforeEach
    void setUp() throws SQLException {
        String url = "jdbc:sqlite:" + directory.resolve("registration-test.db");
        dao = RegistrationDAO.forTesting(url);

        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {

            stmt.execute("PRAGMA foreign_keys = ON");

            stmt.execute("CREATE TABLE USER (" +
                    "U_ID INTEGER PRIMARY KEY, " +
                    "FullName TEXT NOT NULL)");

            stmt.execute("CREATE TABLE CONFERENCE (" +
                    "C_ID INTEGER PRIMARY KEY, " +
                    "Title TEXT NOT NULL, " +
                    "Capacity INTEGER NOT NULL, " +
                    "C_Date TEXT, " +
                    "Start_Time TEXT, " +
                    "End_Time TEXT)");

            stmt.execute("CREATE TABLE REGISTRATION (" +
                    "R_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "C_ID INTEGER NOT NULL, " +
                    "U_ID INTEGER NOT NULL, " +
                    "WaitingList INTEGER NOT NULL DEFAULT 0 CHECK(WaitingList IN (0,1)), " +
                    "Status TEXT NOT NULL CHECK(Status IN ('CONFIRMED','WAITLISTED')), " +
                    "WaitingListPosition INTEGER NOT NULL DEFAULT 0 CHECK(WaitingListPosition >= 0), " +
                    "FOREIGN KEY(C_ID) REFERENCES CONFERENCE(C_ID), " +
                    "FOREIGN KEY(U_ID) REFERENCES USER(U_ID), " +
                    "UNIQUE(C_ID,U_ID))");

            stmt.execute("INSERT INTO USER VALUES (20, 'Test User')");
            stmt.execute("INSERT INTO USER VALUES (21, 'Second User')");
            stmt.execute("INSERT INTO USER VALUES (22, 'Third User')");
            stmt.execute("INSERT INTO CONFERENCE VALUES (10, 'Test Conference', 2, '2026-12-19', '11:10', '13:10')");
            stmt.execute("INSERT INTO CONFERENCE VALUES (11, 'Second Conference', 5, '2026-12-19', '14:00', '15:00')");
        }
    }

    @Test
    void adminSeesAllRegistrations() throws SQLException {
        assertTrue(dao.getAllRegistrations().isEmpty());

        dao.add(10, 20, "CONFIRMED");
        dao.add(11, 21, "WAITLISTED");

        List<Registration> registrations = dao.getAllRegistrations();

        assertEquals(2, registrations.size());
        assertEquals(10, registrations.get(0).getConferenceId());
        assertEquals(20, registrations.get(0).getUserId());
        assertEquals("CONFIRMED", registrations.get(0).getStatus());
        assertEquals(11, registrations.get(1).getConferenceId());
        assertEquals(21, registrations.get(1).getUserId());
        assertEquals("WAITLISTED", registrations.get(1).getStatus());
    }

    @Test
    void managerChecksConferenceCapacity() throws SQLException {
        assertEquals(2, dao.getAvailableSpots(10));

        dao.add(10, 20, "CONFIRMED");
        assertEquals(1, dao.getAvailableSpots(10));

        dao.add(10, 21, "CONFIRMED");
        assertEquals(0, dao.getAvailableSpots(10));

        dao.add(10, 22, "WAITLISTED");
        assertEquals(0, dao.getAvailableSpots(10));

        assertThrows(SQLException.class, () -> dao.getAvailableSpots(999));
    }
}
