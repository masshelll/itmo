package ru.proga.commands;

import java.io.Serializable;

/**
 * Интерфейс для всех команд приложения.
 * Определяет базовый метод выполнения команды.
 */
public interface Command extends Serializable {
    long serialVersionUID = 1L;

    /**
     * Выполняет команду с указанным аргументом.
     * @param argument аргумент команды
     * @return true если команда выполнена успешно, иначе false
     */
    boolean execute(String argument);

}
