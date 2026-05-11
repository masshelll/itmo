package ru.proga.bootstrap;

/**
 * Конфигурация запуска сервера.
 */
public record ServerConfig(
        String fileName,
        int port,
        String dbUrl,
        String dbUser,
        String dbPassword
) {
    private static final String DEFAULT_DB_URL = "jdbc:postgresql://localhost:5434/studs";
    private static final String DEFAULT_DB_USER = "1";
    private static final String DEFAULT_DB_PASSWORD = "1";
    private static final int DEFAULT_PORT = 1515;

    public static ServerConfig fromArgs(String[] args) {
        String fileName = (args.length > 0) ? args[0] : "data.xml";
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : DEFAULT_PORT;
        String dbUrl = (args.length > 2) ? args[2] : DEFAULT_DB_URL;
        String dbUser = (args.length > 3) ? args[3] : DEFAULT_DB_USER;
        String dbPassword = (args.length > 4) ? args[4] : DEFAULT_DB_PASSWORD;
        return new ServerConfig(fileName, port, dbUrl, dbUser, dbPassword);
    }
}
