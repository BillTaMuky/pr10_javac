package org.example;

import java.util.List;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** рядок з максимальною кількістю слів. */
public class LongestLineFinder {
    private static final Logger log = LogManager.getLogger(LongestLineFinder.class);

    public static int countWords(String line) {
        String trimmed = line.trim();
        return trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
    }

    public Optional<String> find(List<String> lines) {
        String best = null;
        int bestCount = -1;
        for (String line : lines) {
            int count = countWords(line);
            log.trace("{} слів: {}", count, line);
            if (count > bestCount) {
                bestCount = count;
                best = line;
            }
        }
        log.debug("Максимум слів у рядку: {}", bestCount);
        return Optional.ofNullable(best);
    }
}
