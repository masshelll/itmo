package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.PrintManager;

public class PrintFieldAscendingDistance extends ClientCommand {
    public PrintFieldAscendingDistance(PrintManager printer) {
        super("print_field_ascending_distance", "Вывести значения distance по возрастанию", null, printer);
    }

    @Override
    public Request execute(String argument) {
        return new Request(getName(), null, null);
    }
}
