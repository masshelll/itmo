package ru.proga.commands;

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

    /**
     * Очищает коллекцию
     *
     * @param argument Аргумент команды
     * @return true, если выполнение команды завершено успешно.
     */
    @Override
    public boolean execute(String argument) {
        collectionManager.clearCollection();
        printer.println("Коллекция очищена");
        return true;
    }
}
