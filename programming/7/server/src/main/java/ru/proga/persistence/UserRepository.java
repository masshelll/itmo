package ru.proga.persistence;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Репозиторий пользователей (пока используется для системного пользователя).
 */
public class UserRepository {
    private final DatabaseManager databaseManager;

    public UserRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public int ensureSystemUser(String login, String plainPassword) throws SQLException {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement insertStatement = connection.prepareStatement(UserSql.INSERT_IF_ABSENT);
             PreparedStatement selectStatement = connection.prepareStatement(UserSql.SELECT_ID_BY_LOGIN)) {
            insertStatement.setString(1, login);
            insertStatement.setString(2, sha1Hex(plainPassword));
            insertStatement.executeUpdate();

            selectStatement.setString(1, login);
            try (ResultSet resultSet = selectStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("id");
                }
            }
        }
        throw new SQLException("Не удалось получить ID системного пользователя.");
    }

    private static String sha1Hex(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] hash = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-1 не поддерживается в текущей JVM.", e);
        }
    }
}
