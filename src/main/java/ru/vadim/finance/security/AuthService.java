package ru.vadim.finance.security;

import ru.vadim.finance.persistence.FileStore;
import ru.vadim.finance.security.model.UserRecord;
import ru.vadim.finance.security.model.UserRegistry;
import ru.vadim.finance.util.InputValidator;

import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

/**
 * Регистрация и авторизация пользователей.
 */
public final class AuthService {

    private final FileStore store;
    private String currentLogin;

    public AuthService(FileStore store) {
        this.store = Objects.requireNonNull(store);
    }

    public boolean isLoggedIn() {
        return currentLogin != null;
    }

    public String currentLogin() {
        if (currentLogin == null) throw new IllegalStateException("Пользователь не авторизован.");
        return currentLogin;
    }

    /**
     * Регистрация нового пользователя (логин должен быть уникальным).
     */
    public void register(String login, String password) {
        InputValidator.requireLogin(login);
        InputValidator.requirePassword(password);

        UserRegistry reg = loadRegistry();
        if (findUser(reg, login).isPresent()) {
            throw new IllegalArgumentException("Пользователь уже существует: " + login);
        }

        String salt = PasswordHasher.newSaltBase64();
        String hash = PasswordHasher.hash(password, salt);
        reg.users.add(new UserRecord(login, salt, hash));

        store.writeJson(store.usersFile(), reg);
    }

    /**
     * Вход по логину и паролю.
     */
    public void login(String login, String password) {
        InputValidator.requireLogin(login);
        InputValidator.requirePassword(password);

        UserRegistry reg = loadRegistry();
        UserRecord user = findUser(reg, login)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден: " + login));

        String hash = PasswordHasher.hash(password, user.saltBase64);
        if (!hash.equals(user.passwordHashBase64)) {
            throw new IllegalArgumentException("Неверный пароль.");
        }
        currentLogin = login;
    }

    public void logout() {
        currentLogin = null;
    }

    public boolean userExists(String login) {
        return findUser(loadRegistry(), login).isPresent();
    }

    private UserRegistry loadRegistry() {
        Path file = store.usersFile();
        return store.readJson(file, UserRegistry.class, new UserRegistry());
    }

    private Optional<UserRecord> findUser(UserRegistry reg, String login) {
        return reg.users.stream().filter(u -> u.login.equals(login)).findFirst();
    }
}
