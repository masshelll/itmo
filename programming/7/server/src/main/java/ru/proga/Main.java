package ru.proga;

import ru.proga.bootstrap.ServerCommandRegistrar;
import ru.proga.bootstrap.ServerComponents;
import ru.proga.bootstrap.ServerConfig;
import ru.proga.bootstrap.ServerInitializer;
import ru.proga.bootstrap.ServerLifecycle;

public class Main {
    public static void main(String[] args) {
        ServerConfig config = ServerConfig.fromArgs(args);
        ServerInitializer initializer = new ServerInitializer(new ServerCommandRegistrar());
        ServerComponents components = initializer.initialize(config);
        ServerLifecycle lifecycle = new ServerLifecycle();

        lifecycle.registerShutdownHook(components);
        lifecycle.startAdminConsole(components);
        lifecycle.startTcpServer(config.port(), components);
    }
}