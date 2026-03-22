package commands;

import managers.CollectionManager;
import managers.FileManager;

public class Save extends AbstractCommand{
    private final CollectionManager collectionManager;
    private final FileManager fileManager;

    public Save(CollectionManager collectionManager, FileManager fileManager) {
        super("save", "Сохранить коллекцию в файл");
        this.collectionManager = collectionManager;
        this.fileManager = fileManager;
    }

    @Override
    public boolean execute(String argument) {
        if (collectionManager.getCollection().isEmpty()) {
            System.out.println("Пусто, сохранять нечего");
            return false;

        }

        fileManager.write(collectionManager.getCollection());
        System.out.println("Коллекция сохранена");
        return true;
    }
}
