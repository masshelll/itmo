package ru.proga.commands;

import ru.proga.managers.CollectionManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Coordinates;

import java.util.Map;

public class GroupCountingByCoordinates extends AbstractCommand{
    private final CollectionManager collectionManager;
    public GroupCountingByCoordinates(CollectionManager collectionManager, PrintManager printer) {
        super("group_counting_by_coordinates", "Сгруппировать элементы коллекции по значению поля coordinates, вывести количество элементов в каждой группе", printer);
        this.collectionManager = collectionManager;
    }

    @Override
    public boolean execute(String argument) {
        if (collectionManager.getCollection().isEmpty()) {
            printer.println("Коллекция пуста. Группировать нечего.");
            return true;
        }

        Map<Coordinates, Long> groupedMap = collectionManager.groupCountingByCoordinates();

        printer.println("Группировка по координатам:");

        for (Map.Entry<Coordinates, Long> entry : groupedMap.entrySet()) {
            Coordinates coords = entry.getKey();
            Long count = entry.getValue();

            printer.println(coords.toString() + " - " + count + " шт.");
        }

        return true;
    }
}
