package ru.proga.managers;

import ru.proga.persistence.RouteRepository;
import ru.proga.utility.Coordinates;
import ru.proga.utility.Route;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Менеджер коллекции маршрутов.
 * Управляет коллекцией TreeSet<Route>, предоставляет методы для добавления,
 * удаления, обновления и анализа элементов коллекции.
 */
public class CollectionManager {
    private TreeSet<Route> collection;
    private LocalDateTime initializationDate;
    private PrintManager printer;
    private RouteRepository routeRepository;
    private final ReadWriteLock collectionLock = new ReentrantReadWriteLock();
    private final Lock readLock = collectionLock.readLock();
    private final Lock writeLock = collectionLock.writeLock();

    public CollectionManager() {
        this.collection = new TreeSet<>();
        this.initializationDate = LocalDateTime.now();
        this.printer = new PrintManager();
    }

    public void configurePersistence(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

    public LocalDateTime getInitializationDate() {
        return withReadLock(() -> initializationDate);
    }

    public TreeSet<Route> getCollection() {
        return withReadLock(() -> new TreeSet<>(collection));
    }

    /**
     * Устанавливает новую коллекцию и обновляет дату инициализации.
     * @param collection новая коллекция маршрутов
     */
    public void setCollection(TreeSet<Route> collection) {
        withWriteLock(() -> {
            this.collection = new TreeSet<>(collection);
            this.initializationDate = LocalDateTime.now();
        });
    }

    /**
     * Добавляет новый маршрут в коллекцию.
     * Генерация ID и creationDate выполняется до вызова этого метода.
     * @param route маршрут для добавления
     */
    public boolean addToCollection(Route route, int ownerId) {
        return withWriteLock(() -> {
            if (routeRepository == null) {
                route.setOwnerId(ownerId);
                return collection.add(route);
            }
            try {
                Route persisted = routeRepository.insert(route, ownerId);
                return collection.add(persisted);
            } catch (SQLException e) {
                printer.println("Ошибка добавления маршрута в БД: " + e.getMessage());
                return false;
            }
        });
    }

    /**
     * Удаляет маршрут из коллекции по указанному ID.
     * @param id ID маршрута для удаления
     * @return true если маршрут был удален, иначе false
     */
    public boolean removeById(long id, int ownerId) {
        return withWriteLock(() -> {
            if (routeRepository != null) {
                try {
                    boolean deleted = routeRepository.deleteById(id, ownerId);
                    if (!deleted) {
                        return false;
                    }
                } catch (SQLException e) {
                    printer.println("Ошибка удаления маршрута из БД: " + e.getMessage());
                    return false;
                }
            }
            boolean removedFromMemory = collection.removeIf(route -> route.getId() == id
                    && (routeRepository == null || route.getOwnerId() == ownerId));
            if (!removedFromMemory && routeRepository != null) {
                resyncFromRepositorySafely("remove_by_id");
            }
            return removedFromMemory;
        });
    }

    /**
     * Удаляет из коллекции все маршруты, которые больше указанного эталонного маршрута.
     * @param referenceRoute эталонный маршрут для сравнения
     * @return количество удаленных маршрутов
     */
    public int removeGreater(Route referenceRoute, int ownerId) {
        return withWriteLock(() -> {
            List<Long> idsToRemove = collection.stream()
                    .filter(route -> route.getOwnerId() == ownerId && route.compareTo(referenceRoute) > 0)
                    .map(Route::getId)
                    .toList();

            if (idsToRemove.isEmpty()) {
                return 0;
            }

            if (routeRepository != null) {
                try {
                    int deletedCount = routeRepository.deleteByIds(idsToRemove, ownerId);
                    if (deletedCount == 0) {
                        return 0;
                    }
                    if (deletedCount != idsToRemove.size()) {
                        resyncFromRepositorySafely("remove_greater");
                        return deletedCount;
                    }
                } catch (SQLException e) {
                    printer.println("Ошибка удаления маршрутов из БД: " + e.getMessage());
                    return 0;
                }
            }

            int before = collection.size();
            collection.removeIf(route -> idsToRemove.contains(route.getId()));
            return before - collection.size();
        });
    }

    public Route getById(long id){
        return withReadLock(() -> getByIdInternal(id));
    }

    /**
     * Обновляет существующий маршрут в коллекции по указанному ID.
     * @param id ID маршрута для обновления
     * @param newRoute новые данные маршрута
     */
    public boolean update(long id, Route newRoute, int ownerId) {
        return withWriteLock(() -> {
            Route oldRoute = getByIdInternal(id);
            if (routeRepository != null) {
                try {
                    Optional<LocalDateTime> creationDateInDb = routeRepository.findCreationDateByIdAndOwner(id, ownerId);
                    if (creationDateInDb.isEmpty()) {
                        printer.println("Предупреждение: маршрут с id=" + id + " отсутствует в БД или не принадлежит пользователю.");
                        loadFromRepository();
                        return false;
                    }

                    newRoute.setId(id);
                    newRoute.setCreationDate(creationDateInDb.get());
                    newRoute.setOwnerId(ownerId);
                    boolean updated = routeRepository.update(newRoute, ownerId);
                    if (!updated) {
                        printer.println("Предупреждение: UPDATE не затронул строку с id=" + id + ". Выполняется синхронизация.");
                        loadFromRepository();
                        return false;
                    }
                } catch (SQLException e) {
                    printer.println("Ошибка обновления маршрута в БД: " + e.getMessage());
                    return false;
                }
            } else {
                if (oldRoute == null || oldRoute.getOwnerId() != ownerId) {
                    return false;
                }
                newRoute.setId(id);
                newRoute.setOwnerId(ownerId);
                if (newRoute.getCreationDate() == null) {
                    newRoute.setCreationDate(oldRoute.getCreationDate());
                }
            }

            if (oldRoute != null) {
                collection.remove(oldRoute);
            }
            collection.add(newRoute);
            return true;
        });
    }

    private Route getByIdInternal(long id) {
        for (Route route : collection) {
            if (route.getId() == id) {
                return route;
            }
        }
        return null;
    }

    /**
     * Группирует маршруты по координатам и возвращает карту с количеством маршрутов для каждой координаты.
     * @return карта, где ключ - координаты, значение - количество маршрутов
     */
    public Map<Coordinates, Long> groupCountingByCoordinates() {
        return withReadLock(() -> collection.stream()
                .filter(route -> route.getCoordinates() != null)
                .collect(Collectors.groupingBy(Route::getCoordinates, Collectors.counting())));
    }

    /**
     * Очищает коллекцию, удаляя все элементы.
     */
    public boolean clearCollection(int ownerId) {
        return withWriteLock(() -> {
            if (routeRepository != null) {
                try {
                    routeRepository.deleteAllByOwner(ownerId);
                } catch (SQLException e) {
                    printer.println("Ошибка очистки коллекции в БД: " + e.getMessage());
                    return false;
                }
            }
            collection.removeIf(route -> route.getOwnerId() == ownerId);
            return true;
        });
    }

    public List<Route> getSortedByTo() {
        return withReadLock(() -> collection.stream()
                .sorted(Comparator
                        .comparing((Route route) -> route.getTo() == null ? "" : route.getTo().getName())
                        .thenComparing(route -> route.getTo() == null ? 0 : route.getTo().getX())
                        .thenComparing(route -> route.getTo() == null ? 0 : route.getTo().getY())
                        .thenComparing(route -> route.getTo() == null ? 0L : route.getTo().getZ()))
                .toList());
    }

    public List<Route> filterLessThanDistance(long distance) {
        return withReadLock(() -> collection.stream()
                .filter(route -> route.getDistance() < distance)
                .toList());
    }

    /**
     * Выводит информацию о коллекции: тип, дату инициализации и количество элементов.
     */
    public void infoCollection(){
        withReadLock(() -> {
            printer.println("Тип коллекции: " + collection.getClass().getName());
            printer.println("Дата инициализации: " + initializationDate);
            printer.println("Количество элементов в коллекции: " + collection.size());
        });
    }

    public void loadFromRepository() throws SQLException {
        writeLock.lock();
        try {
            if (routeRepository == null) {
                throw new SQLException("RouteRepository не сконфигурирован.");
            }
            this.collection = routeRepository.loadAll();
            this.initializationDate = LocalDateTime.now();
        } finally {
            writeLock.unlock();
        }
    }

    private void resyncFromRepositorySafely(String operationName) {
        try {
            loadFromRepository();
            printer.println("Коллекция пересинхронизирована из БД после операции: " + operationName + ".");
        } catch (SQLException e) {
            printer.println("Ошибка пересинхронизации коллекции из БД: " + e.getMessage());
        }
    }

    private <T> T withReadLock(Supplier<T> action) {
        readLock.lock();
        try {
            return action.get();
        } finally {
            readLock.unlock();
        }
    }

    private <T> T withWriteLock(Supplier<T> action) {
        writeLock.lock();
        try {
            return action.get();
        } finally {
            writeLock.unlock();
        }
    }

    private void withWriteLock(Runnable action) {
        writeLock.lock();
        try {
            action.run();
        } finally {
            writeLock.unlock();
        }
    }

    private void withReadLock(Runnable action) {
        readLock.lock();
        try {
            action.run();
        } finally {
            readLock.unlock();
        }
    }

}
