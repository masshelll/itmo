package ru.proga;

import ru.proga.commands.Add;
import ru.proga.commands.AddIfMin;
import ru.proga.commands.Clear;
import ru.proga.commands.FilterLessThanDistance;
import ru.proga.commands.GroupCountingByCoordinates;
import ru.proga.commands.Help;
import ru.proga.commands.History;
import ru.proga.commands.Info;
import ru.proga.commands.PrintFieldAscendingDistance;
import ru.proga.commands.RemoveById;
import ru.proga.commands.RemoveGreater;
import ru.proga.commands.Show;
import ru.proga.commands.Update;
import ru.proga.managers.CollectionManager;
import ru.proga.managers.CommandManager;
import ru.proga.managers.FileManager;
import ru.proga.managers.PrintManager;
import ru.proga.network.TCPServer;
import ru.proga.utility.Route;

import java.io.IOException;
import java.util.Scanner;
import java.util.TreeSet;

public class Main {
    public static void main(String[] args) {
        String fileName = (args.length > 0) ? args[0] : "data.xml";
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : 1515;

        PrintManager printer = new PrintManager();
        CollectionManager collectionManager = new CollectionManager();
        FileManager fileManager = new FileManager(fileName, printer);
        CommandManager commandManager = new CommandManager(printer, collectionManager);

        try {
            TreeSet<Route> loadedCollection = fileManager.read(fileName);
            collectionManager.setCollection(loadedCollection);
            printer.println("Коллекция загружена из файла: " + fileName);
        } catch (IOException e) {
            printer.println("Ошибка загрузки файла: " + e.getMessage());
        }

        registerCommands(commandManager, collectionManager, printer);
        registerShutdownHook(fileManager, collectionManager, printer);
        startAdminConsole(fileManager, collectionManager, printer);
        startTcpServer(port, commandManager, printer);
    }

    private static void registerCommands(CommandManager commandManager, CollectionManager collectionManager, PrintManager printer) {
        commandManager.register(new Show(collectionManager, printer));
        commandManager.register(new Add(collectionManager, printer));
        commandManager.register(new Update(collectionManager, printer));
        commandManager.register(new Help(commandManager, printer));
        commandManager.register(new Info(collectionManager, printer));
        commandManager.register(new History(commandManager, printer));
        commandManager.register(new Clear(collectionManager, printer));
        commandManager.register(new RemoveById(collectionManager, printer));
        commandManager.register(new FilterLessThanDistance(collectionManager, printer));
        commandManager.register(new GroupCountingByCoordinates(collectionManager, printer));
        commandManager.register(new PrintFieldAscendingDistance(collectionManager, printer));
        commandManager.register(new RemoveGreater(collectionManager, printer));
        commandManager.register(new AddIfMin(collectionManager, printer));
    }

    private static void registerShutdownHook(FileManager fileManager, CollectionManager collectionManager, PrintManager printer) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            fileManager.write(collectionManager.getCollection());
            printer.println("Сервер завершает работу. Коллекция сохранена.");
        }));
    }

    private static void startTcpServer(int port, CommandManager commandManager, PrintManager printer) {
        printer.println("Сервер готов к приему команд. Порт: " + port);
        TCPServer tcpServer = new TCPServer(port, commandManager, printer);
        try {
            tcpServer.start();
        } catch (IOException e) {
            printer.println("Ошибка запуска TCP-сервера: " + e.getMessage());
        }
    }

    private static void startAdminConsole(FileManager fileManager, CollectionManager collectionManager, PrintManager printer) {
        Thread adminThread = new Thread(() -> {
            Scanner adminScanner = new Scanner(System.in);
            while (true) {
                if (!adminScanner.hasNextLine()) {
                    break;
                }
                String command = adminScanner.nextLine().trim().toLowerCase();
                if ("save".equals(command)) {
                    fileManager.write(collectionManager.getCollection());
                    printer.println("Коллекция сохранена по команде администратора.");
                }
            }
        });
        adminThread.setDaemon(true);
        adminThread.start();
    }
}