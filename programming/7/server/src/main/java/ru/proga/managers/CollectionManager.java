package ru.proga.managers;

import ru.proga.persistence.RouteRepository;
import ru.proga.utility.Coordinates;
import ru.proga.utility.Route;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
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
    private Integer defaultOwnerId;

    public CollectionManager() {
        this.collection = new TreeSet<>();
        this.initializationDate = LocalDateTime.now();
        this.printer = new PrintManager();
    }

    public void configurePersistence(RouteRepository routeRepository, int defaultOwnerId) {
        this.routeRepository = routeRepository;
        this.defaultOwnerId = defaultOwnerId;
    }

    public LocalDateTime getInitializationDate() {
        return initializationDate;
    }

    public TreeSet<Route> getCollection() {
        return collection;
    }

    /**
     * Устанавливает новую коллекцию и обновляет дату инициализации.
     * @param collection новая коллекция маршрутов
     */
    public void setCollection(TreeSet<Route> collection) {
        this.collection = collection;
        this.initializationDate = LocalDateTime.now();
    }

    /**
     * Добавляет новый маршрут в коллекцию.
     * Генерация ID и creationDate выполняется до вызова этого метода.
     * @param route маршрут для добавления
     */
    public boolean addToCollection(Route route){
        if (routeRepository == null) {
            return collection.add(route);
        }
        try {
            Route persisted = routeRepository.insert(route, defaultOwnerId);
            return collection.add(persisted);
        } catch (SQLException e) {
            printer.println("Ошибка добавления маршрута в БД: " + e.getMessage());
            return false;
        }
    }

    /**
     * Удаляет маршрут из коллекции по указанному ID.
     * @param id ID маршрута для удаления
     * @return true если маршрут был удален, иначе false
     */
    public boolean removeById(long id){
        if (routeRepository != null) {
            try {
                boolean deleted = routeRepository.deleteById(id);
                if (!deleted) {
                    return false;
                }
            } catch (SQLException e) {
                printer.println("Ошибка удаления маршрута из БД: " + e.getMessage());
                return false;
            }
        }
        return collection.removeIf(route -> route.getId() == id);
    }

    /**
     * Удаляет из коллекции все маршруты, которые больше указанного эталонного маршрута.
     * @param referenceRoute эталонный маршрут для сравнения
     * @return количество удаленных маршрутов
     */
    public int removeGreater(Route referenceRoute) {
        List<Long> idsToRemove = collection.stream()
                .filter(route -> route.compareTo(referenceRoute) > 0)
                .map(Route::getId)
                .toList();

        if (idsToRemove.isEmpty()) {
            return 0;
        }

        if (routeRepository != null) {
            try {
                int deletedCount = routeRepository.deleteByIds(idsToRemove);
                if (deletedCount == 0) {
                    return 0;
                }
            } catch (SQLException e) {
                printer.println("Ошибка удаления маршрутов из БД: " + e.getMessage());
                return 0;
            }
        }

        int before = collection.size();
        collection.removeIf(route -> idsToRemove.contains(route.getId()));
        return before - collection.size();
    }

    public Route getById(long id){
        for (Route route : collection) {
            if (route.getId() == id) {
                return route;
            }
        }
        return null;
    }

    /**
     * Обновляет существующий маршрут в коллекции по указанному ID.
     * @param id ID маршрута для обновления
     * @param newRoute новые данные маршрута
     */
    public boolean update(long id, Route newRoute) {
        Route oldRoute = getById(id);
        if (oldRoute != null) {
            if (routeRepository != null) {
                try {
                    boolean updated = routeRepository.update(newRoute);
                    if (!updated) {
                        return false;
                    }
                } catch (SQLException e) {
                    printer.println("Ошибка обновления маршрута в БД: " + e.getMessage());
                    return false;
                }
            }
            collection.remove(oldRoute);
            newRoute.setId(id);
            collection.add(newRoute);
            return true;
        }
        return false;
    }

    /**
     * Группирует маршруты по координатам и возвращает карту с количеством маршрутов для каждой координаты.
     * @return карта, где ключ - координаты, значение - количество маршрутов
     */
    public Map<Coordinates, Long> groupCountingByCoordinates() {
        // groupingBy берет координаты как ключ и считает их
        return collection.stream().filter(route -> route.getCoordinates() != null).collect(Collectors.groupingBy(Route::getCoordinates, Collectors.counting()));
    }

    /**
     * Очищает коллекцию, удаляя все элементы.
     */
    public boolean clearCollection(){
        if (routeRepository != null) {
            try {
                routeRepository.deleteAll();
            } catch (SQLException e) {
                printer.println("Ошибка очистки коллекции в БД: " + e.getMessage());
                return false;
            }
        }
        collection.clear();
        return true;
    }

    public List<Route> getSortedByTo() {
        return collection.stream()
                .sorted(Comparator
                        .comparing((Route route) -> route.getTo() == null ? "" : route.getTo().getName())
                        .thenComparing(route -> route.getTo() == null ? 0 : route.getTo().getX())
                        .thenComparing(route -> route.getTo() == null ? 0 : route.getTo().getY())
                        .thenComparing(route -> route.getTo() == null ? 0L : route.getTo().getZ()))
                .toList();
    }

    public List<Route> filterLessThanDistance(long distance) {
        return collection.stream()
                .filter(route -> route.getDistance() < distance)
                .toList();
    }

    /**
     * Выводит информацию о коллекции: тип, дату инициализации и количество элементов.
     */
    public void infoCollection(){
        printer.println("Тип коллекции: " + collection.getClass().getName());
        printer.println("Дата инициализации: " + initializationDate);
        printer.println("Количество элементов в коллекции: " + collection.size());
    }

    public boolean loadFromRepository() {
        if (routeRepository == null) {
            return false;
        }
        try {
            setCollection(routeRepository.loadAll());
            return true;
        } catch (SQLException e) {
            printer.println("Ошибка загрузки коллекции из БД: " + e.getMessage());
            return false;
        }
    }
}
