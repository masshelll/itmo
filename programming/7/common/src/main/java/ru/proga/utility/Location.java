package ru.proga.utility;

import java.io.Serializable;

/**
 * Класс для представления локации (местоположения).
 */
public class Location implements Serializable {
    private static final long serialVersionUID = 1L;
    private Double x; //Поле не может быть null
    private Integer y; //Поле не может быть null
    private double z;

    public Location(Double x, Integer y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Location() {
    }

    /**
     * Устанавливает координату X с проверкой на null.
     * @param x новая координата X (не null)
     * @throws IllegalArgumentException если x == null
     */
    public void setX(Double x) {
        if (x == null) throw new IllegalArgumentException("X не может быть null");
        this.x = x;
    }

    /**
     * Устанавливает координату Y с проверкой на null.
     * @param y новая координата Y (не null)
     * @throws IllegalArgumentException если y == null
     */
    public void setY(Integer y) {
        if (y == null) throw new IllegalArgumentException("Y не может быть null");
        this.y = y;
    }

    public Double getX() {
        return x;
    }

    public Integer getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public boolean validate() {
        return x != null && y != null;
    }

    @Override
    public String toString() {
        return "Location{" +
                "x=" + x +
                ", y=" + y +
                ", z=" + z +
                '}';
    }

}
