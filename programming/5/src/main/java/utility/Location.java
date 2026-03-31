package utility;

public class Location {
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

    public void setX(Double x) {
        if (x == null) throw new IllegalArgumentException("X не может быть null");
        this.x = x;
    }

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

    @Override
    public String toString() {
        return "Location{" +
                "x=" + x +
                ", y=" + y +
                ", z=" + z +
                '}';
    }

}
