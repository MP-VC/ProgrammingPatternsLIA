package vanier.com.programmingpatternslia.App.Controllers.Locale;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableMap;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

public class GlobalLocale {
    private static final ObjectProperty<Locale> currentLocale =
            new SimpleObjectProperty<>(Locale.CANADA);

    private static final Map<String, Locale> languages = new LinkedHashMap<>();

    private static final ObservableMap<String, String> texts = FXCollections.observableHashMap();

    public static ObservableMap<String, String> getTexts() {
        return texts;
    }

    private static void loadTexts(Locale locale) {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file", locale);
        for (String key : bundle.keySet()) texts.put(key, bundle.getString(key));
    }

    static {
        loadTexts(currentLocale.get());
        currentLocale.addListener((observable, oldLocale, locale) -> loadTexts(locale));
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