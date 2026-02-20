package ru.vadim.finance.cli;

import ru.vadim.finance.io.Output;
import ru.vadim.finance.io.OutputRouter;
import ru.vadim.finance.io.output.FileOutput;
import ru.vadim.finance.security.AuthService;
import ru.vadim.finance.service.FinanceService;
import ru.vadim.finance.util.InputValidator;
import ru.vadim.finance.util.Tokenizer;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * Основной цикл чтения команд пользователя.
 */
public final class CommandLoop {

    private final Scanner scanner;
    private final Output out;
    private final OutputRouter outputRouter;
    private final AuthService auth;
    private final FinanceService finance;

    public CommandLoop(Scanner scanner, Output out, OutputRouter outputRouter, AuthService auth, FinanceService finance) {
        this.scanner = scanner;
        this.out = out;
        this.outputRouter = outputRouter;
        this.auth = auth;
        this.finance = finance;
    }

    /**
     * Запуск бесконечного цикла команд (до exit).
     */
    public void run() {
        out.println("Personal Finance CLI. Введите 'help' для списка команд.");

        boolean running = true;
        while (running) {
            out.print("> ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }

            List<String> args = Tokenizer.tokenize(line);
            if (args.isEmpty()) {
                continue;
            }

            String cmd = args.get(0).toLowerCase();

            try {
                switch (cmd) {
                    case "help" -> printHelp();
                    case "register" -> register(args);
                    case "login" -> login(args);
                    case "logout" -> logout();
                    case "add-category" -> addCategory(args);
                    case "set-budget" -> setBudget(args);
                    case "income" -> addIncome(args);
                    case "expense" -> addExpense(args);
                    case "stats" -> stats();
                    case "stats-categories" -> statsCategories(args);
                    case "output" -> output(args);
                    case "transfer" -> transfer(args);
                    case "exit" -> running = exit();
                    default -> out.println("Неизвестная команда. Введите 'help'.");
                }
            } catch (IllegalArgumentException ex) {
                out.println("Ошибка: " + ex.getMessage());
            } catch (Exception ex) {
                out.println("Непредвиденная ошибка: " + ex.getMessage());
            }
        }
    }

    private void printHelp() {
        out.println("""
                Команды (аргументы можно брать в кавычки):
                  help
                  register <login> <password>
                  login <login> <password>
                  logout
                  add-category <category>
                  set-budget <category> <amount>
                  income <category> <amount> [comment]
                  expense <category> <amount> [comment]
                  stats
                  stats-categories <cat1> <cat2> ...
                  output console
                  output file <path>
                  transfer <toLogin> <amount> [comment]
                  exit
                """);
    }

    private void register(List<String> args) {
        InputValidator.requireArgs(args, 3, "register <login> <password>");
        String login = args.get(1);
        String password = args.get(2);
        auth.register(login, password);
        out.println("Пользователь зарегистрирован: " + login);
    }

    private void login(List<String> args) {
        InputValidator.requireArgs(args, 3, "login <login> <password>");
        String login = args.get(1);
        String password = args.get(2);
        auth.login(login, password);
        finance.loadWalletForCurrentUser();
        out.println("Вход выполнен: " + login);
    }

    private void logout() {
        ensureLoggedIn();
        finance.saveWalletForCurrentUser();
        auth.logout();
        out.println("Вы вышли из аккаунта.");
    }

    private void addCategory(List<String> args) {
        ensureLoggedIn();
        InputValidator.requireArgs(args, 2, "add-category <category>");
        finance.addCategory(args.get(1));
        out.println("Категория добавлена.");
    }

    private void setBudget(List<String> args) {
        ensureLoggedIn();
        InputValidator.requireArgs(args, 3, "set-budget <category> <amount>");
        String category = args.get(1);
        finance.setBudget(category, InputValidator.parseMoney(args.get(2)));
        out.println("Бюджет установлен.");
    }

    private void addIncome(List<String> args) {
        ensureLoggedIn();
        InputValidator.requireArgs(args, 3, "income <category> <amount> [comment]");
        String category = args.get(1);
        var amount = InputValidator.parseMoney(args.get(2));
        String comment = args.size() >= 4 ? args.get(3) : null;
        var warnings = finance.addIncome(category, amount, comment);
        out.println("Доход добавлен.");
        warnings.forEach(out::println);
    }

    private void addExpense(List<String> args) {
        ensureLoggedIn();
        InputValidator.requireArgs(args, 3, "expense <category> <amount> [comment]");
        String category = args.get(1);
        var amount = InputValidator.parseMoney(args.get(2));
        String comment = args.size() >= 4 ? args.get(3) : null;
        var warnings = finance.addExpense(category, amount, comment);
        out.println("Расход добавлен.");
        warnings.forEach(out::println);
    }

    private void stats() {
        ensureLoggedIn();
        out.println(finance.statsText());
    }

    private void statsCategories(List<String> args) {
        ensureLoggedIn();
        InputValidator.requireArgs(args, 2, "stats-categories <cat1> <cat2> ...");
        List<String> categories = args.subList(1, args.size());
        out.println(finance.statsByCategoriesText(categories));
    }

    private void output(List<String> args) {
        InputValidator.requireArgs(args, 2, "output console | output file <path>");
        String mode = args.get(1).toLowerCase();
        switch (mode) {
            case "console" -> {
                outputRouter.setDelegate(new ru.vadim.finance.io.output.ConsoleOutput());
                out.println("Вывод переключён в консоль.");
            }
            case "file" -> {
                InputValidator.requireArgs(args, 3, "output file <path>");
                Path path = Path.of(args.get(2));
                outputRouter.setDelegate(new FileOutput(path));
                out.println("Вывод переключён в файл: " + path.toAbsolutePath());
            }
            default -> throw new IllegalArgumentException("Неизвестный режим вывода: " + mode);
        }
    }

    private void transfer(List<String> args) {
        ensureLoggedIn();
        InputValidator.requireArgs(args, 3, "transfer <toLogin> <amount> [comment]");
        String toLogin = args.get(1);
        var amount = InputValidator.parseMoney(args.get(2));
        String comment = args.size() >= 4 ? args.get(3) : null;
        var warnings = finance.transfer(toLogin, amount, comment);
        out.println("Перевод выполнен.");
        warnings.forEach(out::println);
    }

    private boolean exit() {
        if (auth.isLoggedIn()) {
            finance.saveWalletForCurrentUser();
        }
        out.println("До свидания!");
        return false;
    }

    private void ensureLoggedIn() {
        if (!auth.isLoggedIn()) {
            throw new IllegalArgumentException("Сначала выполните login.");
        }
    }
}
