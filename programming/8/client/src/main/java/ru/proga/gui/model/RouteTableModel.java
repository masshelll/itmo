package ru.proga.gui.model;

import ru.proga.gui.localization.Localization;
import ru.proga.utility.Address;
import ru.proga.utility.Coordinates;
import ru.proga.utility.Location;
import ru.proga.utility.Route;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Модель таблицы.
 */
public class RouteTableModel extends AbstractTableModel {
    private static final String[] COLUMN_KEYS = Localization.columnKeys();

    public static final int CREATION_DATE_COLUMN = 4;

    private final List<Route> allRoutes = new ArrayList<>();
    private final List<Route> displayedRoutes = new ArrayList<>();
    private final Runnable localeListener = this::onLocaleChanged;

    public RouteTableModel() {
        Localization.addLocaleChangeListener(localeListener);
    }

    public void dispose() {
        Localization.removeLocaleChangeListener(localeListener);
    }

    private void onLocaleChanged() {
        fireTableStructureChanged();
        fireTableDataChanged();
    }

    public void setAllRoutes(List<Route> newRoutes) {
        allRoutes.clear();
        if (newRoutes != null) {
            allRoutes.addAll(newRoutes);
        }
        displayedRoutes.clear();
        displayedRoutes.addAll(allRoutes);
        fireTableDataChanged();
    }

    /**
     * Обновить данные с сервера только если коллекция реально изменилась.
     * @return {@code true}, если таблицу нужно перерисовать
     */
    public boolean replaceAllRoutesIfChanged(List<Route> newRoutes) {
        List<Route> incoming = newRoutes != null ? new ArrayList<>(newRoutes) : List.of();
        if (routesSnapshotEqual(allRoutes, incoming)) {
            return false;
        }
        allRoutes.clear();
        allRoutes.addAll(incoming);
        return true;
    }

    /**
     * Применить фильтр и сортировку через {@link RouteStreamProcessor}.
     */
    public void applyStreamView(int filterColumn, String filterText, int sortColumn, boolean ascending) {
        applyStreamViewInternal(filterColumn, filterText, sortColumn, ascending, true);
    }

    public boolean applyStreamViewIfChanged(int filterColumn, String filterText, int sortColumn, boolean ascending) {
        return applyStreamViewInternal(filterColumn, filterText, sortColumn, ascending, false);
    }

    private boolean applyStreamViewInternal(
            int filterColumn,
            String filterText,
            int sortColumn,
            boolean ascending,
            boolean forceUpdate
    ) {
        List<Route> next = RouteStreamProcessor.filterAndSort(
                allRoutes,
                filterColumn,
                filterText,
                sortColumn,
                ascending
        );
        if (!forceUpdate && routesSnapshotEqual(displayedRoutes, next)) {
            return false;
        }
        displayedRoutes.clear();
        displayedRoutes.addAll(next);
        fireTableDataChanged();
        return true;
    }

    public static boolean routesSnapshotEqual(List<Route> left, List<Route> right) {
        if (left.size() != right.size()) {
            return false;
        }
        List<Route> a = new ArrayList<>(left);
        List<Route> b = new ArrayList<>(right);
        a.sort(Comparator.comparingLong(Route::getId));
        b.sort(Comparator.comparingLong(Route::getId));
        for (int i = 0; i < a.size(); i++) {
            if (!routeFieldsEqual(a.get(i), b.get(i))) {
                return false;
            }
        }
        return true;
    }

    private static boolean routeFieldsEqual(Route left, Route right) {
        if (left.getId() != right.getId()
                || left.getDistance() != right.getDistance()
                || left.getOwnerId() != right.getOwnerId()) {
            return false;
        }
        if (!Objects.equals(left.getName(), right.getName())) {
            return false;
        }
        Coordinates leftCoords = left.getCoordinates();
        Coordinates rightCoords = right.getCoordinates();
        if (leftCoords == null || rightCoords == null) {
            if (leftCoords != rightCoords) {
                return false;
            }
        } else if (leftCoords.getX() != rightCoords.getX() || leftCoords.getY() != rightCoords.getY()) {
            return false;
        }
        Location leftFrom = left.getFrom();
        Location rightFrom = right.getFrom();
        if (leftFrom == null || rightFrom == null) {
            if (leftFrom != rightFrom) {
                return false;
            }
        } else if (!Objects.equals(leftFrom.getX(), rightFrom.getX())
                || !Objects.equals(leftFrom.getY(), rightFrom.getY())) {
            return false;
        }
        Address leftTo = left.getTo();
        Address rightTo = right.getTo();
        if (leftTo == null || rightTo == null) {
            if (leftTo != rightTo) {
                return false;
            }
        } else if (leftTo.getX() != rightTo.getX() || leftTo.getY() != rightTo.getY()) {
            return false;
        }
        return true;
    }

    public int allRouteCount() {
        return allRoutes.size();
    }

    public int displayedRouteCount() {
        return displayedRoutes.size();
    }

    public List<Route> getDisplayedRoutes() {
        return List.copyOf(displayedRoutes);
    }

    public Route getRouteAt(int row) {
        if (row < 0 || row >= displayedRoutes.size()) {
            return null;
        }
        return displayedRoutes.get(row);
    }

    public String creationDateTooltip(int row) {
        Route route = getRouteAt(row);
        if (route == null || route.getCreationDate() == null) {
            return null;
        }
        return Localization.formatDateTimeFull(route.getCreationDate());
    }

    @Override
    public int getRowCount() {
        return displayedRoutes.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMN_KEYS.length;
    }

    @Override
    public String getColumnName(int column) {
        return Localization.get(COLUMN_KEYS[column]);
    }

    public static int columnCount() {
        return COLUMN_KEYS.length;
    }

    public static String columnKey(int column) {
        return COLUMN_KEYS[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Route route = displayedRoutes.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> formatLong(route.getId());
            case 1 -> nullToEmpty(route.getName());
            case 2 -> formatInt(coordX(route.getCoordinates()));
            case 3 -> formatInt(coordY(route.getCoordinates()));
            case 4 -> Localization.formatDateTime(route.getCreationDate());
            case 5 -> formatDouble(locationX(route.getFrom()));
            case 6 -> formatInt(locationY(route.getFrom()));
            case 7 -> formatDouble(locationZ(route.getFrom()));
            case 8 -> formatInt(addressX(route.getTo()));
            case 9 -> formatInt(addressY(route.getTo()));
            case 10 -> formatLong(addressZ(route.getTo()));
            case 11 -> addressName(route.getTo());
            case 12 -> formatLong(route.getDistance());
            case 13 -> formatInt(route.getOwnerId());
            default -> "";
        };
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return String.class;
    }

    private static String nullToEmpty(String value) {
        return value != null ? value : "";
    }

    private static String formatInt(Object value) {
        if (value == null || value instanceof String s && s.isEmpty()) {
            return "";
        }
        return String.valueOf(value);
    }

    private static String formatLong(Object value) {
        if (value == null || value instanceof String s && s.isEmpty()) {
            return "";
        }
        return String.valueOf(value);
    }

    private static String formatDouble(Object value) {
        if (value == null || value instanceof String s && s.isEmpty()) {
            return "";
        }
        return String.valueOf(value);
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

    private static String addressName(Address to) {
        if (to == null || to.getName() == null) {
            return "";
        }
        return to.getName();
    }
}
