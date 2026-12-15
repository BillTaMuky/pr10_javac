package org.example;

import java.util.Scanner;

/** Завдання 1. Зміна значення рядка через рефлексію. */
public class ReflectionDemo {
    private static final String DEFAULT_REPLACEMENT = "Змінено рефлексією";

    private final StringMutator mutator = new StringMutator();
    private final Scanner in;

    public ReflectionDemo(Scanner in) {
        this.in = in;
    }

    public static void main(String[] args) {
        new ReflectionDemo(new Scanner(System.in)).run();
    }

    public void run() {
        System.out.println("Тип поля String.value у цій JVM: " + mutator.valueFieldType());

        System.out.println("\n 1. Рядок, створений як літерал");
        String literal = "Hello, World!";
        String sameLiteral = "Hello, World!"; // той самий об'єкт із пулу рядків
        mutate(literal);
        System.out.println("Інша змінна з тим самим літералом: \"" + sameLiteral + "\"");
        System.out.println("literal == sameLiteral: " + (literal == sameLiteral));

        System.out.println("\n 2. Рядок, введений з клавіатури");
        System.out.print("Введіть рядок: ");
        String typed = in.nextLine();
        mutate(typed);
    }

    private void mutate(String target) {
        String replacement = askReplacement();
        int identity = System.identityHashCode(target);

        System.out.println("До зміни:    \"" + target + "\" (довжина " + target.length() + ")");
        mutator.replace(target, replacement);
        System.out.println("Після зміни: \"" + target + "\" (довжина " + target.length() + ")");
        System.out.println("Той самий об'єкт: " + (identity == System.identityHashCode(target)));
    }

    private String askReplacement() {
        System.out.print("Нове значення (Enter - \"" + DEFAULT_REPLACEMENT + "\"): ");
        String line = in.hasNextLine() ? in.nextLine() : "";
        return line.isEmpty() ? DEFAULT_REPLACEMENT : line;
    }
}
