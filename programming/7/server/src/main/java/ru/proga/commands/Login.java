package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.PrintManager;
import ru.proga.persistence.UserRepository;

import java.sql.SQLException;

/**
 * Проверка логина и пароля (без изменения состояния на сервере).
 */
public class Login extends AbstractCommand {
    private final UserRepository userRepository;

    public Login(UserRepository userRepository, PrintManager printer) {
        super("login", "Проверить логин и пароль", printer);
        this.userRepository = userRepository;
    }

    @Override
    public Response execute(Request request) {
        if (request == null || request.getLogin() == null || request.getLogin().isBlank()) {
            return new Response("Ошибка: укажите логин.");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            return new Response("Ошибка: укажите пароль.");
        }
        try {
            if (userRepository.authenticate(request.getLogin().trim(), request.getPassword()).isPresent()) {
                Response response = new Response("Аутентификация успешна.");
                response.setSuccess(true);
                return response;
            }
            return new Response("Ошибка: неверный логин или пароль.");
        } catch (SQLException e) {
            return new Response("Ошибка БД: " + e.getMessage());
        }
    }
}
