package ru.proga.gui.util;

import ru.proga.managers.PrintManager;

/**
 * Собирает сообщения {@link ClientCommandManager} в буфер вместо вывода в консоль.
 */
public class CollectingPrintManager extends PrintManager {
    private final StringBuilder buffer = new StringBuilder();

    @Override
    public void println(Object obj) {
        if (buffer.length() > 0) {
            buffer.append('\n');
        }
        buffer.append(obj);
    }

    @Override
    public void print(Object obj) {
        buffer.append(obj);
    }

    @Override
    public void error(Object obj) {
        println("Error: " + obj);
    }

    public void clear() {
        buffer.setLength(0);
    }

    public String drain() {
        String text = buffer.toString();
        buffer.setLength(0);
        return text;
    }
}
