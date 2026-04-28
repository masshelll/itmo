package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.PrintManager;

public class Help extends ClientCommand {
    public Help(PrintManager printer) {
        super("help", "Показать справку по командам", null, printer);
    }

    @Override
    public Request execute(String argument) {
        return new Request(getName(), null, null);
    }
}
