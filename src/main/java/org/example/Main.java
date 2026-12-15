package org.example;

import java.util.Locale;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Завдання 2-3: програма з лабораторної роботи № 5 з логуванням та вибором мови. */
public class Main {
    private static final Logger log = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("Програму запущено");
        new ConsoleUI(new Messages(Locale.forLanguageTag("uk"))).run();
        log.info("Програму завершено");
    }
}
