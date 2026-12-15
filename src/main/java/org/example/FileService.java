package org.example;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Уся робота з файлами винесена в окремий клас. */
public class FileService {
    private static final Logger log = LogManager.getLogger(FileService.class);

    public List<String> readLines(String path) throws IOException {
        log.debug("Читання рядків з {}", path);
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
                log.trace("Прочитано рядок: {}", line);
            }
        }
        log.info("Прочитано {} рядків з {}", lines.size(), path);
        return lines;
    }

    public InputStream openInput(String path) throws IOException {
        log.debug("Відкриття на читання: {}", path);
        return new BufferedInputStream(new FileInputStream(path));
    }

    public OutputStream openOutput(String path) throws IOException {
        log.debug("Відкриття на запис: {}", path);
        return new BufferedOutputStream(new FileOutputStream(path));
    }

    public void saveObject(Serializable object, String path) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(path)))) {
            out.writeObject(object);
        }
        log.info("Об'єкт {} збережено у {}", object.getClass().getSimpleName(), path);
    }

    public Object loadObject(String path) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(path)))) {
            Object obj = in.readObject();
            log.info("Об'єкт {} завантажено з {}", obj.getClass().getSimpleName(), path);
            return obj;
        }
    }

    public String siblingPath(String path, String suffix) {
        Path p = Paths.get(path);
        String name = p.getFileName().toString();
        int dot = name.lastIndexOf('.');
        String newName = (dot > 0)
                ? name.substring(0, dot) + suffix + name.substring(dot)
                : name + suffix;
        Path parent = p.getParent();
        return (parent == null) ? newName : parent.resolve(newName).toString();
    }
}
