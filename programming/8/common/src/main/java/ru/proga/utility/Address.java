package ru.proga.utility;

import java.io.Serializable;

/**
 * Класс для представления адреса назначения.
 * Содержит координаты X, Y, Z и название места с ограничением на длину названия.
 */
public class Address implements Serializable {
    private static final long serialVersionUID = 1L;
    private int x;
    private int y;
    private long z;
    private String name; //Длина строки не должна быть больше 385, Поле не может быть null
    public static final int NAME_MAX_LENGTH = 385;

    public Address(int x, int y, long z, String name) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.name = name;
    }

    public Address() {

    }

    /**
     * Устанавливает название места с проверкой длины.
     * @param name новое название места (<= 385 символов)
     * @throws IllegalArgumentException если длина имени > 385
     */
    public void setName(String name) {
        if (name.length() > NAME_MAX_LENGTH) throw new IllegalArgumentException("Слишком длинное имя(>385)");
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public long getZ() {
        return z;
    }

    public void setZ(long z) {
        this.z = z;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public boolean validate() {
        return name != null && !name.isEmpty() && name.length() <= NAME_MAX_LENGTH;
    }

    @Override
    public String toString() {
        return "Address{" +
                "x=" + x +
                ", y=" + y +
                ", z=" + z +
                ", name='" + name + '\'' +
                '}';
    }
}

