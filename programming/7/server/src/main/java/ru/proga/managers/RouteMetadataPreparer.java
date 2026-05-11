package ru.proga.managers;

import ru.proga.utility.Route;

import java.time.LocalDateTime;

/**
 * Отвечает только за подготовку автоматически генерируемых полей Route.
 */
public class RouteMetadataPreparer {
    private final CollectionManager collectionManager;

    public RouteMetadataPreparer(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    public void prepareForCreate(Route route) {
        long newId = collectionManager.getCollection().stream()
                .mapToLong(Route::getId)
                .max()
                .orElse(0L) + 1L;
        route.setId(newId);
        route.setCreationDate(LocalDateTime.now());
    }
}
