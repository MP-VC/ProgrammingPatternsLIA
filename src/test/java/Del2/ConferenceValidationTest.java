package Del2;

import org.junit.jupiter.api.Test;
import vanier.com.programmingpatternslia.App.Application.VerifyConfCredentials;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ConferenceValidationTest {

    @Test
    public void testVerifyConfDate() {
        boolean validDate = VerifyConfCredentials.verifyConfDate("2026-12-04");
        boolean invalidDate = VerifyConfCredentials.verifyConfDate("not-a-date");

        assertTrue(validDate, "A properly formatted date should be valid.");
        assertFalse(invalidDate, "An invalid date string should fail verification.");
    }

    @Test
    public void testVerifyConfTime() {
        boolean validTimes = VerifyConfCredentials.verifyConfTime("09:00", "17:00");

        //Start time after end time
        boolean invalidTimes = VerifyConfCredentials.verifyConfTime("18:00", "09:00");

        assertTrue(validTimes, "Start time before end time should be valid.");
        assertFalse(invalidTimes, "Start time after end time should fail validation.");
    }

    @Test
    public void testVerifyCapacity() {
        boolean validCapacity = VerifyConfCredentials.verifyCapacity("150");
        boolean negativeCapacity = VerifyConfCredentials.verifyCapacity("-10");
        boolean textCapacity = VerifyConfCredentials.verifyCapacity("abc");

        assertTrue(validCapacity, "A positive integer string should be valid capacity.");
        assertFalse(negativeCapacity, "Negative numbers should fail capacity validation.");
        assertFalse(textCapacity, "Alphabetical text should fail capacity validation.");
    }
}
