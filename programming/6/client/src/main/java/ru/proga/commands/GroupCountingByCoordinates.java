package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.PrintManager;

public class GroupCountingByCoordinates extends ClientCommand {
    public GroupCountingByCoordinates(PrintManager printer) {
        super("group_counting_by_coordinates", "Сгруппировать элементы коллекции по coordinates", null, printer);
    }

    @Override
    public Request execute(String argument) {
        return new Request(getName(), null, null);
    }
}
