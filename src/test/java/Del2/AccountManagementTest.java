package Del2;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import vanier.com.programmingpatternslia.DataBase.User.UserDAO;
import vanier.com.programmingpatternslia.DataBase.Credential.CredentialDAO;
import vanier.com.programmingpatternslia.Model.User;

import java.sql.SQLException;

class AccountManagementTest {

    @Test
    void testAccountManagement() throws SQLException {
        UserDAO userDAO = UserDAO.getInstance();
        CredentialDAO credentialDAO = CredentialDAO.getInstance();
        String email = "test-" + Math.random() + "@example.com";
        String newEmail = "updated-" + Math.random() + "@example.com";
        int userId = -1;
        try {
            userId = userDAO.createUser("John Doe", 25, "USER");
            credentialDAO.createPassword(userId, email, "password123");
            assertTrue(credentialDAO.verifyPassword(email, "password123"));
            credentialDAO.updateProfile(userId,"John Updated",26,newEmail, "newpassword123");
            User updatedUser = userDAO.getUserByEmail(newEmail);
            assertNotNull(updatedUser);
            assertEquals("John Updated", updatedUser.getFullName());
            assertEquals(26, updatedUser.getAge());
            assertTrue(credentialDAO.verifyPassword(newEmail, "newpassword123"));
            assertFalse(credentialDAO.verifyPassword(email, "password123"));
        } finally {
            if (userId != -1) {
                userDAO.deleteUser(userId);
            }
        }
    }
}