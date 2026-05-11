package ru.proga.utility;

import java.io.Serializable;
import java.util.Objects;

/**
 * Класс для представления координат маршрута.
 * Содержит координаты X и Y с ограничениями на минимальные значения.
 */
public class Coordinates implements Serializable {
    private static final long serialVersionUID = 1L;
    private int x; //Значение поля должно быть больше -414
    private int y; //Значение поля должно быть больше -275
    public static final int X_MIN = -414;
    public static final int Y_MIN = -275;


    public Coordinates(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Coordinates() {

    }

    /**
     * Устанавливает координату X с проверкой ограничения.
     * @param x новое значение координаты X (> -414)
     * @throws IllegalArgumentException если x <= -414
     */
    public void setX(int x) {
        if (x <= X_MIN) throw new IllegalArgumentException("Слишком маленькое значение x(<=-414)");
        this.x = x;
    }

    /**
     * Устанавливает координату Y с проверкой ограничения.
     * @param y новое значение координаты Y (> -275)
     * @throws IllegalArgumentException если y <= -275
     */
    public void setY(int y) {
        if (y <= Y_MIN) throw new IllegalArgumentException("Слишком маленькое значение y(<=-275)");
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean validate() {
        return x > X_MIN && y > Y_MIN;
    }

    @Override
    public String toString() {
        return "Coordinates{" +
                "x=" + x +
                ", y=" + y +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Coordinates that = (Coordinates) o;
        return x == that.x && y == that.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}
