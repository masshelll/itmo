package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.CollectionManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Route;

public class AddIfMin extends AbstractCommand {
    private final CollectionManager collectionManager;

    public AddIfMin(CollectionManager collectionManager, PrintManager printer) {
        super("add_if_min", "Добавить элемент, если он минимальный", printer);
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        Route route = request == null ? null : request.getObject();
        if (route == null) {
            return new Response("Ошибка: для add_if_min нужно передать объект Route.");
        }
        if (!route.validate()) {
            return new Response("Ошибка: переданный Route не прошел валидацию.");
        }
        if (collectionManager.getCollection().isEmpty() || route.compareTo(collectionManager.getCollection().first()) < 0) {
            collectionManager.addToCollection(route);
            return new Response("Маршрут добавлен как минимальный.");
        }
        return new Response("Маршрут не добавлен: он не меньше минимального элемента коллекции.");
    }
}
