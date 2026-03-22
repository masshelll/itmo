package commands;

import managers.CollectionManager;

public class Clear extends AbstractCommand{
    private final CollectionManager collectionManager;


    public Clear(CollectionManager collectionManager) {
        super("clear", "Очистить коллекцию");
        this.collectionManager = collectionManager;
    }

    @Override
    public boolean execute(String argument) {
        collectionManager.clearCollection();
        System.out.println("Коллекция очищена");
        return true;
    }
}
