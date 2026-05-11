package ru.proga.persistence;

/**
 * SQL-константы для таблицы users.
 */
public final class UserSql {
    public static final String INSERT_IF_ABSENT = """
            INSERT INTO users(login, password_hash)
            VALUES (?, ?)
            ON CONFLICT(login) DO NOTHING
            """;

    public static final String SELECT_ID_BY_LOGIN = "SELECT id FROM users WHERE login = ?";

    private UserSql() {
    }
}
