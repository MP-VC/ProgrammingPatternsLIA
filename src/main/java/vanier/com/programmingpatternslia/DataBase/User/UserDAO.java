package vanier.com.programmingpatternslia.DataBase.User;

import vanier.com.programmingpatternslia.DataBase.DataBaseCore;
import vanier.com.programmingpatternslia.Error.UserError;
import vanier.com.programmingpatternslia.Model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class UserDAO {
    private final String path;
    private UserDAO(String path) {
        this.path = path;
    }
    public static UserDAO getInstance() {
        return new UserDAO(DataBaseCore.getUrl());
    }
    static UserDAO forTesting(String url) {
        return new UserDAO(url);
    }
    public int createUser(String fullName, int age, String role) throws SQLException {
        try (Connection conn = DriverManager.getConnection(path)) {
            return createUser(conn, fullName, age, role);
        }
    }
    public int createUser(Connection conn, String fullName, int age, String role) throws SQLException {
        if (age < 0 || age > 100 || (!role.equalsIgnoreCase("ADMIN") && !role.equalsIgnoreCase("USER")))
            throw new UserError("Incorrect age or role");
        String sql = "INSERT INTO USER (FullName, Age, Role) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, fullName);
            pstmt.setInt(2, age);
            pstmt.setString(3, role.toUpperCase(java.util.Locale.ROOT));
            pstmt.executeUpdate();
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("Could not get user ID");
    }
    public User getUserByEmail(String email) throws SQLException {
        String sql = "SELECT u.U_ID, u.FullName, u.Age, u.Role FROM USER u INNER JOIN CREDENTIALS c ON u.U_ID = c.U_ID WHERE c.Email = ?";
        User user = null;
        try (Connection conn = DriverManager.getConnection(path);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    user = new User(
                            rs.getInt("U_ID"),
                            rs.getString("FullName"),
                            rs.getInt("Age"),
                            rs.getString("Role")
                    );
                }
            }
        }
        if(user!=null) return user;
        else throw new UserError("User not found");
    }
    public User getUserById(int userId) throws SQLException {
        String sql = "SELECT * FROM USER WHERE U_ID = ?";
        User user = null;
        try (Connection conn = DriverManager.getConnection(path);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    user = new User(
                            rs.getInt("U_ID"),
                            rs.getString("FullName"),
                            rs.getInt("Age"),
                            rs.getString("Role")
                    );
                }
            }
        }
        if(user!=null) return user;
        else throw new UserError("User not found");
    }
    public void updateUser(User user) throws SQLException {
        if (user.getAge() >= 0 && user.getAge() <= 100 && (user.getRole().equalsIgnoreCase("ADMIN") || user.getRole().equalsIgnoreCase("USER"))) {
            String sql = "UPDATE USER SET FullName = ?, Age = ?, Role = ? WHERE U_ID = ?";
            try (Connection conn = DriverManager.getConnection(path);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, user.getFullName());
                pstmt.setInt(2, user.getAge());
                pstmt.setString(3, user.getRole());
                pstmt.setInt(4, user.getUserId());
                pstmt.executeUpdate();
            }
        }
        else throw new UserError("Incorrect age or role");
    }
    public void deleteUser(int userId) throws SQLException {
        String sql = "DELETE FROM USER WHERE U_ID = ?";
        try (Connection conn = DriverManager.getConnection(path);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Enable the schema's cascade delete for registrations and credentials.
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
        }
    }

    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM USER";
        try (Connection conn = DriverManager.getConnection(path);
                Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                 users.add(new User(rs.getInt("U_ID"), rs.getString("FullName"), rs.getInt("Age"), rs.getString("Role")));
            }
        }
        return users;
    }
    public Map<User, String> getAllParticipants() throws SQLException {
        Map<User, String> participants = new LinkedHashMap<>();
        String sql = """
            SELECT u.*, c.Email
            FROM USER u
            JOIN CREDENTIALS c ON u.U_ID = c.U_ID
            WHERE u.Role = ?
            """;
        try (Connection conn = DriverManager.getConnection(path);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "USER");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    User user = new User(
                            rs.getInt("U_ID"),
                            rs.getString("FullName"),
                            rs.getInt("Age"),
                            rs.getString("Role")
                    );
                    participants.put(user, rs.getString("Email"));
                }
            }
        }
        return participants;
    }
    public String getEmailByUserId(int userId) throws SQLException {
        String sql = "SELECT Email FROM CREDENTIALS WHERE U_ID = ?";
        try (Connection conn = DriverManager.getConnection(path);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getString("Email");
            }
        }
        return null;
    }
}