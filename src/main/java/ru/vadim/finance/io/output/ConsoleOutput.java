package ru.vadim.finance.io.output;

import ru.vadim.finance.io.Output;

/**
 * Вывод в терминал.
 */
public final class ConsoleOutput implements Output {

    @Override
    public void print(String s) {
        System.out.print(s);
    }

    @Override
    public void println(String s) {
        System.out.println(s);
    }
}
