package ru.proga.common.network;

import ru.proga.utility.Route;

import java.io.Serializable;

public class Request implements Serializable {
    private static final long serialVersionUID = 1L;

    private String commandName;
    private String argument;
    private Route object;
    private String login;
    private String password;
    private int authenticatedUserId;

    public Request() {
    }

    public Request(String commandName, String argument, Route object) {
        this.commandName = commandName;
        this.argument = argument;
        this.object = object;
    }

    public String getCommandName() {
        return commandName;
    }

    public void setCommandName(String commandName) {
        this.commandName = commandName;
    }

    public String getArgument() {
        return argument;
    }

    public void setArgument(String argument) {
        this.argument = argument;
    }

    public Route getObject() {
        return object;
    }

    public void setObject(Route object) {
        this.object = object;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getAuthenticatedUserId() {
        return authenticatedUserId;
    }

    public void setAuthenticatedUserId(int authenticatedUserId) {
        this.authenticatedUserId = authenticatedUserId;
    }
}
