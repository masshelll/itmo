package ru.proga.commands;

import ru.proga.managers.CollectionManager;
import ru.proga.managers.PrintManager;

/**
 * Команда удаления элемента по ID.
 * Удаляет маршрут из коллекции по указанному идентификатору.
 */
public class RemoveID extends AbstractCommand{
    private final CollectionManager collectionManager;
    public RemoveID(CollectionManager collectionManager, PrintManager printer){
        super("remove_by_id", "Удалить элемент из коллекции по его ID", printer);
        this.collectionManager = collectionManager;
    }

    /**
     * Удаляет элемент из коллекции по указанному ID.
     * @param argument ID элемента для удаления
     * @return true если элемент успешно удален, иначе false
     */
    @Override
    public boolean execute(String argument) {
        if (argument == null || argument.trim().isEmpty()) {
            printer.println("Ошибка: Вы не указали ID. Пример использования: remove_by_id 5");
            return false;
        }

        try {
            long id = Long.parseLong(argument);
            boolean isRemoved = collectionManager.removeById(id);

            if (isRemoved) {
                printer.println("Элемент с ID " + id + " успешно удален!");
                return true;
            } else {
                printer.println("Ошибка: Элемент с ID " + id + " не найден в коллекции.");
                return false;
            }

        } catch (NumberFormatException e) {
            printer.println("Ошибка: ID должен быть целым числом!");
            return false;
        }
    }
}
