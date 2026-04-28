package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;

import java.io.Serializable;

/**
 * Интерфейс для всех команд приложения.
 * Определяет базовый метод выполнения команды.
 */
public interface Command extends Serializable {
    long serialVersionUID = 1L;

    Response execute(Request request);

}
