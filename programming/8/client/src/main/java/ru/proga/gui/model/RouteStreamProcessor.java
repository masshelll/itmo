package ru.proga.gui.model;

import ru.proga.gui.localization.Localization;
import ru.proga.utility.Address;
import ru.proga.utility.Coordinates;
import ru.proga.utility.Location;
import ru.proga.utility.Route;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Фильтрация и сортировка маршрутов через Java Streams API (требование лабораторной).
 */
public final class RouteStreamProcessor {
    public static final int NO_FILTER_COLUMN = -1;

    private RouteStreamProcessor() {
    }

    public static List<Route> filterAndSort(
            List<Route> source,
            int filterColumn,
            String filterText,
            int sortColumn,
            boolean ascending
    ) {
        Stream<Route> stream = source.stream();

        if (filterColumn >= 0 && filterText != null && !filterText.isBlank()) {
            String needle = filterText.trim().toLowerCase(Locale.ROOT);
            stream = stream.filter(route -> cellText(route, filterColumn)
                    .toLowerCase(Locale.ROOT)
                    .contains(needle));
        }

        Comparator<Route> comparator = comparatorForColumn(sortColumn);
        stream = stream.sorted(ascending ? comparator : comparator.reversed());
        return stream.toList();
    }

    private static Comparator<Route> comparatorForColumn(int column) {
        return switch (column) {
            case 0 -> Comparator.comparingLong(Route::getId);
            case 1 -> Comparator.comparing(
                    Route::getName,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
            );
            case 2 -> Comparator.comparingInt(route -> intValue(route.getCoordinates() != null ? route.getCoordinates().getX() : 0));
            case 3 -> Comparator.comparingInt(route -> intValue(route.getCoordinates() != null ? route.getCoordinates().getY() : 0));
            case 4 -> Comparator.comparing(
                    route -> route.getCreationDate() != null ? route.getCreationDate() : java.time.LocalDateTime.MIN,
                    Comparator.naturalOrder()
            );
            case 5 -> Comparator.comparingDouble(route -> doubleValue(locationX(route.getFrom())));
            case 6 -> Comparator.comparingInt(route -> intValue(locationY(route.getFrom())));
            case 7 -> Comparator.comparingDouble(route -> doubleValue(locationZ(route.getFrom())));
            case 8 -> Comparator.comparingInt(route -> intValue(addressX(route.getTo())));
            case 9 -> Comparator.comparingInt(route -> intValue(addressY(route.getTo())));
            case 10 -> Comparator.comparingLong(route -> longValue(addressZ(route.getTo())));
            case 11 -> Comparator.comparing(
                    route -> addressName(route.getTo()),
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
            );
            case 12 -> Comparator.comparingLong(Route::getDistance);
            case 13 -> Comparator.comparingInt(Route::getOwnerId);
            default -> Comparator.comparingLong(Route::getId);
        };
    }

    static String cellText(Route route, int column) {
        return switch (column) {
            case 0 -> String.valueOf(route.getId());
            case 1 -> route.getName() != null ? route.getName() : "";
            case 2 -> String.valueOf(route.getCoordinates() != null ? route.getCoordinates().getX() : "");
            case 3 -> String.valueOf(route.getCoordinates() != null ? route.getCoordinates().getY() : "");
            case 4 -> Localization.formatDateTime(route.getCreationDate());
            case 5 -> String.valueOf(locationX(route.getFrom()));
            case 6 -> String.valueOf(locationY(route.getFrom()));
            case 7 -> String.valueOf(locationZ(route.getFrom()));
            case 8 -> String.valueOf(addressX(route.getTo()));
            case 9 -> String.valueOf(addressY(route.getTo()));
            case 10 -> String.valueOf(addressZ(route.getTo()));
            case 11 -> addressName(route.getTo());
            case 12 -> String.valueOf(route.getDistance());
            case 13 -> String.valueOf(route.getOwnerId());
            default -> "";
        };
    }

    private static int intValue(Object value) {
        if (value instanceof Integer integer) {
            return integer;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        return 0;
    }

    private static long longValue(Object value) {
        if (value instanceof Long longValue) {
            return longValue;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        return 0L;
    }

    private static double doubleValue(Object value) {
        if (value instanceof Double doubleValue) {
            return doubleValue;
        }
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        return 0.0;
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
        return to != null && to.getName() != null ? to.getName() : "";
    }
}
