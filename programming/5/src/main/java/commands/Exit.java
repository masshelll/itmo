package commands;

import exceptions.ExitProgramException;

public class Exit extends AbstractCommand{
    public Exit() {
        super("exit", "Завершить программу (без сохранения в файл)");
    }

    @Override
    public boolean execute(String argument) {
        System.out.println("Завершение работы программы");
        throw new ExitProgramException();
    }
}
