package ru.proga.managers;

import ru.proga.common.network.Request;

/**
 * Логин и пароль текущего пользователя клиента
 */
public class ClientCredentials {
    private String login;
    private String password;

    public ClientCredentials(String login, String password) {
        this.login = login;
        this.password = password;
    }

    public void applyTo(Request request) {
        request.setLogin(login);
        request.setPassword(password);
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isAuthenticated() {
        return login != null && !login.isBlank()
                && password != null && !password.isBlank();
    }
}
