package ru.proga.commands;

import ru.proga.managers.CollectionManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Route;

public class PrintFieldAscendingDistance extends AbstractCommand{
    private final CollectionManager collectionManager;

    public PrintFieldAscendingDistance(CollectionManager collectionManager, PrintManager printer) {
        super("print_field_ascending_distance", "Вывести значения поля distance всех элементов в порядке возрастания", printer);
        this.collectionManager = collectionManager;
    }

    @Override
    public boolean execute(String argument) {
        if (collectionManager.getCollection().isEmpty()) {
            printer.println("Коллекция пуста. Выводить нечего.");
            return true;
        }
        printer.println("Значения поля 'distance' в порядке возрастания:");
        collectionManager.getCollection().stream().map(Route::getDistance).sorted().forEach(System.out::println);;
        return true;
    }
}
