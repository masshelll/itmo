package commands;

import managers.CollectionManager;

public class Info extends AbstractCommand{
    private final CollectionManager collectionManager;
    public Info(CollectionManager collectionManager) {
        super("info", "Вывести в стандартный поток вывода информацию о коллекции");
        this.collectionManager = collectionManager;
    }
    @Override
    public boolean execute(String argument) {
        collectionManager.infoCollection();
        return true;
    }
}
