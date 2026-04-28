package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.exceptions.ExitProgramException;
import ru.proga.managers.PrintManager;

/**
 * Команда завершения программы.
 * Вызывает исключение для корректного выхода из приложения.
 */
public class Exit extends AbstractCommand{
    public Exit(PrintManager printer) {
        super("exit", "Завершить программу (без сохранения в файл)", printer);
    }

    @Override
    public Response execute(Request request) {
        throw new ExitProgramException();
    }
}
