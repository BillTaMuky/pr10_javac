package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** шифрування / дешифрування через FilterOutputStream / FilterInputStream. */
public class CaesarCipher {
    private static final Logger log = LogManager.getLogger(CaesarCipher.class);
    private final FileService files;

    public CaesarCipher(FileService files) {
        this.files = files;
    }

    public long encrypt(String inPath, String outPath, char key) throws IOException {
        if ((key & 0xFF) == 0) {
            log.warn("Ключ '{}' дає нульовий зсув - файл не зміниться", key);
        }
        try (InputStream in = files.openInput(inPath);
             OutputStream out = new CaesarOutputStream(files.openOutput(outPath), key)) {
            long bytes = in.transferTo(out);
            log.info("Зашифровано {} байт: {} -> {} (ключ '{}')", bytes, inPath, outPath, key);
            return bytes;
        }
    }

    public long decrypt(String inPath, String outPath, char key) throws IOException {
        try (InputStream in = new CaesarInputStream(files.openInput(inPath), key);
             OutputStream out = files.openOutput(outPath)) {
            long bytes = in.transferTo(out);
            log.info("Розшифровано {} байт: {} -> {} (ключ '{}')", bytes, inPath, outPath, key);
            return bytes;
        }
    }
}
