package vanier.com.programmingpatternslia.DataBase;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DataBaseCore {
    private static final Logger LOGGER =
            Logger.getLogger(DataBaseCore.class.getName());

    private static final Path DB_PATH = Path.of(
            "src/main/resources/vanier/com/programmingpatternslia/DataBase.db"
    ).toAbsolutePath().normalize();

    private static final String URL = "jdbc:sqlite:" + DB_PATH;

    private static volatile boolean initialize = false;

    public static String getUrl() {
        if (!initialize) StartUp();
        return URL;
    }

    public static boolean isInitialized() {
        return initialize;
    }

    public static Connection getConnection() throws SQLException {
        if (!initialize) StartUp();
        return openConnection();
    }

    private static Connection openConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);

        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            conn.close();
            throw e;
        }

        return conn;
    }

    public static synchronized void StartUp() {
        if (initialize) return;

        try {
            Files.createDirectories(DB_PATH.getParent());

            try (Connection conn = openConnection()) {
                conn.setAutoCommit(false);

                try {
                    executeSqlFile(conn, "schema.sql");
                    migrateUserRoles(conn);
                    //Uncomment this fella below to repopulate seed - Dan
                    //executeSqlFile(conn, "seed.sql");

                    conn.commit();
                    initialize = true;

                    LOGGER.info("Database initialized: " + DB_PATH);

                } catch (IOException | SQLException e) {
                    conn.rollback();
                    throw e;
                }
            }

        } catch (IOException | SQLException e) {
            LOGGER.log(Level.SEVERE, "Database initialization failed", e);
            throw new IllegalStateException(
                    "Database initialization failed", e);
        }
    }

    private static void migrateUserRoles(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT sql FROM sqlite_schema WHERE name = 'USER' COLLATE NOCASE AND type = 'table'")) {
                if (!rs.next() || !rs.getString(1).contains("'PARTICIPANT'")) return;
            }
            stmt.executeUpdate("ALTER TABLE USER RENAME COLUMN Role TO PreviousRole");
            stmt.executeUpdate("ALTER TABLE USER ADD COLUMN Role TEXT NOT NULL DEFAULT 'USER' CHECK(Role IN ('ADMIN', 'USER'))");
            stmt.executeUpdate("UPDATE USER SET Role = 'ADMIN' WHERE PreviousRole = 'ADMIN'");
            stmt.executeUpdate("ALTER TABLE USER DROP COLUMN PreviousRole");
        }
    }

    private static void executeSqlFile(Connection conn, String filename)
            throws IOException, SQLException {

        Path path = Path.of(filename).toAbsolutePath().normalize();

        String sql = Files.readString(path, StandardCharsets.UTF_8)
                .replaceAll("(?s)/\\*.*?\\*/", "");

        try (Statement stmt = conn.createStatement()) {
            for (String part : sql.split(";")) {
                if (!part.isBlank()) {
                    stmt.execute(part.trim());
                }
            }
        }

        LOGGER.info("Executed SQL file: " + path);
    }
}