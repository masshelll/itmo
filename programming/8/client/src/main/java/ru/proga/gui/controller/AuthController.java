package ru.proga.gui.controller;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.gui.localization.Localization;
import ru.proga.managers.NetworkManager;

import java.io.IOException;

/**
 * Отправка команд {@code login} и {@code register} на сервер.
 * Вызывается только из фонового потока (не из EDT).
 */
public class AuthController {
    private final NetworkManager networkManager;

    public AuthController(NetworkManager networkManager) {
        this.networkManager = networkManager;
    }

    public AuthResult login(String host, int port, String login, String password) {
        return executeAuth("login", host, port, login, password);
    }

    public AuthResult register(String host, int port, String login, String password) {
        return executeAuth("register", host, port, login, password);
    }

    private AuthResult executeAuth(String command, String host, int port, String login, String password) {
        if (login == null || login.isBlank()) {
            return AuthResult.failure(Localization.get("auth.error.login.empty"));
        }
        if (password == null || password.isBlank()) {
            return AuthResult.failure(Localization.get("auth.error.password.empty"));
        }
        if (port <= 0 || port > 65535) {
            return AuthResult.failure(Localization.get("auth.error.port.invalid"));
        }

        try {
            networkManager.connect(host, port);
            Request request = new Request(command, null, null);
            request.setLogin(login.trim());
            request.setPassword(password);

            Response response = networkManager.sendAndReceive(request);
            String message = response.getMessage() != null ? response.getMessage() : "";

            if (Boolean.TRUE.equals(response.getSuccess())) {
                return AuthResult.success(message);
            }
            if (message.isBlank()) {
                return AuthResult.failure(Localization.get("auth.error.server.rejected"));
            }
            return AuthResult.failure(message);
        } catch (IOException e) {
            return AuthResult.failure(Localization.format("auth.error.network", e.getMessage()));
        } catch (ClassNotFoundException e) {
            return AuthResult.failure(Localization.format("auth.error.response", e.getMessage()));
        }
    }

    public record AuthResult(boolean success, String message) {
        public static AuthResult success(String message) {
            return new AuthResult(true, message);
        }

        public static AuthResult failure(String message) {
            return new AuthResult(false, message);
        }
    }
}
