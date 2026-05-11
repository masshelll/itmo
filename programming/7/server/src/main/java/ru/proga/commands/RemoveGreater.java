package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.CollectionManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Route;

public class RemoveGreater extends AbstractCommand {
    private final CollectionManager collectionManager;

    public RemoveGreater(CollectionManager collectionManager, PrintManager printer) {
        super("remove_greater", "Удалить элементы больше заданного", printer);
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        Route referenceRoute = request == null ? null : request.getObject();
        if (referenceRoute == null) {
            return new Response("Ошибка: для remove_greater нужно передать объект Route.");
        }
        referenceRoute.setId(1);
        referenceRoute.setCreationDate(java.time.LocalDateTime.now());
        if (!referenceRoute.validate()) {
            return new Response("Ошибка: переданный Route не прошел валидацию.");
        }
        int removed = collectionManager.removeGreater(referenceRoute, request.getAuthenticatedUserId());
        return new Response("Удалено маршрутов: " + removed + ".");
    }
}
