package ru.proga;

import ru.proga.bootstrap.ServerCommandRegistrar;
import ru.proga.bootstrap.ServerComponents;
import ru.proga.bootstrap.ServerConfig;
import ru.proga.bootstrap.ServerInitializer;
import ru.proga.bootstrap.ServerLifecycle;

public class Main {
    public static void main(String[] args) {
        try {
            ServerConfig config = ServerConfig.fromArgs(args);
            ServerInitializer initializer = new ServerInitializer(new ServerCommandRegistrar());
            ServerComponents components = initializer.initialize(config);
            ServerLifecycle lifecycle = new ServerLifecycle();

            lifecycle.registerShutdownHook(components);
            lifecycle.startAdminConsole(components);
            lifecycle.startTcpServer(config.port(), components);
        } catch (IllegalStateException e) {
            System.err.println("Критическая ошибка запуска сервера: " + e.getMessage());
            if (e.getCause() != null) {
                System.err.println("Причина: " + e.getCause().getMessage());
            }
        }
    }
}