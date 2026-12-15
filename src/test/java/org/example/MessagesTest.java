package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;

import org.junit.jupiter.api.Test;

class MessagesTest {

    private static Set<String> keys(Locale locale) {
        return ResourceBundle.getBundle("location.messages", locale,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES))
                .keySet();
    }

    @Test
    void allLanguagesHaveSameKeys() {
        Set<String> base = keys(Messages.SUPPORTED.get(0));
        for (Locale locale : Messages.SUPPORTED) {
            assertEquals(base, keys(locale), "keys differ for " + locale);
        }
    }

    @Test
    void switchingLocaleChangesText() {
        Messages msg = new Messages(Locale.forLanguageTag("uk"));
        assertEquals("Вихід", msg.get("menu.exit"));
        msg.setLocale(Locale.ENGLISH);
        assertEquals("Exit", msg.get("menu.exit"));
        msg.setLocale(Locale.GERMAN);
        assertEquals("Beenden", msg.get("menu.exit"));
        assertEquals(Locale.GERMAN, msg.getLocale());
    }

    @Test
    void unsupportedLocaleFallsBackToUkrainian() {
        Messages msg = new Messages(Locale.JAPANESE);
        assertEquals("Вихід", msg.get("menu.exit"));
        assertEquals("uk", msg.getLocale().getLanguage());
    }

    @Test
    void argumentsAreFormatted() {
        Messages msg = new Messages(Locale.ENGLISH);
        assertEquals("Encrypted: out.txt (42 bytes)", msg.get("encrypt.done", "out.txt", 42L));
    }

    @Test
    void yesAnswerDependsOnLanguage() {
        Messages msg = new Messages(Locale.forLanguageTag("uk"));
        assertTrue(msg.isYes("Так"));
        assertFalse(msg.isYes("ja"));
        msg.setLocale(Locale.GERMAN);
        assertTrue(msg.isYes("ja"));
    }
}
