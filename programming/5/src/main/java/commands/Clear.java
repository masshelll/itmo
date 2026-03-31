package commands;

import managers.CollectionManager;
import managers.PrintManager;

public class Clear extends AbstractCommand{
    private final CollectionManager collectionManager;


    public Clear(CollectionManager collectionManager, PrintManager printer) {
        super("clear", "Очистить коллекцию", printer);
        this.collectionManager = collectionManager;
    }

    @Override
    public boolean execute(String argument) {
        collectionManager.clearCollection();
        printer.println
("Коллекция очищена");
        return true;
    }
}
