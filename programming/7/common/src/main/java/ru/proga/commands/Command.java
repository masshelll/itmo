package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;

/**
 * Интерфейс для всех команд приложения.
 * Определяет базовый метод выполнения команды.
 */
public interface Command {
    Response execute(Request request);
    String getName();
    String getDescription();
}
