package ru.proga.bootstrap;

import ru.proga.managers.CollectionManager;
import ru.proga.managers.CommandManager;
import ru.proga.managers.PrintManager;
import ru.proga.persistence.DatabaseConfig;
import ru.proga.persistence.DatabaseManager;
import ru.proga.persistence.RouteRepository;
import ru.proga.persistence.UserRepository;

import java.sql.SQLException;

/**
 * Инициализация компонентов сервера и начальной коллекции.
 */
public class ServerInitializer {
    private final ServerCommandRegistrar commandRegistrar;

    public ServerInitializer(ServerCommandRegistrar commandRegistrar) {
        this.commandRegistrar = commandRegistrar;
    }

    public ServerComponents initialize(ServerConfig config) {
        PrintManager printer = new PrintManager();
        CollectionManager collectionManager = new CollectionManager();
        DatabaseManager databaseManager = new DatabaseManager(
                new DatabaseConfig(config.dbUrl(), config.dbUser(), config.dbPassword())
        );
        RouteRepository routeRepository = new RouteRepository(databaseManager);
        UserRepository userRepository = new UserRepository(databaseManager);
        CommandManager commandManager = new CommandManager(printer, collectionManager, userRepository);

        configurePersistence(collectionManager, routeRepository);
        loadInitialCollection(collectionManager, printer);
        commandRegistrar.registerDefaultCommands(commandManager, collectionManager, printer, userRepository);

        return new ServerComponents(printer, collectionManager, commandManager, routeRepository);
    }

    private void configurePersistence(
            CollectionManager collectionManager,
            RouteRepository routeRepository
    ) throws IllegalStateException {
        collectionManager.configurePersistence(routeRepository);
    }

    private void loadInitialCollection(CollectionManager collectionManager, PrintManager printer) {
        try {
            collectionManager.loadFromRepository();
            printer.println("Коллекция загружена из PostgreSQL.");
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось загрузить коллекцию из PostgreSQL.", e);
        }
    }
}
