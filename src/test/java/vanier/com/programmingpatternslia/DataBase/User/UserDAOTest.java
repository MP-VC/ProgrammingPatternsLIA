package vanier.com.programmingpatternslia.DataBase.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vanier.com.programmingpatternslia.Model.User;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class UserDAOTest {
    @TempDir
    Path directory;
    private UserDAO dao;
    private String url;
    @BeforeEach
    void setUp() throws SQLException {
        url = "jdbc:sqlite:" + directory.resolve("registration-test.db");
        dao = UserDAO.forTesting(url);
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");

            stmt.execute("CREATE TABLE USER (" +
                    "U_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "FullName TEXT NOT NULL," +
                    "Age INTEGER," +
                    "Role TEXT NOT NULL DEFAULT 'USER' CHECK(Role IN ('ADMIN', 'USER')))");
            stmt.execute("CREATE TABLE IF NOT EXISTS CREDENTIALS (" +
                    "Cred_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "U_ID INTEGER UNIQUE, " +
                    "Email TEXT UNIQUE NOT NULL, " +
                    "Password TEXT NOT NULL, " +
                    "FOREIGN KEY (U_ID) REFERENCES USER(U_ID) ON DELETE CASCADE)");
            stmt.execute(
                "INSERT INTO USER (FullName, Age, Role) " +
                    "VALUES ('John Doe', 20, 'USER')");
        }
    }

    @Test
    void createUser() throws SQLException {
        assertDoesNotThrow(() -> dao.createUser("John Doe", 20, "USER"));
        assertDoesNotThrow(() -> dao.createUser("Jane Doe", 20, "ADMIN"));
        assertNotNull(dao.getUserById(1));
        assertNotNull(dao.getUserById(2));
    }

    @Test
    void getUserByEmail() throws SQLException{
        String sql = "INSERT INTO CREDENTIALS (U_ID, Email, Password) VALUES (1, 'Johndoe@email.com', 'password')";
        try (Connection conn = DriverManager.getConnection(url);
        Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
        User user = dao.getUserByEmail("Johndoe@email.com");
        assertNotNull(user);
        assertEquals("John Doe", user.getFullName());
    }

    @Test
    void getUserById() throws SQLException{
        assertNotNull(dao.getUserById(1));
    }

    @Test
    void updateUser() {
        assertDoesNotThrow(() ->dao.updateUser(new User(1,"Joe Doe", 50,"ADMIN")));
    }

    @Test
    void deleteUser() {
        assertDoesNotThrow(() ->dao.deleteUser(1));
    }

    @Test
    void deletingUserRemovesRegistrationsAndFreesSeat() throws Exception {
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {
            for (String sql : java.nio.file.Files.readString(Path.of("schema.sql")).split(";")) {
                if (!sql.isBlank()) stmt.execute(sql);
            }
            stmt.execute("INSERT INTO USER VALUES (2, 'Other User', 20, 'USER')");
            stmt.execute("INSERT INTO CREDENTIALS (U_ID, Email, Password) VALUES (1, 'delete@example.com', 'test')");
            stmt.execute("INSERT INTO CONFERENCE VALUES (1, 'Test', 2, '2099-01-01', '09:00', '10:00', 'Room')");
            stmt.execute("INSERT INTO REGISTRATION (C_ID, U_ID, Status) VALUES (1, 1, 'CONFIRMED'), (1, 2, 'CONFIRMED')");
        }
        var registrations = vanier.com.programmingpatternslia.DataBase.Registration.RegistrationDAO.forTesting(url);
        assertEquals(0, registrations.getAvailableSpots(1));

        dao.deleteUser(1);

        assertEquals(1, registrations.getAvailableSpots(1));
        assertTrue(registrations.findByUser(1).isEmpty());
        assertEquals(1, registrations.findByUser(2).size());
        assertNull(dao.getEmailByUserId(1));
        assertEquals(1, dao.getAllUsers().size());
        assertNotNull(dao.getUserById(2));
    }
    @Test
    void getAllUsers() throws SQLException{
        assertNotNull(dao.getAllUsers());
        assertEquals(1, dao.getAllUsers().size());
    }
 }