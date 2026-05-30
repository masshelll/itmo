package ru.proga.bd;

/**
 * Конфигурация подключения к PostgreSQL.
 */
public record DatabaseConfig(String url, String user, String password) {
}
