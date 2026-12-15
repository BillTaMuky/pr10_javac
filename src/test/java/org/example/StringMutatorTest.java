package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class StringMutatorTest {
    private final StringMutator mutator = new StringMutator();

    @Test
    void literalIsChangedInStringPool() {
        String a = "literal-for-test";
        String b = "literal-for-test"; // той самий об'єкт із пулу
        mutator.replace(a, "changed");
        assertSame(a, b);
        assertEquals("changed", a);
        assertEquals("changed", b);
    }

    @Test
    void runtimeStringChangesLengthAndContent() {
        String s = new String("short");
        mutator.replace(s, "a much longer replacement");
        assertEquals("a much longer replacement", s);
        assertEquals(25, s.length());
    }

    @Test
    void cyrillicReplacementWorks() {
        String s = new String("latin");
        mutator.replace(s, "Кирилиця ї");
        assertEquals("Кирилиця ї", s);
        assertEquals('ї', s.charAt(s.length() - 1));
    }

    @Test
    void hashCodeIsRecomputed() {
        String s = new String("before");
        s.hashCode(); // хеш кешується
        mutator.replace(s, "after");
        assertEquals("after".hashCode(), s.hashCode());
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> mutator.replace(null, "x"));
        assertThrows(NullPointerException.class, () -> mutator.replace(new String("x"), null));
    }
}
