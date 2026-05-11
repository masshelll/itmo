package ru.proga.bootstrap;

import ru.proga.managers.CollectionManager;
import ru.proga.managers.CommandManager;
import ru.proga.managers.PrintManager;
import ru.proga.persistence.RouteRepository;

/**
 * Контейнер основных компонентов приложения.
 */
public record ServerComponents(
        PrintManager printer,
        CollectionManager collectionManager,
        CommandManager commandManager,
        RouteRepository routeRepository
) {
}
