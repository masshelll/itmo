package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.CollectionManager;
import ru.proga.managers.PrintManager;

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
            boolean removed = collectionManager.removeById(id, request.getAuthenticatedUserId());
            return removed
                    ? new Response("Маршрут с id=" + id + " удален.")
                    : new Response("Маршрут с id=" + id + " не найден.");
        } catch (NumberFormatException e) {
            return new Response("Ошибка: id должен быть числом.");
        }
    }
}
