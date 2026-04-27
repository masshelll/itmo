package ru.proga.commands;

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
    /**
     * Выводит информацию о коллекции.
     * @param argument аргумент команды
     * @return true
     */
    @Override
    public boolean execute(String argument) {
        collectionManager.infoCollection();
        return true;
    }
}
