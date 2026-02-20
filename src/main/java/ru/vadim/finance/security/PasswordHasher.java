package ru.vadim.finance.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Простой хэш пароля (SHA-256 + соль).
 * Для учебного проекта достаточно, но для продакшена лучше использовать bcrypt/argon2.
 */
public final class PasswordHasher {

    private static final SecureRandom RND = new SecureRandom();

    private PasswordHasher() {}

    public static String hash(String password, String saltBase64) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(Base64.getDecoder().decode(saltBase64));
            md.update(password.getBytes(StandardCharsets.UTF_8));
            byte[] digest = md.digest();
            return Base64.getEncoder().encodeToString(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Не удалось захэшировать пароль", e);
        }
    }

    public static String newSaltBase64() {
        byte[] salt = new byte[16];
        RND.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
}
