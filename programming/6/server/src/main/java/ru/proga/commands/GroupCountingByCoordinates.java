package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.CollectionManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Coordinates;

import java.util.Map;

public class GroupCountingByCoordinates extends AbstractCommand {
    private final CollectionManager collectionManager;

    public GroupCountingByCoordinates(CollectionManager collectionManager, PrintManager printer) {
        super("group_counting_by_coordinates", "Сгруппировать элементы по coordinates", printer);
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        Map<Coordinates, Long> grouped = collectionManager.groupCountingByCoordinates();
        if (grouped.isEmpty()) {
            return new Response("Коллекция пуста. Группировать нечего.");
        }
        StringBuilder result = new StringBuilder("Группировка по coordinates:");
        for (Map.Entry<Coordinates, Long> entry : grouped.entrySet()) {
            result.append(System.lineSeparator())
                    .append(entry.getKey())
                    .append(" -> ")
                    .append(entry.getValue());
        }
        return new Response(result.toString());
    }
}
