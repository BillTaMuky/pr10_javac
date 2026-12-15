package org.example;

import java.io.IOException;
import java.net.URI;
import java.util.*;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Консольне меню з логуванням та локалізацією. */
public class ConsoleUI {
    private static final Logger log = LogManager.getLogger(ConsoleUI.class);

    private final Scanner scanner = new Scanner(System.in);
    private final FileService files = new FileService();
    private final LongestLineFinder finder = new LongestLineFinder();
    private final CaesarCipher cipher = new CaesarCipher(files);
    private final TagFrequency tags = new TagFrequency();
    private final Messages msg;

    public ConsoleUI(Messages msg) {
        this.msg = msg;
    }

    public void run() {
        while (true) {
            printMenu();
            String choice;
            try {
                choice = ask(msg.get("prompt.choice"));
            } catch (NoSuchElementException e) {
                log.warn("Вхідний потік закрито, завершення роботи");
                return;
            }
            log.debug("Вибрано пункт меню: '{}'", choice);
            try {
                switch (choice) {
                    case "1" -> task1();
                    case "2" -> encrypt();
                    case "3" -> decrypt();
                    case "4" -> task4();
                    case "5" -> loadTagResults();
                    case "6" -> chooseLanguage();
                    case "0" -> {
                        System.out.println(msg.get("bye"));
                        return;
                    }
                    default -> {
                        log.warn("Невідомий пункт меню: '{}'", choice);
                        System.out.println(msg.get("error.menu"));
                    }
                }
            } catch (IOException e) {
                log.error("Помилка файлу/мережі у пункті {}", choice, e);
                System.out.println(msg.get("error.io", describe(e)));
            } catch (IllegalArgumentException e) {
                log.warn("Некоректне введення: {}", e.getMessage());
                System.out.println(msg.get("error.input", e.getMessage()));
            } catch (ClassNotFoundException e) {
                log.error("Невідомий клас у файлі", e);
                System.out.println(msg.get("error.class"));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Операцію перервано");
                System.out.println(msg.get("error.interrupted"));
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println(msg.get("menu.title"));
        System.out.println("1 - " + msg.get("menu.longest"));
        System.out.println("2 - " + msg.get("menu.encrypt"));
        System.out.println("3 - " + msg.get("menu.decrypt"));
        System.out.println("4 - " + msg.get("menu.tags"));
        System.out.println("5 - " + msg.get("menu.loadTags"));
        System.out.println("6 - " + msg.get("menu.language", Messages.nativeName(msg.getLocale())));
        System.out.println("0 - " + msg.get("menu.exit"));
    }

    private String ask(String prompt) {
        System.out.print(prompt + " ");
        return scanner.nextLine().trim();
    }

    private String askNonEmpty(String prompt) {
        String s = ask(prompt);
        if (s.isEmpty()) {
            throw new IllegalArgumentException(msg.get("error.empty"));
        }
        return s;
    }

    private char askKey() {
        String s = askNonEmpty(msg.get("prompt.key"));
        if (s.length() > 1) {
            log.warn("Введено {} символів як ключ, використано лише перший", s.length());
        }
        return s.charAt(0);
    }

    /** Повідомлення винятку для користувача: для FileNotFoundException - ім'я файлу. */
    private static String describe(IOException e) {
        return e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    }

    private void task1() throws IOException {
        String path = askNonEmpty(msg.get("prompt.file"));
        List<String> lines = files.readLines(path);
        Optional<String> best = finder.find(lines);
        if (best.isEmpty()) {
            System.out.println(msg.get("longest.empty"));
        } else {
            System.out.println(msg.get("longest.words", LongestLineFinder.countWords(best.get())));
            System.out.println(msg.get("longest.line", best.get()));
        }
    }

    private void encrypt() throws IOException {
        String path = askNonEmpty(msg.get("prompt.encryptFile"));
        char key = askKey();
        String out = files.siblingPath(path, "_encrypted");
        long bytes = cipher.encrypt(path, out, key);
        System.out.println(msg.get("encrypt.done", out, bytes));
    }

    private void decrypt() throws IOException {
        String path = askNonEmpty(msg.get("prompt.decryptFile"));
        char key = askKey();
        String out = files.siblingPath(path, "_decrypted");
        long bytes = cipher.decrypt(path, out, key);
        System.out.println(msg.get("decrypt.done", out, bytes));
    }

    private void task4() throws IOException, InterruptedException {
        String url = askNonEmpty(msg.get("prompt.url"));
        URI uri = URI.create(url);
        if (uri.getScheme() == null || !(uri.getScheme().equals("http") || uri.getScheme().equals("https"))) {
            throw new IllegalArgumentException(msg.get("error.url"));
        }
        TreeMap<String, Integer> result = tags.count(url);
        printTags(result);

        String save = ask(msg.get("prompt.save"));
        if (msg.isYes(save)) {
            String path = askNonEmpty(msg.get("prompt.savePath"));
            files.saveObject(result, path);
            System.out.println(msg.get("save.done", path));
        }
    }

    @SuppressWarnings("unchecked")
    private void loadTagResults() throws IOException, ClassNotFoundException {
        String path = askNonEmpty(msg.get("prompt.loadPath"));
        Object obj = files.loadObject(path);
        if (!(obj instanceof Map)) {
            throw new IllegalArgumentException(msg.get("error.notTags"));
        }
        printTags((Map<String, Integer>) obj);
    }

    private void printTags(Map<String, Integer> map) {
        System.out.println("\n" + msg.get("tags.byName"));
        for (Map.Entry<String, Integer> e : tags.sortedByName(map)) {
            System.out.println(e.getKey() + ": " + e.getValue());
        }
        System.out.println("\n" + msg.get("tags.byFrequency"));
        for (Map.Entry<String, Integer> e : tags.sortedByFrequency(map)) {
            System.out.println(e.getKey() + ": " + e.getValue());
        }
    }

    private void chooseLanguage() {
        System.out.println(msg.get("lang.title"));
        List<Locale> locales = Messages.SUPPORTED;
        for (int i = 0; i < locales.size(); i++) {
            System.out.println((i + 1) + " - " + Messages.nativeName(locales.get(i)));
        }
        String line = ask(msg.get("prompt.choice"));
        int index;
        try {
            index = Integer.parseInt(line) - 1;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(msg.get("error.number", line));
        }
        if (index < 0 || index >= locales.size()) {
            throw new IllegalArgumentException(msg.get("error.number", line));
        }
        msg.setLocale(locales.get(index));
        log.info("Мову інтерфейсу змінено на {}", msg.getLocale());
        System.out.println(msg.get("lang.changed", Messages.nativeName(msg.getLocale())));
    }
}
