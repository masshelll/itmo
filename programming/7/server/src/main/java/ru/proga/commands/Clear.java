package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.CollectionManager;
import ru.proga.managers.PrintManager;

/**
 * Команда очистки коллекции.
 * Удаляет все элементы из коллекции.
 */
public class Clear extends AbstractCommand{
    private final CollectionManager collectionManager;


    public Clear(CollectionManager collectionManager, PrintManager printer) {
        super("clear", "Очистить коллекцию", printer);
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        boolean cleared = collectionManager.clearCollection(request.getAuthenticatedUserId());
        if (!cleared) {
            return new Response("Ошибка: не удалось очистить коллекцию в БД.");
        }
        return new Response("Коллекция очищена.");
    }
}
