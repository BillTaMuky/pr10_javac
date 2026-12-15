package org.example;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import org.junit.jupiter.api.Test;

class CaesarCipherTest {
    private final CaesarCipher cipher = new CaesarCipher(new FileService());

    private static Path temp(byte[] content) throws IOException {
        Path file = Files.createTempFile("caesar", ".txt");
        file.toFile().deleteOnExit();
        Files.write(file, content);
        return file;
    }

    @Test
    void decryptRestoresOriginal() throws IOException {
        byte[] original = new byte[256 * 20];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) i;
        }
        Path src = temp(original), enc = temp(new byte[0]), dec = temp(new byte[0]);
        assertEquals(original.length, cipher.encrypt(src.toString(), enc.toString(), 'K'));
        cipher.decrypt(enc.toString(), dec.toString(), 'K');
        assertFalse(Arrays.equals(original, Files.readAllBytes(enc)));
        assertArrayEquals(original, Files.readAllBytes(dec));
    }

    @Test
    void cyrillicTextAndKeyWork() throws IOException {
        byte[] original = "Привіт світ\nHello, World!".getBytes();
        Path src = temp(original), enc = temp(new byte[0]), dec = temp(new byte[0]);
        cipher.encrypt(src.toString(), enc.toString(), 'Ж');
        cipher.decrypt(enc.toString(), dec.toString(), 'Ж');
        assertArrayEquals(original, Files.readAllBytes(dec));
    }

    @Test
    void wrongKeyDoesNotRestore() throws IOException {
        byte[] original = "secret".getBytes();
        Path src = temp(original), enc = temp(new byte[0]), dec = temp(new byte[0]);
        cipher.encrypt(src.toString(), enc.toString(), 'K');
        cipher.decrypt(enc.toString(), dec.toString(), 'Z');
        assertFalse(Arrays.equals(original, Files.readAllBytes(dec)));
    }

    @Test
    void missingFileThrows() {
        assertThrows(FileNotFoundException.class,
                () -> cipher.encrypt("no-such-file.txt", "out.txt", 'K'));
    }
}
