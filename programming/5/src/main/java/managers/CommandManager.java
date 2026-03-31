package managers;

import commands.Command;

import java.util.*;

public class CommandManager {
    private final Map<String, Command> commands = new HashMap<>();

    private final List<String> commandHistory = new ArrayList<>();

    private final Stack<String> scriptStack = new Stack<>();
    private PrintManager printer;

    public void register(String name, Command command) {
        commands.put(name, command);
    }
    //find by name and start
    public boolean execute(String name, String argument) {
        Command command = commands.get(name);
        if (command == null) {
            printer.println("Команда " + name + " не найдена");
            return false;
        }

        commandHistory.add(name);

        if (commandHistory.size() > 15) {
            commandHistory.remove(0);
        }

        return command.execute(argument);
    }

    public Map<String, Command> getCommands() {
        return commands;
    }

    public List<String> getCommandHistory() {
        return commandHistory;
    }

    public void addToScriptStack(String scriptName) {
        scriptStack.push(scriptName);
    }

    public void removeFromScriptStack() {
        scriptStack.pop();
    }

    public boolean isScriptInStack(String scriptName) {
        return scriptStack.contains(scriptName);
    }

}
