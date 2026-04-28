package ru.proga.managers;

import ru.proga.utility.Coordinates;
import ru.proga.utility.Route;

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

    public CollectionManager() {
        this.collection = new TreeSet<>();
        this.initializationDate = LocalDateTime.now();
        this.printer = new PrintManager();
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
     * Добавляет новый маршрут в коллекцию с автоматическим присвоением ID.
     * @param route маршрут для добавления
     */
    public void addToCollection(Route route){
        long newId = collection.stream()
                .mapToLong(Route::getId)
                .max()
                .orElse(0L) + 1L;
        route.setCreationDate(LocalDateTime.now());
        route.setId(newId);
        collection.add(route);
    }

    /**
     * Удаляет маршрут из коллекции по указанному ID.
     * @param id ID маршрута для удаления
     * @return true если маршрут был удален, иначе false
     */
    public boolean removeById(long id){
        boolean removed = collection.removeIf(route -> route.getId() == id);
        return removed;
    }

    /**
     * Удаляет из коллекции все маршруты, которые больше указанного эталонного маршрута.
     * @param referenceRoute эталонный маршрут для сравнения
     * @return количество удаленных маршрутов
     */
    public int removeGreater(Route referenceRoute) {
        int initialSize = collection.size();
        collection = collection.stream()
                .filter(route -> route.compareTo(referenceRoute) <= 0)
                .collect(Collectors.toCollection(TreeSet::new));
        return initialSize - collection.size();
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
    public void update(long id, Route newRoute) {
        Route oldRoute = getById(id);
        if (oldRoute != null) {
            collection.remove(oldRoute);
            newRoute.setId(id);
            collection.add(newRoute);
        }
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
    public void clearCollection(){
        collection.clear();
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
}
