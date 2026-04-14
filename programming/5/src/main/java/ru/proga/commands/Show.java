package ru.proga.commands;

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
        if (collectionManager.getCollection().isEmpty()) {
            printer.println("Коллекция пуста.");
            return true;
        }

        printer.println("Элементы коллекции:");
        for (Route route : collectionManager.getCollection()) {
            printer.println(route);
        }
        return true;
    }

}
