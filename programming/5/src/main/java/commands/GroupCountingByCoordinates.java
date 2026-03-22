package commands;

import managers.CollectionManager;
import utility.Coordinates;

import java.util.Map;

public class GroupCountingByCoordinates extends AbstractCommand{
    private final CollectionManager collectionManager;
    public GroupCountingByCoordinates(CollectionManager collectionManager) {
        super("group_counting_by_coordinates", "Сгруппировать элементы коллекции по значению поля coordinates, вывести количество элементов в каждой группе");
        this.collectionManager = collectionManager;
    }

    @Override
    public boolean execute(String argument) {
        if (collectionManager.getCollection().isEmpty()) {
            System.out.println("Коллекция пуста. Группировать нечего.");
            return true;
        }

        Map<Coordinates, Long> groupedMap = collectionManager.groupCountingByCoordinates();

        System.out.println("Группировка по координатам:");

        for (Map.Entry<Coordinates, Long> entry : groupedMap.entrySet()) {
            Coordinates coords = entry.getKey();
            Long count = entry.getValue();

            System.out.println(coords.toString() + " - " + count + " шт.");
        }

        return true;
    }
}
