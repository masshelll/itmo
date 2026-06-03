package ru.proga.gui.model;

import ru.proga.gui.util.CollectingPrintManager;
import ru.proga.managers.ClientCommandManager;
import ru.proga.managers.ClientCredentials;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.NetworkManager;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Scanner;

/**
 * Данные одной сессии GUI-клиента: сеть, учётные данные и {@link ClientCommandManager}.
 */
public class AppSession implements AutoCloseable {
    private final NetworkManager networkManager;
    private final ClientCredentials credentials;
    private final ClientCommandManager clientCommandManager;
    private final CollectingPrintManager printManager;
    private final String host;
    private final int port;

    public AppSession(
            NetworkManager networkManager,
            ClientCredentials credentials,
            ClientCommandManager clientCommandManager,
            CollectingPrintManager printManager,
            String host,
            int port
    ) {
        this.networkManager = networkManager;
        this.credentials = credentials;
        this.clientCommandManager = clientCommandManager;
        this.printManager = printManager;
        this.host = host;
        this.port = port;
    }

    public static AppSession create(
            NetworkManager networkManager,
            ClientCredentials credentials,
            String host,
            int port
    ) {
        CollectingPrintManager printManager = new CollectingPrintManager();
        ConsoleManager consoleManager = new ConsoleManager(
                new Scanner(new ByteArrayInputStream(new byte[0])),
                printManager
        );
        ClientCommandManager clientCommandManager = new ClientCommandManager(
                credentials,
                consoleManager,
                printManager
        );
        clientCommandManager.setUpdateProbeSender(networkManager::sendAndReceive);
        return new AppSession(networkManager, credentials, clientCommandManager, printManager, host, port);
    }

    public NetworkManager networkManager() {
        return networkManager;
    }

    public ClientCredentials credentials() {
        return credentials;
    }

    public ClientCommandManager clientCommandManager() {
        return clientCommandManager;
    }

    public CollectingPrintManager printManager() {
        return printManager;
    }

    public String host() {
        return host;
    }

    public int port() {
        return port;
    }

    @Override
    public void close() throws IOException {
        networkManager.close();
    }
}
