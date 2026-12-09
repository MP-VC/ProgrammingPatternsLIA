package vanier.com.programmingpatternslia.DataBase.Credential;

import vanier.com.programmingpatternslia.DataBase.DataBaseCore;
import vanier.com.programmingpatternslia.Error.CredentialError;

import java.sql.*;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class CredentialDAO {
    private final String path;

    private CredentialDAO(String path) {
        this.path = path;
    }
    public static CredentialDAO getInstance() {
        return new CredentialDAO(DataBaseCore.getUrl());
    }
    static CredentialDAO forTesting(String url) {
        return new CredentialDAO(url);
    }

    public void createPassword(int u_ID, String email, String password) throws SQLException {
        try (Connection conn = DriverManager.getConnection(path)) {
            createPassword(conn, u_ID, email, password);
        }
    }

    public void createPassword(Connection conn, int u_ID, String email, String password) throws SQLException {
        if (password.length() < 8) throw new CredentialError("Password too short");
        String sql = "INSERT INTO CREDENTIALS (U_ID, Email, Password) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, u_ID);
            pstmt.setString(2, email);
            pstmt.setString(3, makeHashedPassword(password));
            pstmt.executeUpdate();
        }
    }

    public void updatePassword(String email, String password) throws SQLException {
        if(password.length() < 8) throw new CredentialError("Password too short");
        String sql = "UPDATE CREDENTIALS SET Password = ? WHERE Email = ?";
        try (Connection conn = DriverManager.getConnection(path);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            password = makeHashedPassword(password);
            pstmt.setString(1, password);
            pstmt.setString(2, email);
            pstmt.executeUpdate();
        }
    }
    public void updateProfile(int userId, String name, int age, String email, String newPassword) throws SQLException {
        if (!newPassword.isEmpty() && newPassword.length() < 8) throw new CredentialError("Password too short");
        try (Connection conn = DriverManager.getConnection(path)) {
            conn.setAutoCommit(false);
            try (PreparedStatement profile = conn.prepareStatement("UPDATE USER SET FullName = ?, Age = ? WHERE U_ID = ?");
                 PreparedStatement credentials = conn.prepareStatement(
                         "UPDATE CREDENTIALS SET Email = ?, Password = COALESCE(?, Password) WHERE U_ID = ?")) {
                profile.setString(1, name);
                profile.setInt(2, age);
                profile.setInt(3, userId);
                credentials.setString(1, email);
                credentials.setString(2, newPassword.isEmpty() ? null : makeHashedPassword(newPassword));
                credentials.setInt(3, userId);
                if (profile.executeUpdate() != 1 || credentials.executeUpdate() != 1)
                    throw new SQLException("Profile or credentials missing");
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private static final int ITERATIONS = 600_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    public boolean verifyPassword(String email, String password) throws SQLException {
        if (password == null) return false;
        try (Connection conn = DriverManager.getConnection(path)) {
            String stored;
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT Password FROM CREDENTIALS WHERE Email = ?")) {
                stmt.setString(1, email);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) return false;
                    stored = rs.getString("Password");
                }
            }
            if (stored == null) return false;
            if (stored.startsWith("PBKDF2$")) return matchesPassword(password, stored);
            if (!stored.equals("P" + password.hashCode() * 351 + 1000)) return false;
            try (PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE CREDENTIALS SET Password = ? WHERE Email = ? AND Password = ?")) {
                stmt.setString(1, makeHashedPassword(password));
                stmt.setString(2, email);
                stmt.setString(3, stored);
                return stmt.executeUpdate() == 1;
            }
        }
    }

    private String makeHashedPassword(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return "PBKDF2$" + ITERATIONS + "$" + Base64.getEncoder().encodeToString(salt)
                + "$" + Base64.getEncoder().encodeToString(deriveKey(password, salt, ITERATIONS));
    }

    private boolean matchesPassword(String password, String stored) {
        try {
            String[] parts = stored.split("\\$");
            if (parts.length != 4) return false;
            int iterations = Integer.parseInt(parts[1]);
            if (iterations < 1 || iterations > 1_000_000) return false;
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            if (salt.length != 16 || expected.length != 32) return false;
            return MessageDigest.isEqual(expected, deriveKey(password, salt, iterations));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private byte[] deriveKey(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing unavailable", e);
        } finally {
            spec.clearPassword();
        }
    }

    public void updateEmail(int userId, String email) throws SQLException {
        String sql = "UPDATE CREDENTIALS SET Email = ? WHERE U_ID = ?";
        try (Connection conn = DriverManager.getConnection(path);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            pstmt.setInt(2, userId);
            pstmt.executeUpdate();
        }
    }
}