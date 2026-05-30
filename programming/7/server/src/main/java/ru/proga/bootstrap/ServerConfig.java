package ru.proga.bootstrap;

/**
 * Конфигурация запуска сервера.
 */
public record ServerConfig(
        String legacyFileName,
        int port,
        String dbUrl,
        String dbUser,
        String dbPassword
) {
    private static final String url = System.getenv("DEFAULT_DB_URL");
    private static final String user = System.getenv("DEFAULT_DB_USER");
    private static final String password = System.getenv("DEFAULT_DB_PASSWORD");
    private static final int DEFAULT_PORT = 50458;

    public static ServerConfig fromArgs(String[] args) {
        String legacyFileName = (args.length > 0) ? args[0] : "data.xml";
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : DEFAULT_PORT;
        String dbUrl = (args.length > 2) ? args[2] : url;
        String dbUser = (args.length > 3) ? args[3] : user;
        String dbPassword = (args.length > 4) ? args[4] : password;
        return new ServerConfig(legacyFileName, port, dbUrl, dbUser, dbPassword);
    }
}
