package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.PrintManager;

/**
 * Выводит числовой id текущего пользователя (совпадает с owner_id его маршрутов).
 * Не показывается в {@code help}.
 */
public class CheckId extends AbstractCommand {

    public CheckId(PrintManager printer) {
        super("check_id", "Текущий id пользователя в системе", printer);
    }

    @Override
    public boolean excludeFromHelp() {
        return true;
    }

    @Override
    public Response execute(Request request) {
        int userId = request.getAuthenticatedUserId();
        return new Response(
                "Ваш id: " + userId + ". У объектов, которые вы можете менять или удалять, owner_id совпадает с этим числом.");
    }
}
