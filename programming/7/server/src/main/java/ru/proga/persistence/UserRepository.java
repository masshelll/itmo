package ru.proga.persistence;

import ru.proga.security.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Регистрация и проверка пользователей в PostgreSQL.
 */
public class UserRepository {
    private final DatabaseManager databaseManager;

    public UserRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public boolean isLoginTaken(String login) throws SQLException {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(UserSql.EXISTS_LOGIN)) {
            statement.setString(1, login);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public boolean register(String login, String plainPassword) throws SQLException {
        if (login == null || login.isBlank()) {
            return false;
        }
        if (isLoginTaken(login)) {
            return false;
        }
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(UserSql.INSERT_USER)) {
            statement.setString(1, login.trim());
            statement.setString(2, PasswordHasher.sha1Hex(plainPassword));
            statement.executeUpdate();
            return true;
        }
    }

    public Optional<Integer> authenticate(String login, String plainPassword) throws SQLException {
        if (login == null || login.isBlank() || plainPassword == null) {
            return Optional.empty();
        }
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(UserSql.SELECT_ID_BY_LOGIN_AND_HASH)) {
            statement.setString(1, login.trim());
            statement.setString(2, PasswordHasher.sha1Hex(plainPassword));
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(resultSet.getInt("id"));
                }
            }
        }
        return Optional.empty();
    }
}
