package vanier.com.programmingpatternslia.App.Application;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/**
 * Checks conference dates, times, capacity, and whether two schedules overlap.
 */
public class VerifyConfCredentials {

    /**
     * @param date a date in {@code yyyy-MM-dd} form
     * @return {@code true} when the date is today or later
     */
    public static boolean verifyConfDate(String date){
        LocalDate verifyDate;
        try{
            verifyDate = LocalDate.parse(date);

            return !verifyDate.isBefore(LocalDate.now());
        }
        catch (DateTimeParseException e){
            return false;
        }
    }

    /**
     * @param startTime a start time in {@code HH:mm} form
     * @param endTime an end time in {@code HH:mm} form
     * @return {@code true} when both times parse and the end is not before the start
     */
    public static boolean verifyConfTime(String startTime, String endTime){
        try {
            LocalTime start = LocalTime.parse(startTime);
            LocalTime end = LocalTime.parse(endTime);

            return !end.isBefore(start);

        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * Reports whether two conferences occupy the same day and their times cross.
     * Conferences on different days do not conflict. A conference that starts when the other ends does not conflict.
     *
     * @param date the first conference date, {@code yyyy-MM-dd}
     * @param startTime the first conference start, {@code HH:mm}
     * @param endTime the first conference end, {@code HH:mm}
     * @param otherDate the second conference date, {@code yyyy-MM-dd}
     * @param otherStart the second conference start, {@code HH:mm}
     * @param otherEnd the second conference end, {@code HH:mm}
     * @return {@code true} when the conferences are on the same day and their times overlap
     */
    public static boolean schedulesConflict(String date, String startTime, String endTime,
                                            String otherDate, String otherStart, String otherEnd) {
        try {
            if (!LocalDate.parse(date).equals(LocalDate.parse(otherDate))) {
                return false;
            }

            LocalTime start = LocalTime.parse(startTime);
            LocalTime end = LocalTime.parse(endTime);
            LocalTime otherStartTime = LocalTime.parse(otherStart);
            LocalTime otherEndTime = LocalTime.parse(otherEnd);

            return start.isBefore(otherEndTime) && otherStartTime.isBefore(end);
        } catch (DateTimeParseException | NullPointerException e) {
            return false;
        }
    }

    /**
     * @param capacity the capacity typed by the user
     * @return {@code true} when the text is a whole number greater than zero
     */
    public static boolean verifyCapacity(String capacity){
        try {
           int intCapacity = Integer.parseInt(capacity);

            return intCapacity > 0;

        } catch (NumberFormatException e) {
            return false;
        }
    }
}
