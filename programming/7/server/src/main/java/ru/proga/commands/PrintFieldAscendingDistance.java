package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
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
    public Response execute(Request request) {
        if (collectionManager.getCollection().isEmpty()) {
            return new Response("Коллекция пуста. Выводить нечего.");
        }
        StringBuilder builder = new StringBuilder("Значения поля distance в порядке возрастания:");
        collectionManager.getCollection().stream()
                .map(Route::getDistance)
                .sorted()
                .forEach(value -> builder.append(System.lineSeparator()).append(value));
        return new Response(builder.toString());
    }
}
