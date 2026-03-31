package commands;

import managers.CollectionManager;
import managers.FileManager;
import managers.PrintManager;
import utility.Route;

import java.util.Collection;

public class Save extends AbstractCommand{
    private final CollectionManager collectionManager;
    private final FileManager fileManager;

    public Save(CollectionManager collectionManager, FileManager fileManager, PrintManager printer) {
        super("save", "Сохранить коллекцию в файл", printer);
        this.collectionManager = collectionManager;
        this.fileManager = fileManager;
    }

    @Override
    public boolean execute(String argument) {
        Collection<Route> collection = collectionManager.getCollection();
        fileManager.write(collection);
        printer.println
("Коллекция сохранена");
        return true;
    }
}
