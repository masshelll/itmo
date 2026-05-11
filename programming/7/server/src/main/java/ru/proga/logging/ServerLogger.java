package ru.proga.logging;

import java.util.logging.Level;
import java.util.logging.Logger;

public final class ServerLogger {
    private static final Logger LOGGER = Logger.getLogger(ServerLogger.class.getName());

    private ServerLogger() {
    }

    public static void logServerStarted(int port) {
        LOGGER.info("Сервер запущен на порту " + port);
    }

    public static void logNewConnection(String remoteAddress) {
        LOGGER.info("Получено новое подключение: " + remoteAddress);
    }

    public static void logRequestReceived(String commandName) {
        LOGGER.info("Получен запрос: команда '" + commandName + "'.");
    }

    public static void logResponseSent() {
        LOGGER.info("Ответ успешно отправлен.");
    }

    public static void logError(String message, Exception exception) {
        LOGGER.log(Level.WARNING, message, exception);
    }
}
