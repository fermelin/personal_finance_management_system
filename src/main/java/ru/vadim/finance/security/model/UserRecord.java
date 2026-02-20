package ru.vadim.finance.security.model;

/**
 * Запись пользователя для хранения в users.json.
 */
public class UserRecord {
    public String login;
    public String saltBase64;
    public String passwordHashBase64;

    public UserRecord() {}

    public UserRecord(String login, String saltBase64, String passwordHashBase64) {
        this.login = login;
        this.saltBase64 = saltBase64;
        this.passwordHashBase64 = passwordHashBase64;
    }
}
