package vanier.com.programmingpatternslia.DataBase.Conference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vanier.com.programmingpatternslia.Model.Conference;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ConferenceDAOTest {

    @TempDir
    Path directory;

    private ConferenceDAO conferences;

    @BeforeEach
    void setUp() throws SQLException {
        String url = "jdbc:sqlite:" + directory.resolve("conference-test.db");
        conferences = new ConferenceDAO(url);

        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE CONFERENCE (" +
                    "C_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "Title TEXT NOT NULL, " +
                    "Capacity INTEGER NOT NULL, " +
                    "C_Date TEXT NOT NULL, " +
                    "Start_Time TEXT NOT NULL, " +
                    "End_Time TEXT NOT NULL, " +
                    "Location TEXT)");
        }
    }

    @Test
    public void testAddValidConference(){
        Conference c = new Conference("Computer Science Conference", 3, "2026-12-24", "11:05", "12:15", "Vanier College Auditorium");

        conferences.addConference(c);

        assertTrue(conferences.retrieveID("Computer Science Conference") > 0);
    }

    @Test
    public void testRetrieveAll(){
        conferences.addConference(new Conference("Modern Art Conference", 2, "2026-12-17", "19:05", "21:15", null));

        List<Conference> found = conferences.getAllConferences();

        assertFalse(found.isEmpty(), "The list should contain items");
    }

    @Test
    public void testRetriveID(){
        conferences.addConference(new Conference("Medieval History Conference", 2, "2026-12-17", "10:05", "12:15", "Downtown Museum"));

        int id = conferences.retrieveID("Medieval History Conference");

        assertTrue(id > 0, "The ID should be a valid positive number");
    }

    @Test
    public void testUpdateConference(){
        conferences.addConference(new Conference("Archeology Conference", 3, "2026-12-17", "12:45", "14:15", null));

        int id = conferences.retrieveID("Archeology Conference");
        conferences.updateConference(id, "End_Time", "13:15");

        Conference updated = conferences.findByID(id);

        assertEquals("13:15", updated.getEnd_time());
    }

    @Test
    public void testFindById(){
        String title = "Find By Id Conference";
        conferences.addConference(new Conference(title, 3, "2026-12-24", "11:05", "12:15", "Vanier College Auditorium"));

        int id = conferences.retrieveID(title);
        Conference found = conferences.findByID(id);
        Conference expected = new Conference(id, title, 3, "2026-12-24", "11:05", "12:15", "Vanier College Auditorium");

        assertEquals(expected.toString(), found.toString(), "The two conferences should match.");
    }

    @Test
    public void testRemoveConference(){
        conferences.addConference(new Conference("Temporary Conference", 2, "2026-12-17", "10:05", "12:15", "Downtown Museum"));
        int id = conferences.retrieveID("Temporary Conference");

        conferences.removeConference(id);

        assertNull(conferences.findByID(id), "This conference shouldn't exist");
    }
}
