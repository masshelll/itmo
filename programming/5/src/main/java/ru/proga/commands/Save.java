package ru.proga.commands;

import ru.proga.managers.CollectionManager;
import ru.proga.managers.FileManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Route;

import java.util.Collection;

/**
 * Команда сохранения коллекции в файл.
 * Записывает текущее состояние коллекции в XML файл.
 */
public class Save extends AbstractCommand{
    private final CollectionManager collectionManager;
    private final FileManager fileManager;

    public Save(CollectionManager collectionManager, FileManager fileManager, PrintManager printer) {
        super("save", "Сохранить коллекцию в файл", printer);
        this.collectionManager = collectionManager;
        this.fileManager = fileManager;
    }

    /**
     * Сохраняет коллекцию в файл.
     * @param argument аргумент команды
     * @return true
     */
    @Override
    public boolean execute(String argument) {
        Collection<Route> collection = collectionManager.getCollection();
        fileManager.write(collection);
        printer.println("Коллекция сохранена");
        return true;
    }
}
