package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

class FileServiceTest {
    private final FileService files = new FileService();

    @Test
    void savedObjectIsLoadedBack() throws Exception {
        TreeMap<String, Integer> map = new TreeMap<>();
        map.put("div", 3);
        map.put("a", 7);
        Path file = Files.createTempFile("tags", ".ser");
        file.toFile().deleteOnExit();
        files.saveObject(map, file.toString());
        assertEquals(map, files.loadObject(file.toString()));
    }

    @Test
    void siblingPathAddsSuffixBeforeExtension() {
        assertEquals(Path.of("data", "1_encrypted.txt").toString(),
                files.siblingPath(Path.of("data", "1.txt").toString(), "_encrypted"));
        assertEquals("notes_decrypted", files.siblingPath("notes", "_decrypted"));
    }

    @Test
    void readLinesKeepsUtf8() throws IOException {
        Path file = Files.createTempFile("lines", ".txt");
        file.toFile().deleteOnExit();
        Files.writeString(file, "Привіт світ\nКіт\n");
        assertEquals(java.util.List.of("Привіт світ", "Кіт"), files.readLines(file.toString()));
    }
}
