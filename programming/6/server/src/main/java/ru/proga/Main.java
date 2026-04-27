package ru.proga;

import ru.proga.commands.Add;
import ru.proga.commands.Show;
import ru.proga.managers.CollectionManager;
import ru.proga.managers.CommandManager;
import ru.proga.managers.FileManager;
import ru.proga.managers.PrintManager;
import ru.proga.network.TCPServer;
import ru.proga.utility.Route;

import java.io.IOException;
import java.util.TreeSet;

public class Main {
    public static void main(String[] args) {
        String fileName = (args.length > 0) ? args[0] : "data.xml";
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : 1234;

        PrintManager printer = new PrintManager();
        CollectionManager collectionManager = new CollectionManager();
        FileManager fileManager = new FileManager(fileName, printer);
        CommandManager commandManager = new CommandManager(printer);

        try {
            TreeSet<Route> loadedCollection = fileManager.read(fileName);
            collectionManager.setCollection(loadedCollection);
            printer.println("Коллекция загружена из файла: " + fileName);
        } catch (IOException e) {
            printer.println("Ошибка загрузки файла: " + e.getMessage());
        }

        commandManager.register(new Show(collectionManager, printer));
        commandManager.register(new Add(collectionManager, printer));

        printer.println("Сервер готов к приему команд. Порт: " + port);
        TCPServer tcpServer = new TCPServer(port, commandManager, printer);
        try {
            tcpServer.start();
        } catch (IOException e) {
            printer.println("Ошибка запуска TCP-сервера: " + e.getMessage());
        }
    }
}