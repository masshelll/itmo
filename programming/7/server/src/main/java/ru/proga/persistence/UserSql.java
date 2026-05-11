package ru.proga.persistence;

/**
 * SQL-константы для таблицы users.
 */
public final class UserSql {
    public static final String INSERT_USER = """
            INSERT INTO users(login, password_hash)
            VALUES (?, ?)
            """;

    public static final String SELECT_ID_BY_LOGIN_AND_HASH = """
            SELECT id FROM users WHERE login = ? AND password_hash = ?
            """;

    public static final String EXISTS_LOGIN = "SELECT 1 FROM users WHERE login = ? LIMIT 1";

    private UserSql() {
    }
}
