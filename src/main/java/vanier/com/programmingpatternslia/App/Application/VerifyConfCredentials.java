package vanier.com.programmingpatternslia.App.Application;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class VerifyConfCredentials {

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

    public static boolean verifyConfTime(String startTime, String endTime){
        try {
            LocalTime start = LocalTime.parse(startTime);
            LocalTime end = LocalTime.parse(endTime);

            return !end.isBefore(start);

        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public static boolean verifyCapacity(String capacity){
        try {
           int intCapacity = Integer.parseInt(capacity);

            return intCapacity > 0;

        } catch (NumberFormatException e) {
            return false;
        }
    }
}
