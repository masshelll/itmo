package ru.proga.managers;

import ru.proga.utility.Route;

import java.time.LocalDateTime;

/**
 * Отвечает только за подготовку автоматически генерируемых полей Route.
 */
public class RouteMetadataPreparer {
    public RouteMetadataPreparer(CollectionManager collectionManager) {
    }

    public void prepareForCreate(Route route) {
        route.setCreationDate(LocalDateTime.now());
    }
}
