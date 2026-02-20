package ru.vadim.finance.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Утилиты для работы с файлами приложения.
 */
public final class FileStore {

    private static final String PROPS = "app.properties";

    private final Path dataDir;
    private final ObjectMapper mapper;

    public FileStore(Path dataDir) {
        this.dataDir = dataDir;
        this.mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось создать папку данных: " + dataDir, e);
        }
    }

    public Path dataDir() {
        return dataDir;
    }

    public ObjectMapper mapper() {
        return mapper;
    }

    public Path usersFile() {
        return dataDir.resolve("users.json");
    }

    public Path walletFile(String login) {
        return dataDir.resolve("wallet_" + login + ".json");
    }

    /**
     * Читает data.dir из resources/app.properties. Если файла нет, используется папка "data".
     */
    public static Path resolveDataDir() {
        Properties props = new Properties();
        try (InputStream is = FileStore.class.getClassLoader().getResourceAsStream(PROPS)) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException ignored) {}

        String dir = props.getProperty("data.dir", "data");
        return Path.of(dir);
    }

    public <T> T readJson(Path file, Class<T> type, T fallback) {
        if (!Files.exists(file)) return fallback;
        try {
            return mapper.readValue(file.toFile(), type);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать файл: " + file + " (" + e.getMessage() + ")", e);
        }
    }

    public void writeJson(Path file, Object value) {
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            mapper.writeValue(file.toFile(), value);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось записать файл: " + file + " (" + e.getMessage() + ")", e);
        }
    }
}
