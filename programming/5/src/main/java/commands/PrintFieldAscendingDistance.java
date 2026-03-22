package commands;

import managers.CollectionManager;
import utility.Route;

public class PrintFieldAscendingDistance extends AbstractCommand{
    private final CollectionManager collectionManager;

    public PrintFieldAscendingDistance(CollectionManager collectionManager) {
        super("print_field_ascending_distance", "Вывести значения поля distance всех элементов в порядке возрастания");
        this.collectionManager = collectionManager;
    }

    @Override
    public boolean execute(String argument) {
        if (collectionManager.getCollection().isEmpty()) {
            System.out.println("Коллекция пуста. Выводить нечего.");
            return true;
        }
        System.out.println("Значения поля 'distance' в порядке возрастания:");
        collectionManager.getCollection().stream().map(Route::getDistance).sorted().forEach(System.out::println);;
        return true;
    }
}
