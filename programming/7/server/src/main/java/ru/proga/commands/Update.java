package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.CollectionManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Route;

/**
 * Команда обновления элемента по ID.
 * Запрашивает новые данные и обновляет существующий маршрут в коллекции.
 */
public class Update extends AbstractCommand{
    private final CollectionManager collectionManager;
    public Update(CollectionManager collectionManager, PrintManager printer) {
        super("update", "Обновить значение элемента коллекции, id которого равен заданному", printer);
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        if (request == null || request.getArgument() == null || request.getArgument().isBlank()) {
            return new Response("Ошибка: для update нужно указать id.");
        }
        try {
            long id = Long.parseLong(request.getArgument().trim());
            boolean exists = collectionManager.getById(id) != null;
            if (request.getObject() == null) {
                return new Response(exists);
            }
            if (!exists) {
                return new Response("Ошибка: Элемент с ID " + id + " не найден.");
            }
            Route newRoute = request.getObject();
            newRoute.setId(id);
            newRoute.setCreationDate(java.time.LocalDateTime.now());
            if (!newRoute.validate()) {
                return new Response("Ошибка: валидация не пройдена.");
            }
            boolean updated = collectionManager.update(id, newRoute);
            if (!updated) {
                return new Response("Ошибка: не удалось обновить элемент в БД.");
            }
            return new Response("Элемент с ID " + id + " успешно обновлен.");
        } catch (NumberFormatException e) {
            return new Response("Ошибка: ID должен быть числом.");
        }
    }
}
