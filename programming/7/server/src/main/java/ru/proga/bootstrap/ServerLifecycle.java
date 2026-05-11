package ru.proga.bootstrap;

import ru.proga.network.TCPServer;

import java.io.IOException;
import java.util.Scanner;

/**
 * Управляет жизненным циклом сервера: консоль администратора, shutdown hook и запуск TCP.
 */
public class ServerLifecycle {

    public void registerShutdownHook(ServerComponents components) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            components.printer().println("Сервер завершает работу.");
        }));
    }

    public void startAdminConsole(ServerComponents components) {
        Thread adminThread = new Thread(() -> {
            Scanner adminScanner = new Scanner(System.in);
            while (true) {
                if (!adminScanner.hasNextLine()) {
                    break;
                }
                String command = adminScanner.nextLine().trim().toLowerCase();
                if ("save".equals(command)) {
                    components.printer().println("Команда save больше не используется: коллекция хранится в PostgreSQL.");
                }
            }
        });
        adminThread.setDaemon(true);
        adminThread.start();
    }

    public void startTcpServer(int port, ServerComponents components) {
        components.printer().println("Сервер готов к приему команд. Порт: " + port);
        TCPServer tcpServer = new TCPServer(port, components.commandManager(), components.printer());
        try {
            tcpServer.start();
        } catch (IOException e) {
            components.printer().println("Ошибка запуска TCP-сервера: " + e.getMessage());
        }
    }
}
