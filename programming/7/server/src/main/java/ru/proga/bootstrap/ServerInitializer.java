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
        CommandManager commandManager = new CommandManager(printer, collectionManager);

        configurePersistence(collectionManager, routeRepository, userRepository, printer);
        loadInitialCollection(collectionManager, printer);
        commandRegistrar.registerDefaultCommands(commandManager, collectionManager, printer);

        return new ServerComponents(printer, collectionManager, commandManager, routeRepository);
    }

    private void configurePersistence(
            CollectionManager collectionManager,
            RouteRepository routeRepository,
            UserRepository userRepository,
            PrintManager printer
    ) {
        try {
            int systemUserId = userRepository.ensureSystemUser("system", "system");
            collectionManager.configurePersistence(routeRepository, systemUserId);
        } catch (SQLException e) {
            printer.println("Ошибка инициализации пользователя system: " + e.getMessage());
        }
    }

    private void loadInitialCollection(CollectionManager collectionManager, PrintManager printer) {
        boolean loaded = collectionManager.loadFromRepository();
        if (loaded) {
            printer.println("Коллекция загружена из PostgreSQL.");
        } else {
            printer.println("Коллекция не загружена из БД, используется пустая in-memory коллекция.");
        }
    }
}
