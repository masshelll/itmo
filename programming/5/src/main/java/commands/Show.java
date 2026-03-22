package commands;

import managers.CollectionManager;
import utility.Route;

public class Show extends AbstractCommand{
    private final CollectionManager collectionManager;

    public Show(CollectionManager collectionManager) {
        super("show", "Вывести все элементы коллекции в строковом представлении");
        this.collectionManager = collectionManager;
    }

    @Override
    public boolean execute(String argument) {
        if (collectionManager.getCollection().isEmpty()) {
            System.out.println("Коллекция пуста.");
            return true;
        }

        System.out.println("Элементы коллекции:");
        for (Route route : collectionManager.getCollection()) {
            System.out.println(route);
        }
        return true;
    }

}
