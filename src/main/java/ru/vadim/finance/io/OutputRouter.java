package ru.vadim.finance.io;

import java.util.Objects;

/**
 * Прокси-вывод, который можно переключать во время работы приложения.
 */
public final class OutputRouter implements Output {

    private Output delegate;

    public OutputRouter(Output delegate) {
        this.delegate = Objects.requireNonNull(delegate);
    }

    public void setDelegate(Output delegate) {
        this.delegate = Objects.requireNonNull(delegate);
    }

    @Override
    public void print(String s) {
        delegate.print(s);
    }

    @Override
    public void println(String s) {
        delegate.println(s);
    }
}
