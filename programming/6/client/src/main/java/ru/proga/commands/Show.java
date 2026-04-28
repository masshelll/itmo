package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.PrintManager;

public class Show extends ClientCommand {
    public Show(PrintManager printer) {
        super("show", "Показать элементы коллекции", null, printer);
    }

    @Override
    public Request execute(String argument) {
        return new Request(getName(), null, null);
    }
}
