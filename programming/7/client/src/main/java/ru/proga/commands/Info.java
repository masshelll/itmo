package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.PrintManager;

public class Info extends ClientCommand {
    public Info(PrintManager printer) {
        super("info", "Информация о коллекции", null, printer);
    }

    @Override
    public Request execute(String argument) {
        return new Request(getName(), null, null);
    }
}
