package ru.proga.commands;

/**
 * Интерфейс для всех команд приложения.
 * Определяет базовый метод выполнения команды.
 */
public interface Command {
    /**
     * Выполняет команду с указанным аргументом.
     * @param argument аргумент команды
     * @return true если команда выполнена успешно, иначе false
     */
    boolean execute(String argument);

}
