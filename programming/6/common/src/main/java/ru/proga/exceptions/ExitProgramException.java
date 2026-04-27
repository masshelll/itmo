package ru.proga.exceptions;

/**
 * Исключение для сигнализации о необходимости завершения программы.
 * Используется для корректного выхода из основного цикла приложения.
 */
public class ExitProgramException extends RuntimeException{
    private static final long serialVersionUID = 1L;
}
