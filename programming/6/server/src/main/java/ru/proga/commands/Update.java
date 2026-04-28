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

    /**
     * Обновляет элемент коллекции по указанному ID.
     * @param argument ID элемента для обновления
     * @return true если элемент успешно обновлен, иначе false
     */
    @Override
    public boolean execute(String argument) {
        return false;
    }

    @Override
    public Response execute(Request request) {
        if (request == null || request.getArgument() == null || request.getArgument().isBlank()) {
            return new Response("Ошибка: для update нужно указать id.");
        }
        if (request.getObject() == null) {
            return new Response("Ошибка: для update нужно передать объект Route.");
        }

        try {
            long id = Long.parseLong(request.getArgument().trim());
            if (collectionManager.getById(id) == null) {
                return new Response("Маршрут с id=" + id + " не найден.");
            }

            Route route = request.getObject();
            route.setId(id);
            route.setCreationDate(java.time.LocalDateTime.now());
            if (!route.validate()) {
                return new Response("Ошибка: переданный Route не прошел валидацию.");
            }

            collectionManager.update(id, route);
            return new Response("Маршрут с id=" + id + " успешно обновлен.");
        } catch (NumberFormatException e) {
            return new Response("Ошибка: id должен быть числом.");
        }
    }
}
