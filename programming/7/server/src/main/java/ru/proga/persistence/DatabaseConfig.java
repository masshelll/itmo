package ru.proga.persistence;

/**
 * Конфигурация подключения к PostgreSQL.
 */
public record DatabaseConfig(String url, String user, String password) {
}
