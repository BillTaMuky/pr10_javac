package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

class TagFrequencyTest {
    private final TagFrequency tags = new TagFrequency();

    @Test
    void countsOpeningTagsCaseInsensitive() {
        TreeMap<String, Integer> r = tags.countInHtml(
                "<HTML><body><div><p>1</p><P>2</P></div><div></div><br/></body></html>");
        assertEquals(Map.of("html", 1, "body", 1, "div", 2, "p", 2, "br", 1), r);
    }

    @Test
    void sortsByNameAndByFrequency() {
        Map<String, Integer> map = Map.of("div", 5, "a", 2, "p", 2, "html", 1);
        List<String> byName = tags.sortedByName(map).stream().map(Map.Entry::getKey).toList();
        List<String> byFreq = tags.sortedByFrequency(map).stream().map(Map.Entry::getKey).toList();
        assertEquals(List.of("a", "div", "html", "p"), byName);
        assertEquals(List.of("html", "a", "p", "div"), byFreq);
    }
}
