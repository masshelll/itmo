package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.CollectionManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Route;

public class Add extends AbstractCommand {
    private final CollectionManager collectionManager;

    public Add(CollectionManager collectionManager, PrintManager printer) {
        super("add", "Добавить новый элемент в коллекцию", printer);
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        StringBuilder result = new StringBuilder();
        if (request == null || request.getObject() == null) {
            result.append("Ошибка: маршрут для добавления не передан.");
            return new Response(result.toString());
        }

        Route route = request.getObject();

        if (!isPayloadValid(route)) {
            result.append("Ошибка: маршрут не прошел валидацию.");
            return new Response(result.toString());
        }

        boolean added = collectionManager.addToCollection(route, request.getAuthenticatedUserId());
        if (!added) {
            return new Response("Ошибка: маршрут не был добавлен в БД.");
        }
        result.append("Маршрут успешно добавлен.");
        return new Response(result.toString());
    }

    private boolean isPayloadValid(Route route) {
        return route.getName() != null
                && !route.getName().isEmpty()
                && route.getCoordinates() != null
                && route.getCoordinates().validate()
                && (route.getFrom() == null || route.getFrom().validate())
                && route.getTo() != null
                && route.getTo().validate()
                && route.getDistance() > 1;
    }
}
