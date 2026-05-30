package ru.proga.gui.model;

import ru.proga.utility.Address;
import ru.proga.utility.Coordinates;
import ru.proga.utility.Location;
import ru.proga.utility.Route;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Модель данных для {@link javax.swing.JTable}: одна строка — один {@link Route}.
 */
public class RouteTableModel extends AbstractTableModel {
    public static final String[] COLUMN_NAMES = {
            "ID",
            "Имя",
            "X",
            "Y",
            "Дата создания",
            "From X",
            "From Y",
            "From Z",
            "To X",
            "To Y",
            "To Z",
            "To имя",
            "Distance",
            "Owner ID"
    };

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final List<Route> routes = new ArrayList<>();

    public void setRoutes(List<Route> newRoutes) {
        routes.clear();
        if (newRoutes != null) {
            routes.addAll(newRoutes);
        }
        fireTableDataChanged();
    }

    public List<Route> getRoutes() {
        return List.copyOf(routes);
    }

    public Route getRouteAt(int row) {
        if (row < 0 || row >= routes.size()) {
            return null;
        }
        return routes.get(row);
    }

    @Override
    public int getRowCount() {
        return routes.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMN_NAMES.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMN_NAMES[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Route route = routes.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> route.getId();
            case 1 -> route.getName();
            case 2 -> coordX(route.getCoordinates());
            case 3 -> coordY(route.getCoordinates());
            case 4 -> route.getCreationDate() != null
                    ? route.getCreationDate().format(DATE_FORMAT)
                    : "";
            case 5 -> locationX(route.getFrom());
            case 6 -> locationY(route.getFrom());
            case 7 -> locationZ(route.getFrom());
            case 8 -> addressX(route.getTo());
            case 9 -> addressY(route.getTo());
            case 10 -> addressZ(route.getTo());
            case 11 -> addressName(route.getTo());
            case 12 -> route.getDistance();
            case 13 -> route.getOwnerId();
            default -> "";
        };
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return switch (columnIndex) {
            case 0, 12, 13 -> Long.class;
            case 2, 3, 6, 8, 9, 10 -> Integer.class;
            case 5, 7 -> Double.class;
            default -> String.class;
        };
    }

    private static Object coordX(Coordinates coordinates) {
        return coordinates != null ? coordinates.getX() : "";
    }

    private static Object coordY(Coordinates coordinates) {
        return coordinates != null ? coordinates.getY() : "";
    }

    private static Object locationX(Location from) {
        return from != null && from.getX() != null ? from.getX() : "";
    }

    private static Object locationY(Location from) {
        return from != null && from.getY() != null ? from.getY() : "";
    }

    private static Object locationZ(Location from) {
        return from != null ? from.getZ() : "";
    }

    private static Object addressX(Address to) {
        return to != null ? to.getX() : "";
    }

    private static Object addressY(Address to) {
        return to != null ? to.getY() : "";
    }

    private static Object addressZ(Address to) {
        return to != null ? to.getZ() : "";
    }

    private static Object addressName(Address to) {
        return to != null && to.getName() != null ? to.getName() : "";
    }
}
