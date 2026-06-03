package ru.proga.gui.model;

import ru.proga.gui.localization.Localization;
import ru.proga.utility.Address;
import ru.proga.utility.Coordinates;
import ru.proga.utility.Location;
import ru.proga.utility.Route;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Модель таблицы: полный список с сервера и отображаемый список после Streams-фильтра/сортировки.
 */
public class RouteTableModel extends AbstractTableModel {
    private static final String[] COLUMN_KEYS = Localization.columnKeys();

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
    }

    /** Загрузить данные с сервера (без фильтра — показать всё). */
    public void setAllRoutes(List<Route> newRoutes) {
        allRoutes.clear();
        if (newRoutes != null) {
            allRoutes.addAll(newRoutes);
        }
        displayedRoutes.clear();
        displayedRoutes.addAll(allRoutes);
        fireTableDataChanged();
        fireTableRowsUpdated(0, Math.max(0, displayedRoutes.size() - 1));
    }

    /**
     * Применить фильтр и сортировку через {@link RouteStreamProcessor}.
     */
    public void applyStreamView(int filterColumn, String filterText, int sortColumn, boolean ascending) {
        displayedRoutes.clear();
        displayedRoutes.addAll(RouteStreamProcessor.filterAndSort(
                allRoutes,
                filterColumn,
                filterText,
                sortColumn,
                ascending
        ));
        fireTableDataChanged();
        fireTableRowsUpdated(0, Math.max(0, displayedRoutes.size() - 1));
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
