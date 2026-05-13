package ru.proga.bootstrap;

import ru.proga.commands.Add;
import ru.proga.commands.AddIfMin;
import ru.proga.commands.CheckId;
import ru.proga.commands.Clear;
import ru.proga.commands.FilterLessThanDistance;
import ru.proga.commands.GroupCountingByCoordinates;
import ru.proga.commands.Help;
import ru.proga.commands.History;
import ru.proga.commands.Info;
import ru.proga.commands.Login;
import ru.proga.commands.PrintFieldAscendingDistance;
import ru.proga.commands.Register;
import ru.proga.commands.RemoveById;
import ru.proga.commands.RemoveGreater;
import ru.proga.commands.Show;
import ru.proga.commands.Update;
import ru.proga.managers.CollectionManager;
import ru.proga.managers.CommandManager;
import ru.proga.managers.PrintManager;
import ru.proga.persistence.UserRepository;

/**
 * Отдельный класс регистрации всех серверных команд.
 */
public class ServerCommandRegistrar {

    public void registerDefaultCommands(CommandManager commandManager, CollectionManager collectionManager, PrintManager printer, UserRepository userRepository) {
        commandManager.register(new Register(userRepository, printer));
        commandManager.register(new Login(userRepository, printer));
        commandManager.register(new CheckId(printer));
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
}
