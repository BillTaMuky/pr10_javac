package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class LongestLineFinderTest {
    private final LongestLineFinder finder = new LongestLineFinder();

    @Test
    void countsWordsIgnoringExtraSpaces() {
        assertEquals(5, LongestLineFinder.countWords("   чотири    п'ять   шість   сім  вісім "));
        assertEquals(0, LongestLineFinder.countWords("   "));
    }

    @Test
    void findsLineWithMostWords() {
        List<String> lines = List.of("один два три", "", "а б в г д", "ранок день вечір ніч доба");
        assertEquals("а б в г д", finder.find(lines).get()); // перший з 5 словами
    }

    @Test
    void emptyListGivesEmptyResult() {
        assertTrue(finder.find(List.of()).isEmpty());
    }
}
