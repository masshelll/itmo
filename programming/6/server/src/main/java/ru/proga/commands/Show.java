package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.CollectionManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Route;

/**
 * Команда вывода всех элементов коллекции.
 * Показывает все маршруты в коллекции в строковом представлении.
 */
public class Show extends AbstractCommand{
    private final CollectionManager collectionManager;

    public Show(CollectionManager collectionManager, PrintManager printer) {
        super("show", "Вывести все элементы коллекции в строковом представлении", printer);
        this.collectionManager = collectionManager;
    }

    /**
     * Выводит все элементы коллекции.
     * @param argument аргумент команды
     * @return true
     */
    @Override
    public boolean execute(String argument) {
        return execute(new Request(name, argument, null)).getMessage() != null;
    }

    @Override
    public Response execute(Request request) {
        StringBuilder result = new StringBuilder();

        if (collectionManager.getCollection().isEmpty()) {
            result.append("Коллекция пуста.");
            return new Response(result.toString());
        }

        result.append("Элементы коллекции (сортировка по полю to):");
        for (Route route : collectionManager.getSortedByTo()) {
            result.append(System.lineSeparator()).append(route);
        }

        return new Response(result.toString(), collectionManager.getSortedByTo());
    }
}
