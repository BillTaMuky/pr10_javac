package org.example;

import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import java.util.Objects;

/**
 Змінює вміст уже створеного об'єкта String через рефлексію,
 (через доступ до закритого поля value класу String)
 */
public class StringMutator {
    private final Field value;
    private final Field coder;      // null для JDK 8
    private final Field hash;
    private final Field hashIsZero;

    public StringMutator() {
        try {
            value = open("value");
            hash = open("hash");
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException("Невідома реалізація класу String", e);
        } catch (InaccessibleObjectException e) {
            throw new IllegalStateException(
                    "Немає доступу до java.lang.String. Запустіть JVM з опцією "
                            + "--add-opens java.base/java.lang=ALL-UNNAMED", e);
        }
        coder = openOptional("coder");
        hashIsZero = openOptional("hashIsZero");
    }

    // Тип поля value у поточній JVM: char[] або byte[].
    public String valueFieldType() {
        return value.getType().getSimpleName();
    }

    // Замінює вміст target на вміст replacement (сам об'єкт target лишається тим самим).
    public void replace(String target, String replacement) {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(replacement, "replacement");
        try {
            if (value.getType() == char[].class) {
                // JDK 8: private final char[] value
                value.set(target, replacement.toCharArray());
            } else {
                // JDK 9+: private final byte[] value + byte coder
                byte[] bytes = ((byte[]) value.get(replacement)).clone();
                value.set(target, bytes);
                coder.set(target, coder.get(replacement));
            }
            // кешований хеш більше не відповідає вмісту - скидаємо його
            hash.setInt(target, 0);
            if (hashIsZero != null) {
                hashIsZero.setBoolean(target, false);
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Не вдалося змінити рядок", e);
        }
    }

    private static Field open(String name) throws NoSuchFieldException {
        Field field = String.class.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static Field openOptional(String name) {
        try {
            return open(name);
        } catch (NoSuchFieldException e) {
            return null;
        }
    }
}
