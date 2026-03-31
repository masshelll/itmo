package commands;

import exceptions.ExitProgramException;
import managers.PrintManager;

public class Exit extends AbstractCommand{
    public Exit(PrintManager printer) {
        super("exit", "Завершить программу (без сохранения в файл)", printer);
    }

    @Override
    public boolean execute(String argument) {
        printer.println
("Завершение работы программы");
        throw new ExitProgramException();
    }
}
