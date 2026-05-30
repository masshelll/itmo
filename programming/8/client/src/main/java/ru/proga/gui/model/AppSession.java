package ru.proga.gui.model;

import ru.proga.managers.ClientCredentials;
import ru.proga.managers.NetworkManager;

import java.io.IOException;

/**
 * Данные одной сессии клиента: подключение к серверу и учётные записи.
 * Живёт от успешного входа до закрытия главного окна.
 */
public class AppSession implements AutoCloseable {
    private final NetworkManager networkManager;
    private final ClientCredentials credentials;
    private final String host;
    private final int port;

    public AppSession(NetworkManager networkManager, ClientCredentials credentials, String host, int port) {
        this.networkManager = networkManager;
        this.credentials = credentials;
        this.host = host;
        this.port = port;
    }

    public NetworkManager networkManager() {
        return networkManager;
    }

    public ClientCredentials credentials() {
        return credentials;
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
