package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.PrintManager;
import ru.proga.persistence.UserRepository;

import java.sql.SQLException;

/**
 * Регистрация нового пользователя (логин и пароль в полях {@link Request}).
 */
public class Register extends AbstractCommand {
    private final UserRepository userRepository;

    public Register(UserRepository userRepository, PrintManager printer) {
        super("register", "Зарегистрировать нового пользователя (логин и пароль в запросе)", printer);
        this.userRepository = userRepository;
    }

    @Override
    public Response execute(Request request) {
        if (request == null || request.getLogin() == null || request.getLogin().isBlank()) {
            return new Response("Ошибка: укажите логин (поле login в запросе).");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            return new Response("Ошибка: укажите пароль (поле password в запросе).");
        }
        try {
            boolean ok = userRepository.register(request.getLogin().trim(), request.getPassword());
            if (ok) {
                Response response = new Response(
                        "Регистрация успешна. Теперь можно выполнять команды с этим логином и паролем.");
                response.setSuccess(true);
                return response;
            }
            return new Response("Ошибка: пользователь с таким логином уже существует.");
        } catch (SQLException e) {
            return new Response("Ошибка БД при регистрации: " + e.getMessage());
        }
    }
}
