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
            if (request.getObject() == null) {
                Route existing = collectionManager.getById(id);
                if (existing == null) {
                    Response r = new Response("Ошибка: маршрут с id=" + id + " не найден.");
                    r.setSuccess(false);
                    return r;
                }
                if (existing.getOwnerId() != request.getAuthenticatedUserId()) {
                    Response r = new Response(
                            "Ошибка: это чужой маршрут (owner_id=" + existing.getOwnerId()
                                    + "). Изменять можно только объекты, которые вы создавали сами.");
                    r.setSuccess(false);
                    return r;
                }
                return new Response(true);
            }
            Route newRoute = request.getObject();
            if (!isPayloadValid(newRoute)) {
                return new Response("Ошибка: валидация не пройдена.");
            }
            Route existingFull = collectionManager.getById(id);
            if (existingFull == null) {
                return new Response("Ошибка: маршрут с id=" + id + " не найден.");
            }
            if (existingFull.getOwnerId() != request.getAuthenticatedUserId()) {
                return new Response(
                        "Ошибка: это чужой маршрут (owner_id=" + existingFull.getOwnerId()
                                + "). Изменять можно только объекты, которые вы создавали сами.");
            }
            boolean updated = collectionManager.update(id, newRoute, request.getAuthenticatedUserId());
            if (!updated) {
                return new Response("Ошибка: не удалось сохранить изменения в БД для id=" + id + ".");
            }
            return new Response("Элемент с ID " + id + " успешно обновлен.");
        } catch (NumberFormatException e) {
            return new Response("Ошибка: ID должен быть числом.");
        }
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
