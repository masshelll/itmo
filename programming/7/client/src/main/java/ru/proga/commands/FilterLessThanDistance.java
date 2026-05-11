package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.PrintManager;

public class FilterLessThanDistance extends ClientCommand{
    public FilterLessThanDistance(PrintManager printer) {
        super("filter_less_than_distance", "Вывести элементы, значение поля distance которых меньше заданного", null, printer);
    }

    @Override
    public Request execute(String argument) {
        if (argument == null || argument.trim().isEmpty()) {
            printer.println("Ошибка: Вы не указали дистанцию. Пример: filter_less_than_distance 100");
            return null;
        }

        try {
            long limitDistance = Long.parseLong(argument);
            return new Request(getName(), String.valueOf(limitDistance), null);
        } catch (NumberFormatException e) {
            printer.println("Ошибка: Дистанция должна быть целым числом");
            return null;
        }
    }
}
