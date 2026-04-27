package ru.proga.commands;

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

    /**
     * Завершает работу программы.
     * @param argument аргумент команды
     * @return генерирует ExitProgramException
     */
    @Override
    public boolean execute(String argument) {
        printer.println("Завершение работы программы");
        throw new ExitProgramException();
    }
}
