package ru.vadim.finance.io;

/**
 * Абстракция вывода (консоль/файл).
 */
public interface Output {
    void print(String s);
    void println(String s);

    default void println() {
        println("");
    }
}
