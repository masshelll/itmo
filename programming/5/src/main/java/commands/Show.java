package commands;

import managers.CollectionManager;
import managers.PrintManager;
import utility.Route;

public class Show extends AbstractCommand{
    private final CollectionManager collectionManager;

    public Show(CollectionManager collectionManager, PrintManager printer) {
        super("show", "Вывести все элементы коллекции в строковом представлении", printer);
        this.collectionManager = collectionManager;
    }

    @Override
    public boolean execute(String argument) {
        if (collectionManager.getCollection().isEmpty()) {
            printer.println
("Коллекция пуста.");
            return true;
        }

        printer.println
("Элементы коллекции:");
        for (Route route : collectionManager.getCollection()) {
            printer.println
(route);
        }
        return true;
    }

}
