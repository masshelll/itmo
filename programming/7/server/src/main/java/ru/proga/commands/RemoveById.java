package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.CollectionManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Route;

public class RemoveById extends AbstractCommand {
    private final CollectionManager collectionManager;

    public RemoveById(CollectionManager collectionManager, PrintManager printer) {
        super("remove_by_id", "Удалить элемент из коллекции по его ID", printer);
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        if (request == null || request.getArgument() == null || request.getArgument().isBlank()) {
            return new Response("Ошибка: укажите id. Пример: remove_by_id 5");
        }
        try {
            long id = Long.parseLong(request.getArgument().trim());
            Route route = collectionManager.getById(id);
            if (route == null) {
                return new Response("Маршрут с id=" + id + " не найден.");
            }
            if (route.getOwnerId() != request.getAuthenticatedUserId()) {
                return new Response(
                        "Ошибка: это чужой маршрут (owner_id=" + route.getOwnerId()
                                + "). Удалять можно только объекты, которые вы создавали сами.");
            }
            boolean removed = collectionManager.removeById(id, request.getAuthenticatedUserId());
            return removed
                    ? new Response("Маршрут с id=" + id + " удален.")
                    : new Response("Ошибка: не удалось удалить маршрут с id=" + id + " в БД.");
        } catch (NumberFormatException e) {
            return new Response("Ошибка: id должен быть числом.");
        }
    }
}
