package ru.proga.managers;

import ru.proga.commands.AbstractCommand;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Отвечает только за хранение и получение зарегистрированных команд.
 */
public class CommandRegistry {
    private final Map<String, AbstractCommand> commands = new HashMap<>();

    public void register(AbstractCommand command) {
        commands.put(command.getName(), command);
    }

    public AbstractCommand getByName(String commandName) {
        return commands.get(commandName);
    }

    public Map<String, AbstractCommand> getAll() {
        return Collections.unmodifiableMap(commands);
    }
}
