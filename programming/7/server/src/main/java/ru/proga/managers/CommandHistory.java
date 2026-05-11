package ru.proga.managers;

import java.util.ArrayList;
import java.util.List;

/**
 * Отвечает только за хранение истории последних команд.
 */
public class CommandHistory {
    private final int maxSize;
    private final List<String> history;

    public CommandHistory(int maxSize) {
        this.maxSize = maxSize;
        this.history = new ArrayList<>();
    }

    public void add(String commandName) {
        history.add(commandName);
        if (history.size() > maxSize) {
            history.remove(0);
        }
    }

    public List<String> getSnapshot() {
        return new ArrayList<>(history);
    }
}
