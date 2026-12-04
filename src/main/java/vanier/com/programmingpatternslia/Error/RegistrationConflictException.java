package vanier.com.programmingpatternslia.Error;

/**
 * Thrown when a registration overlaps another registration for the same user on the same day.
 * The registration is not saved.
 */
public class RegistrationConflictException extends RuntimeException {
    /**
     * @param message the text shown in the error dialog, including the conflicting conference
     */
    public RegistrationConflictException(String message) {
        super(message);
    }
}
