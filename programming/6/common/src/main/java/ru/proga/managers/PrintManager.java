package ru.proga.managers;

/**
 * Менеджер вывода сообщений.
 * Предоставляет интерфейс для вывода сообщений в консоль.
 */
public class PrintManager {

    public void println(Object obj) {
        System.out.println(obj);
    }

    public void print(Object obj) {
        System.out.print(obj);
    }

    public void error(Object obj) {
        System.out.println("Error: " + obj);
    }
}
