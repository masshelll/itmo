package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.PrintManager;

public class RemoveID extends ClientCommand {
    public RemoveID(PrintManager printer){
        super("remove_by_id", "Удалить элемент из коллекции по его ID", null, printer);
    }

    @Override
    public Request execute(String argument) {
        if (argument == null || argument.trim().isEmpty()) {
            printer.println("Ошибка: Вы не указали ID. Пример: remove_by_id 5");
            return null;
        }

        try {
            long id = Long.parseLong(argument.trim());
            return new Request(getName(), String.valueOf(id), null);
        } catch (NumberFormatException e) {
            printer.println("Ошибка: ID должен быть числом.");
            return null;
        }
    }
}
