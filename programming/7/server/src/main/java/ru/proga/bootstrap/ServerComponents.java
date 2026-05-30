package ru.proga.bootstrap;

import ru.proga.managers.CollectionManager;
import ru.proga.managers.CommandManager;
import ru.proga.managers.PrintManager;
import ru.proga.bd.RouteRepository;

/**
 * Контейнер основных компонентов.
 */
public record ServerComponents(
        PrintManager printer,
        CollectionManager collectionManager,
        CommandManager commandManager,
        RouteRepository routeRepository
) {
}
