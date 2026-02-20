package ru.vadim.finance;

import ru.vadim.finance.cli.CommandLoop;
import ru.vadim.finance.io.Output;
import ru.vadim.finance.io.OutputRouter;
import ru.vadim.finance.io.output.ConsoleOutput;
import ru.vadim.finance.persistence.FileStore;
import ru.vadim.finance.security.AuthService;
import ru.vadim.finance.service.FinanceService;

import java.nio.file.Path;
import java.util.Scanner;

/**
 * Точка входа приложения.
 */
public final class App {

    public static void main(String[] args) {
        Path dataDir = FileStore.resolveDataDir();

        FileStore fileStore = new FileStore(dataDir);
        AuthService authService = new AuthService(fileStore);
        FinanceService financeService = new FinanceService(fileStore, authService);

        OutputRouter outputRouter = new OutputRouter(new ConsoleOutput());
        Output out = outputRouter;

        try (Scanner scanner = new Scanner(System.in)) {
            new CommandLoop(scanner, out, outputRouter, authService, financeService).run();
        }
    }
}
