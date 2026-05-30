package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.CollectionManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Route;

import java.util.List;

public class FilterLessThanDistance extends AbstractCommand {
    private final CollectionManager collectionManager;

    public FilterLessThanDistance(CollectionManager collectionManager, PrintManager printer) {
        super("filter_less_than_distance", "Вывести элементы с distance меньше заданного", printer);
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        if (request == null || request.getArgument() == null || request.getArgument().isBlank()) {
            return new Response("Ошибка: укажите distance. Пример: filter_less_than_distance 10");
        }
        try {
            long distance = Long.parseLong(request.getArgument().trim());
            List<Route> matched = collectionManager.filterLessThanDistance(distance);
            if (matched.isEmpty()) {
                return new Response("Маршрутов с distance меньше " + distance + " не найдено.");
            }
            StringBuilder result = new StringBuilder("Найденные маршруты:");
            for (Route route : matched) {
                result.append(System.lineSeparator()).append(route);
            }
            return new Response(result.toString());
        } catch (NumberFormatException e) {
            return new Response("Ошибка: distance должен быть числом.");
        }
    }
}
