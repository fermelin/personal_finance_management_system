package ru.vadim.finance.persistence;

import ru.vadim.finance.model.Wallet;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Загрузка/сохранение кошелька в файл.
 */
public final class WalletRepository {

    private final FileStore store;

    public WalletRepository(FileStore store) {
        this.store = Objects.requireNonNull(store);
    }

    public Wallet load(String login) {
        Path file = store.walletFile(login);
        return store.readJson(file, Wallet.class, new Wallet());
    }

    public void save(String login, Wallet wallet) {
        Path file = store.walletFile(login);
        store.writeJson(file, wallet);
    }
}
