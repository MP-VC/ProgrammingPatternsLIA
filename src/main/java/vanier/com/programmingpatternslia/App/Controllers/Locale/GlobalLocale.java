package vanier.com.programmingpatternslia.App.Controllers.Locale;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class GlobalLocale {
    private static final ObjectProperty<Locale> currentLocale =
            new SimpleObjectProperty<>(Locale.CANADA);

    private static final Map<String, Locale> languages = new LinkedHashMap<>();

    static {
        languages.put("English", Locale.CANADA);
        languages.put("Français", Locale.CANADA_FRENCH);
    }

    public static Locale getCurrentLocale() {
        return currentLocale.get();
    }

    public static void setCurrentLocale(Locale locale) {
        currentLocale.set(locale);
    }

    public static Map<String, Locale> getLanguages() {
        return languages;
    }

    public static ObjectProperty<Locale> currentLocaleProperty() {
        return currentLocale;
    }
}