package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.CollectionManager;
import ru.proga.managers.PrintManager;

/**
 * Команда вывода информации о коллекции.
 * Показывает тип коллекции, дату инициализации и количество элементов.
 */
public class Info extends AbstractCommand{
    private final CollectionManager collectionManager;
    public Info(CollectionManager collectionManager, PrintManager printer) {
        super("info", "Вывести в стандартный поток вывода информацию о коллекции", printer);
        this.collectionManager = collectionManager;
    }
    @Override
    public Response execute(Request request) {
        String message = "Тип коллекции: " + collectionManager.getCollection().getClass().getName()
                + System.lineSeparator() + "Дата инициализации: " + collectionManager.getInitializationDate()
                + System.lineSeparator() + "Количество элементов в коллекции: " + collectionManager.getCollection().size();
        return new Response(message);
    }
}
