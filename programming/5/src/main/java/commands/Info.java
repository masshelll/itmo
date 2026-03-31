package commands;

import managers.CollectionManager;
import managers.PrintManager;

public class Info extends AbstractCommand{
    private final CollectionManager collectionManager;
    public Info(CollectionManager collectionManager, PrintManager printer) {
        super("info", "Вывести в стандартный поток вывода информацию о коллекции", printer);
        this.collectionManager = collectionManager;
    }
    @Override
    public boolean execute(String argument) {
        collectionManager.infoCollection();
        return true;
    }
}
