package managers;

import utility.Coordinates;
import utility.Route;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;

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

    public void setCollection(TreeSet<Route> collection) {
        this.collection = collection;
        this.initializationDate = LocalDateTime.now();
    }

    public void addToCollection(Route route){
        long maxId = 0;
        for (Route r : collection) {
            if (r.getId() > maxId) {
                maxId = r.getId();
            }
        }
        long newId = maxId + 1;
        route.setId(newId);
        collection.add(route);
    }

    public boolean removeById(long id){
        boolean removed = collection.removeIf(route -> route.getId() == id);
        return removed;
    }

    public int removeGreater(Route referenceRoute) {
        int initialSize = collection.size();
        collection.removeIf(route -> route.compareTo(referenceRoute) > 0);

        int finalSize = collection.size();
        return initialSize - finalSize; //возвращаем разницу(сколько удалили)
    }

    public Route getById(long id){
        for (Route route : collection) {
            if (route.getId() == id) {
                return route;
            }
        }
        return null;
    }

    public void update(long id, Route newRoute) {
        Route oldRoute = getById(id);
        if (oldRoute != null) {
            collection.remove(oldRoute);
            newRoute.setId(id);
            collection.add(newRoute);
        }
    }

    public Map<Coordinates, Long> groupCountingByCoordinates() {
        // groupingBy берет координаты как ключ и считает их
        return collection.stream().filter(route -> route.getCoordinates() != null).collect(Collectors.groupingBy(Route::getCoordinates, Collectors.counting()));
    }

    public void clearCollection(){
        collection.clear();
    }

    public void infoCollection(){
        printer.println
("Тип коллекции: " + collection.getClass().getName());
        printer.println
("Дата инициализации: " + initializationDate);
        printer.println
("Количество элементов в коллекции: " + collection.size());
    }
}
