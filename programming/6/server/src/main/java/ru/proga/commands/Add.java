package ru.proga.commands;

import ru.proga.managers.CollectionManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Route;

public class Add extends AbstractCommand {
    private final CollectionManager collectionManager;
    private Route pendingRoute;

    public Add(CollectionManager collectionManager, PrintManager printer) {
        super("add", "Добавить новый элемент в коллекцию", printer);
        this.collectionManager = collectionManager;
    }

    public void setPendingRoute(Route pendingRoute) {
        this.pendingRoute = pendingRoute;
    }

    @Override
    public boolean execute(String argument) {
        if (pendingRoute == null) {
            printer.println("Ошибка: маршрут для добавления не передан.");
            return false;
        }

        if (!pendingRoute.validate()) {
            printer.println("Ошибка: маршрут не прошел валидацию.");
            pendingRoute = null;
            return false;
        }

        collectionManager.addToCollection(pendingRoute);
        pendingRoute = null;
        printer.println("Маршрут успешно добавлен.");
        return true;
    }
}
