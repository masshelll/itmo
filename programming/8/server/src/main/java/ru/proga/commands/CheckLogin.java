package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.PrintManager;
import ru.proga.bd.UserRepository;

import java.sql.SQLException;

/**
 * Проверка, зарегистрирован ли логин. Нужна клиенту для сценария входа/регистрации.
 */
public class CheckLogin extends AbstractCommand {

    private final UserRepository userRepository;

    public CheckLogin(UserRepository userRepository, PrintManager printer) {
        super("check_login", "Проверить, занят ли логин (аргумент — логин)", printer);
        this.userRepository = userRepository;
    }

    @Override
    public Response execute(Request request) {
        if (request == null || request.getArgument() == null || request.getArgument().isBlank()) {
            return new Response("Ошибка: укажите логин в аргументе запроса.");
        }
        String login = request.getArgument().trim();
        try {
            boolean taken = userRepository.isLoginTaken(login);
            Response response = new Response();
            response.setSuccess(taken);
            response.setMessage(taken
                    ? "Логин уже зарегистрирован. Введите пароль."
                    : "Такого пользователя нет — доступна регистрация. Придумайте пароль.");
            return response;
        } catch (SQLException e) {
            return new Response("Ошибка БД при проверке логина: " + e.getMessage());
        }
    }
}
