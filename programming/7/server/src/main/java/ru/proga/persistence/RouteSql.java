package ru.proga.persistence;

/**
 * SQL-константы для таблицы routes.
 */
public final class RouteSql {
    public static final String SELECT_ALL = "SELECT * FROM routes ORDER BY id";
    public static final String SELECT_CREATION_DATE_BY_ID_AND_OWNER =
            "SELECT creation_date FROM routes WHERE id = ? AND owner_id = ?";

    public static final String INSERT = """
            INSERT INTO routes(
                name, distance,
                coords_x, coords_y,
                loc_from_x, loc_from_y, loc_from_z,
                addr_to_x, addr_to_y, addr_to_z, addr_to_name,
                owner_id
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING id, creation_date
            """;

    public static final String UPDATE_BY_ID = """
            UPDATE routes
               SET name = ?,
                   creation_date = ?,
                   distance = ?,
                   coords_x = ?,
                   coords_y = ?,
                   loc_from_x = ?,
                   loc_from_y = ?,
                   loc_from_z = ?,
                   addr_to_x = ?,
                   addr_to_y = ?,
                   addr_to_z = ?,
                   addr_to_name = ?
             WHERE id = ? AND owner_id = ?
            """;

    public static final String DELETE_BY_ID = "DELETE FROM routes WHERE id = ? AND owner_id = ?";
    public static final String DELETE_ALL = "DELETE FROM routes";
    public static final String DELETE_ALL_BY_OWNER = "DELETE FROM routes WHERE owner_id = ?";
    public static final String RESET_ROUTE_ID_SEQUENCE = "ALTER SEQUENCE route_id_seq RESTART WITH 1";
    public static final String DELETE_BY_IDS_TEMPLATE = "DELETE FROM routes WHERE id IN (%s) AND owner_id = ?";
    public static final String COUNT_ROUTES = "SELECT COUNT(*) FROM routes";

    private RouteSql() {
    }
}
