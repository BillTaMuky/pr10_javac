package org.example;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

/**
    Локалізовані рядки інтерфейсу.
    Файли лежать у resources/location: messages.properties (українська, базовий),
    messages_en.properties, messages_de.properties.
 */
public class Messages {
    private static final String BUNDLE = "location.messages";
    // без fallback на мову системи: якщо файлу для мови немає - береться базовий
    private static final ResourceBundle.Control CONTROL =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    public static final List<Locale> SUPPORTED = List.of(
            Locale.forLanguageTag("uk"), Locale.ENGLISH, Locale.GERMAN);

    private ResourceBundle bundle;

    public Messages(Locale locale) {
        setLocale(locale);
    }

    public void setLocale(Locale locale) {
        bundle = ResourceBundle.getBundle(BUNDLE, locale, CONTROL);
    }

    public Locale getLocale() {
        return SUPPORTED.stream()
                .filter(l -> l.getLanguage().equals(bundle.getLocale().getLanguage()))
                .findFirst()
                .orElse(SUPPORTED.get(0)); // базовий файл - українська
    }

    public String get(String key, Object... args) {
        String pattern = bundle.getString(key);
        return args.length == 0 ? pattern : String.format(getLocale(), pattern, args);
    }

    // Відповідь «так» поточною мовою (yes.words містить варіанти через кому).
    public boolean isYes(String answer) {
        return Arrays.stream(get("yes.words").split(","))
                .anyMatch(w -> w.trim().equalsIgnoreCase(answer.trim()));
    }

    // Назва мови її ж мовою
    public static String nativeName(Locale locale) {
        String name = locale.getDisplayLanguage(locale);
        return name.substring(0, 1).toUpperCase(locale) + name.substring(1);
    }
}
