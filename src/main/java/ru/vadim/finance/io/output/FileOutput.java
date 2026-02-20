package ru.vadim.finance.io.output;

import ru.vadim.finance.io.Output;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Вывод в файл (добавлением в конец).
 */
public final class FileOutput implements Output {

    private final Path path;

    public FileOutput(Path path) {
        this.path = path;
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            if (!Files.exists(path)) {
                Files.createFile(path);
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Не удалось подготовить файл для вывода: " + e.getMessage(), e);
        }
    }

    @Override
    public void print(String s) {
        append(s);
    }

    @Override
    public void println(String s) {
        append(s + System.lineSeparator());
    }

    private void append(String s) {
        try {
            Files.writeString(path, s, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new IllegalArgumentException("Не удалось записать в файл: " + e.getMessage(), e);
        }
    }
}
