package ru.proga.managers;

import java.util.Stack;

/**
 * Отвечает только за отслеживание рекурсивного запуска скриптов.
 */
public class ScriptExecutionTracker {
    private final Stack<String> scriptStack = new Stack<>();

    public void push(String scriptName) {
        scriptStack.push(scriptName);
    }

    public void pop() {
        if (!scriptStack.isEmpty()) {
            scriptStack.pop();
        }
    }

    public boolean contains(String scriptName) {
        return scriptStack.contains(scriptName);
    }
}
