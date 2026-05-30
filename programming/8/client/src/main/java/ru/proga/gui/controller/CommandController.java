package ru.proga.gui.controller;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.gui.model.AppSession;
import ru.proga.utility.Route;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Вызов серверных команд от имени текущего пользователя.
 */
public class CommandController {
    private final AppSession session;

    public CommandController(AppSession session) {
        this.session = session;
    }

    /**
     * Команда {@code show} — получить все маршруты коллекции.
     */
    public ShowResult show() {
        try {
            Request request = new Request("show", null, null);
            session.credentials().applyTo(request);

            Response response = session.networkManager().sendAndReceive(request);
            String message = response.getMessage() != null ? response.getMessage() : "";

            Collection<Route> collection = response.getCollection();
            List<Route> routes;
            if (collection == null || collection.isEmpty()) {
                routes = Collections.emptyList();
            } else {
                routes = new ArrayList<>(collection);
            }
            return ShowResult.ok(routes, message);
        } catch (IOException e) {
            return ShowResult.error("Ошибка сети: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            return ShowResult.error("Неверный ответ сервера: " + e.getMessage());
        }
    }

    public record ShowResult(boolean success, List<Route> routes, String message) {
        public static ShowResult ok(List<Route> routes, String message) {
            return new ShowResult(true, routes, message);
        }

        public static ShowResult error(String message) {
            return new ShowResult(false, List.of(), message);
        }
    }
}
