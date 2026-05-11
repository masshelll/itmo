package ru.proga.persistence;

import ru.proga.utility.Address;
import ru.proga.utility.Coordinates;
import ru.proga.utility.Location;
import ru.proga.utility.Route;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;

/**
 * Репозиторий маршрутов для PostgreSQL.
 */
public class RouteRepository {
    private final DatabaseManager databaseManager;

    public RouteRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public TreeSet<Route> loadAll() throws SQLException {
        TreeSet<Route> routes = new TreeSet<>();
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(RouteSql.SELECT_ALL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                routes.add(mapRoute(resultSet));
            }
        }
        return routes;
    }

    public Route insert(Route route, int ownerId) throws SQLException {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(RouteSql.INSERT)) {
            statement.setString(1, route.getName());
            statement.setLong(2, route.getDistance());
            statement.setInt(3, route.getCoordinates().getX());
            statement.setInt(4, route.getCoordinates().getY());
            bindLocation(statement, 5, route.getFrom());
            statement.setInt(8, route.getTo().getX());
            statement.setInt(9, route.getTo().getY());
            statement.setLong(10, route.getTo().getZ());
            statement.setString(11, route.getTo().getName());
            statement.setInt(12, ownerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("БД не вернула id для нового маршрута.");
                }
                route.setId(resultSet.getLong("id"));
                Timestamp timestamp = resultSet.getTimestamp("creation_date");
                route.setCreationDate(timestamp.toLocalDateTime());
                route.setOwnerId(ownerId);
                return route;
            }
        }
    }

    public boolean update(Route route, int ownerId) throws SQLException {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(RouteSql.UPDATE_BY_ID)) {
            statement.setString(1, route.getName());
            statement.setTimestamp(2, Timestamp.valueOf(route.getCreationDate()));
            statement.setLong(3, route.getDistance());
            statement.setInt(4, route.getCoordinates().getX());
            statement.setInt(5, route.getCoordinates().getY());
            bindLocation(statement, 6, route.getFrom());
            statement.setInt(9, route.getTo().getX());
            statement.setInt(10, route.getTo().getY());
            statement.setLong(11, route.getTo().getZ());
            statement.setString(12, route.getTo().getName());
            statement.setLong(13, route.getId());
            statement.setInt(14, ownerId);
            return statement.executeUpdate() > 0;
        }
    }

    public Optional<LocalDateTime> findCreationDateByIdAndOwner(long id, int ownerId) throws SQLException {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(RouteSql.SELECT_CREATION_DATE_BY_ID_AND_OWNER)) {
            statement.setLong(1, id);
            statement.setInt(2, ownerId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                Timestamp timestamp = resultSet.getTimestamp("creation_date");
                return Optional.of(timestamp.toLocalDateTime());
            }
        }
    }

    public boolean deleteById(long id, int ownerId) throws SQLException {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(RouteSql.DELETE_BY_ID)) {
            statement.setLong(1, id);
            statement.setInt(2, ownerId);
            return statement.executeUpdate() > 0;
        }
    }

    public int deleteByIds(List<Long> ids, int ownerId) throws SQLException {
        if (ids.isEmpty()) {
            return 0;
        }
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) {
                placeholders.append(", ");
            }
            placeholders.append("?");
        }
        String sql = RouteSql.DELETE_BY_IDS_TEMPLATE.formatted(placeholders);
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < ids.size(); i++) {
                statement.setLong(i + 1, ids.get(i));
            }
            statement.setInt(ids.size() + 1, ownerId);
            return statement.executeUpdate();
        }
    }

    public int deleteAllByOwner(int ownerId) throws SQLException {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement deleteStatement = connection.prepareStatement(RouteSql.DELETE_ALL_BY_OWNER)) {
            deleteStatement.setInt(1, ownerId);
            int deleted = deleteStatement.executeUpdate();
            if (countRoutes(connection) == 0) {
                try (PreparedStatement reset = connection.prepareStatement(RouteSql.RESET_ROUTE_ID_SEQUENCE)) {
                    reset.executeUpdate();
                }
            }
            return deleted;
        }
    }

    private static int countRoutes(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(RouteSql.COUNT_ROUTES);
             ResultSet rs = statement.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    private static void bindLocation(PreparedStatement statement, int startIndex, Location from) throws SQLException {
        if (from == null) {
            statement.setNull(startIndex, java.sql.Types.DOUBLE);
            statement.setNull(startIndex + 1, java.sql.Types.INTEGER);
            statement.setNull(startIndex + 2, java.sql.Types.DOUBLE);
            return;
        }
        statement.setDouble(startIndex, from.getX());
        statement.setInt(startIndex + 1, from.getY());
        statement.setDouble(startIndex + 2, from.getZ());
    }

    private static Route mapRoute(ResultSet resultSet) throws SQLException {
        long id = resultSet.getLong("id");
        String name = resultSet.getString("name");
        LocalDateTime creationDate = resultSet.getTimestamp("creation_date").toLocalDateTime();
        long distance = resultSet.getLong("distance");
        Coordinates coordinates = new Coordinates(
                resultSet.getInt("coords_x"),
                resultSet.getInt("coords_y")
        );

        Double fromX = (Double) resultSet.getObject("loc_from_x");
        Integer fromY = (Integer) resultSet.getObject("loc_from_y");
        Double fromZ = (Double) resultSet.getObject("loc_from_z");
        Location from = null;
        if (fromX != null && fromY != null && fromZ != null) {
            from = new Location(fromX, fromY, fromZ);
        }

        Address to = new Address(
                resultSet.getInt("addr_to_x"),
                resultSet.getInt("addr_to_y"),
                resultSet.getLong("addr_to_z"),
                resultSet.getString("addr_to_name")
        );

        Route route = new Route(id, name, coordinates, creationDate, from, to, distance);
        route.setOwnerId(resultSet.getInt("owner_id"));
        return route;
    }
}