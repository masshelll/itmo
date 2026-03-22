package commands;

import managers.CollectionManager;
import utility.Coordinates;
import utility.Route;

public class RemoveID extends AbstractCommand{
    private final CollectionManager collectionManager;
    public RemoveID(CollectionManager collectionManager){
        super("remove_by_id", "Удалить элемент из коллекции по его ID");
        this.collectionManager = collectionManager;
    }

    @Override
    public boolean execute(String argument) {
        if (argument == null || argument.trim().isEmpty()) {
            System.out.println("Ошибка: Вы не указали ID. Пример использования: remove_by_id 5");
            return false;
        }

        try {
            long id = Long.parseLong(argument);
            boolean isRemoved = collectionManager.removeById(id);

            if (isRemoved) {
                System.out.println("Элемент с ID " + id + " успешно удален!");
                return true;
            } else {
                System.out.println("Ошибка: Элемент с ID " + id + " не найден в коллекции.");
                return false;
            }

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: ID должен быть целым числом!");
            return false;
        }
    }
}
