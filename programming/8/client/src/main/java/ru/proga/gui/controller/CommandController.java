package ru.proga.gui.controller;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.gui.localization.Localization;
import ru.proga.gui.model.AppSession;
import ru.proga.utility.Route;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Выполнение команд через {@link ru.proga.managers.ClientCommandManager} и сеть.
 * Логика сборки {@link Request} не дублируется — как в консольном {@link ru.proga.Main}.
 */
public class CommandController {
    private final AppSession session;

    public CommandController(AppSession session) {
        this.session = session;
    }

    /**
     * Выполнить команду: {@code buildRequests} → отправка на сервер → объединённый текст ответа.
     */
    public ExecuteResult execute(String commandName, String argument) {
        session.printManager().clear();

        List<Request> requests = session.clientCommandManager().buildRequests(commandName, argument);
        String clientMessages = session.printManager().drain();

        if (requests.isEmpty()) {
            String message = clientMessages.isBlank()
                    ? Localization.get("cmd.error.noRequests")
                    : clientMessages;
            return ExecuteResult.error(message);
        }

        StringBuilder combined = new StringBuilder();
        appendLine(combined, clientMessages);

        boolean overallSuccess = true;
        Response lastResponse = null;

        for (Request request : requests) {
            try {
                Response response = session.networkManager().sendAndReceive(request);
                lastResponse = response;
                appendLine(combined, response.getMessage());
                if (isFailureResponse(response)) {
                    overallSuccess = false;
                }
            } catch (IOException e) {
                return ExecuteResult.error(Localization.format("cmd.error.network", e.getMessage()));
            } catch (ClassNotFoundException e) {
                return ExecuteResult.error(Localization.format("cmd.error.response", e.getMessage()));
            }
        }

        String message = combined.toString();
        if (message.isBlank() && lastResponse != null) {
            message = "";
        }
        return ExecuteResult.of(overallSuccess, message, lastResponse);
    }

    /** Команда с объектом {@link Route} (add, update). */
    public ExecuteResult executeWithRoute(String commandName, String argument, Route route) {
        try {
            Request request = new Request(commandName, argument, route);
            session.credentials().applyTo(request);
            Response response = session.networkManager().sendAndReceive(request);
            String message = response.getMessage() != null ? response.getMessage() : "";
            return ExecuteResult.of(!isFailureResponse(response), message, response);
        } catch (IOException e) {
            return ExecuteResult.error(Localization.format("cmd.error.network", e.getMessage()));
        } catch (ClassNotFoundException e) {
            return ExecuteResult.error(Localization.format("cmd.error.response", e.getMessage()));
        }
    }

    public ExecuteResult probeUpdate(long id) {
        try {
            Request probe = new Request("update", String.valueOf(id), null);
            session.credentials().applyTo(probe);
            Response response = session.networkManager().sendAndReceive(probe);
            if (Boolean.TRUE.equals(response.getSuccess())) {
                return ExecuteResult.ok("", response);
            }
            String message = response.getMessage();
            if (message == null || message.isBlank()) {
                message = Localization.get("cmd.error.rejected");
            }
            return ExecuteResult.error(message);
        } catch (IOException e) {
            return ExecuteResult.error(Localization.format("cmd.error.network", e.getMessage()));
        } catch (ClassNotFoundException e) {
            return ExecuteResult.error(Localization.format("cmd.error.response", e.getMessage()));
        }
    }

    public ExecuteResult add(Route route) {
        return executeWithRoute("add", null, route);
    }

    public ExecuteResult update(long id, Route route) {
        ExecuteResult probe = probeUpdate(id);
        if (!probe.success()) {
            return probe;
        }
        return executeWithRoute("update", String.valueOf(id), route);
    }

    public ExecuteResult addIfMin(Route route) {
        return executeWithRoute("add_if_min", null, route);
    }

    public ExecuteResult removeGreater(Route route) {
        return executeWithRoute("remove_greater", null, route);
    }

    public ShowResult show() {
        ExecuteResult result = execute("show", null);
        if (result.lastResponse() == null && !result.success()) {
            return ShowResult.error(result.message());
        }

        Collection<Route> collection = result.lastResponse() != null
                ? result.lastResponse().getCollection()
                : null;
        List<Route> routes;
        if (collection == null || collection.isEmpty()) {
            routes = Collections.emptyList();
        } else {
            routes = new ArrayList<>(collection);
        }

        String message = result.message();
        if (message == null || message.isBlank()) {
            message = Localization.format("table.loaded", routes.size());
        }
        return ShowResult.ok(routes, message);
    }

    private static boolean isFailureResponse(Response response) {
        if (Boolean.FALSE.equals(response.getSuccess())) {
            return true;
        }
        String message = response.getMessage();
        return message != null && message.startsWith("Ошибка");
    }

    private static void appendLine(StringBuilder target, String line) {
        if (line == null || line.isBlank()) {
            return;
        }
        if (target.length() > 0) {
            target.append('\n');
        }
        target.append(line);
    }

    public record ExecuteResult(boolean success, String message, Response lastResponse) {
        public static ExecuteResult of(boolean success, String message, Response lastResponse) {
            return new ExecuteResult(success, message, lastResponse);
        }

        public static ExecuteResult error(String message) {
            return new ExecuteResult(false, message, null);
        }

        public static ExecuteResult ok(String message, Response response) {
            return new ExecuteResult(true, message, response);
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
