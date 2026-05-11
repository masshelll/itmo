package ru.proga.utility;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Класс для представления маршрута.
 * Реализует интерфейс Comparable для сравнения маршрутов по дистанции и ID.
 * Содержит информацию о маршруте: ID, имя, координаты, дата создания, точки отправления/назначения и дистанция.
 */
public class Route implements Comparable<Route>, Serializable {
    private static final long serialVersionUID = 1L;
    private long id; //Значение поля должно быть больше 0, Значение этого поля должно быть уникальным, Значение этого поля должно генерироваться автоматически
    private String name; //Поле не может быть null, Строка не может быть пустой
    private Coordinates coordinates; //Поле не может быть null
    private java.time.LocalDateTime creationDate; //Поле не может быть null, Значение этого поля должно генерироваться автоматически
    private Location from; //Поле может быть null
    private Address to; //Поле не может быть null
    private long distance;//Значение поля должно быть больше 1
    /** Владелец маршрута (id пользователя в БД). Для новых объектов с клиента — 0 до сохранения на сервере. */
    private int ownerId;

    public Route(long id, String name, Coordinates coordinates, LocalDateTime creationDate, Location from, Address to, long distance) {
        this.id = id;
        this.name = name;
        this.coordinates = coordinates;
        this.creationDate = creationDate;
        this.from = from;
        this.to = to;
        this.distance = distance;
        this.ownerId = 0;
    }

    public Route() {

    }

    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    /**
     * Устанавливает ID маршрута с проверкой.
     * @param id новый ID маршрута (>= 0)
     * @throws IllegalArgumentException если id < 0
     */
    public void setId(long id) {
        if (id < 0) throw new IllegalArgumentException("ID не может быть отрицательным");
        this.id = id;
    }

    /**
     * Устанавливает название маршрута с проверкой.
     * @param name новое название маршрута (не null, не пустое)
     * @throws IllegalArgumentException если name == null или пустое
     */
    public void setName(String name) {
        if (name == null) throw new IllegalArgumentException("Имя не может быть null");
        if (name.isEmpty()) throw new IllegalArgumentException("Имя не может быть пустым");
        this.name = name;
    }

    /**
     * Устанавливает координаты маршрута с проверкой.
     * @param coordinates новые координаты маршрута (не null)
     * @throws IllegalArgumentException если coordinates == null
     */
    public void setCoordinates(Coordinates coordinates) {
        if (coordinates == null) throw new IllegalArgumentException("Координаты не могут быть null");
        this.coordinates = coordinates;
    }

    /**
     * Устанавливает дату создания маршрута с проверкой.
     * @param creationDate новая дата создания (не null)
     * @throws IllegalArgumentException если creationDate == null
     */
    public void setCreationDate(java.time.LocalDateTime creationDate) {
        if (creationDate == null) throw new IllegalArgumentException("Дата не может быть null");
        this.creationDate = creationDate;
    }
    
    /**
     * Устанавливает точку отправления маршрута.
     * @param from новая точка отправления (может быть null)
     */
    public void setFrom(Location from) {
        this.from = from;
    }

    /**
     * Устанавливает точку назначения маршрута с проверкой.
     * @param to новая точка назначения (не null)
     * @throws IllegalArgumentException если to == null
     */
    public void setTo(Address to) {
        if (to == null) throw new IllegalArgumentException("to не может быть null");
        this.to = to;
    }

    /**
     * Устанавливает дистанцию маршрута с проверкой.
     * @param distance новая дистанция (> 1)
     * @throws IllegalArgumentException если distance < 1
     */
    public void setDistance(long distance) {
        if (distance < 1) throw new IllegalArgumentException("Расстояние не может быть меньше 1");
        this.distance = distance;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public Location getFrom() {
        return from;
    }

    public Address getTo() {
        return to;
    }

    public long getId() {
        return id;
    }

    @Override
    public String toString() {
        return "Route{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", coordinates=" + coordinates +
                ", creationDate=" + creationDate +
                ", from=" + from +
                ", to=" + to +
                ", distance=" + distance +
                ", ownerId=" + ownerId +
                '}';
    }

    /**
     * Сравнивает маршрут с другим маршрутом.
     * Сначала сравнивает по дистанции, затем по ID.
     * @param other другой маршрут для сравнения
     * @return отрицательное число, ноль или положительное число если этот маршрут меньше, равен или больше другого
     */
    @Override
    public int compareTo(Route other) {
        int result = Long.compare(this.distance, other.distance);

        if (result == 0) {
            return Long.compare(this.id, other.id);
        }
        return result;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public long getDistance() {
        return distance;
    }

    public boolean validate() {
        return id > 0
                && name != null
                && !name.isEmpty()
                && coordinates != null
                && coordinates.validate()
                && creationDate != null
                && (from == null || from.validate())
                && to != null
                && to.validate()
                && distance > 1;
    }
}
