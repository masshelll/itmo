package utility;

import java.util.Objects;

public class Coordinates {
    private int x; //Значение поля должно быть больше -414
    private int y; //Значение поля должно быть больше -275

    public Coordinates(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Coordinates() {

    }

    public void setX(int x) {
        if (x <= -414) throw new IllegalArgumentException("Слишком маленькое значение x(<=-414)");
        this.x = x;
    }

    public void setY(int y) {
        if (y <= -275) throw new IllegalArgumentException("Слишком маленькое значение y(<=-275)");
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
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
