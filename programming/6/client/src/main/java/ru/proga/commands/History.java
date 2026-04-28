package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.PrintManager;

public class History extends ClientCommand {
    public History(PrintManager printer) {
        super("history", "Показать историю команд", null, printer);
    }

    @Override
    public Request execute(String argument) {
        return new Request(getName(), null, null);
    }
}
