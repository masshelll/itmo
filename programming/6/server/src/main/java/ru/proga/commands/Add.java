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
    public boolean execute(String argument) {
        return true;
    }

    @Override
    public Response execute(Request request) {
        StringBuilder result = new StringBuilder();
        if (request == null || request.getObject() == null) {
            result.append("Ошибка: маршрут для добавления не передан.");
            return new Response(result.toString());
        }

        Route route = request.getObject();
        route.setId(1);
        route.setCreationDate(java.time.LocalDateTime.now());

        if (!route.validate()) {
            result.append("Ошибка: маршрут не прошел валидацию.");
            return new Response(result.toString());
        }

        collectionManager.addToCollection(route);
        result.append("Маршрут успешно добавлен.");
        return new Response(result.toString());
    }
}
