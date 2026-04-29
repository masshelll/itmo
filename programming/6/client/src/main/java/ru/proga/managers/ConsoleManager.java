package ru.proga.managers;

import ru.proga.exceptions.ExitProgramException;
import ru.proga.utility.Coordinates;

import ru.proga.utility.Location;

import ru.proga.utility.Address;
import ru.proga.utility.Route;

import java.time.LocalDateTime;
import java.util.Scanner;

/**
 * Менеджер консольного ввода.
 * Отвечает за интерактивный ввод данных от пользователя с валидацией.
 * Поддерживает режим скрипта для автоматического выполнения команд.
 */
public class ConsoleManager {
    private Scanner scanner;
    private boolean isScriptMode = false;
    private PrintManager printer;

    /**
     * Конструктор менеджера консоли.
     * @param scanner сканер для чтения ввода
     * @param printer менеджер вывода
     */
    public ConsoleManager(Scanner scanner, PrintManager printer) {
        this.scanner = scanner;
        this.printer = printer;
    }

    public void setScanner(Scanner scanner) {
        this.scanner = scanner;
    }

    public void setScriptMode(boolean scriptMode) {
        this.isScriptMode = scriptMode;
    }

    public Scanner getScanner() {
        return scanner;
    }

    private String askString(String message, boolean canBeEmpty) {
        while (true) {
            if (!isScriptMode) printer.print(message + " ");
            if (!scanner.hasNextLine()) throw new ru.proga.exceptions.ExitProgramException();
            String input = scanner.nextLine().trim();
            if (!canBeEmpty && input.isEmpty()) {
                printer.println("Ошибка: поле не может быть пустым.");
                continue;
            }
            return input;
        }
    }

    private Integer askInt(String message, Integer min, boolean nullable) {
        while (true) {
            if (!isScriptMode) printer.print(message + " ");
            if (!scanner.hasNextLine()) throw new ru.proga.exceptions.ExitProgramException();
            String line = scanner.nextLine().trim();
            if (line.isEmpty() && nullable) return null;
            try {
                int val = Integer.parseInt(line);
                if (min != null && val <= min) {
                    printer.println("Ошибка: число должно быть больше " + min);
                    printer.println("Ошибка: число должно быть больше " + min);
                    if (isScriptMode) {
                        throw new IllegalArgumentException("Неверное значение поля в скрипте");
                    }
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                printer.println("Ошибка: введите целое число.");
                if (isScriptMode) {
                    throw new IllegalArgumentException("Неверный формат числа в скрипте");
                }
            }
        }
    }

    private long askLong(String message, long min) {
        while (true) {
            if (!isScriptMode) printer.print(message + " ");
            if (!scanner.hasNextLine()) throw new ru.proga.exceptions.ExitProgramException();
            try {
                long val = Long.parseLong(scanner.nextLine().trim());
                if (val <= min) {
                    printer.println("Ошибка: число должно быть больше " + min);
                    if (isScriptMode) {
                        throw new IllegalArgumentException("Неверное значение поля в скрипте");
                    }
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                printer.println("Ошибка: введите целое число (long).");
                if (isScriptMode) {
                    throw new IllegalArgumentException("Неверный формат числа в скрипте");
                }
            }
        }
    }

    private Double askDouble(String message, boolean nullable) {
        while (true) {
            if (!isScriptMode) printer.print(message + " ");
            if (!scanner.hasNextLine()) throw new ru.proga.exceptions.ExitProgramException();
            String line = scanner.nextLine().trim();
            if (line.isEmpty() && nullable) return null;
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                printer.println("Ошибка: введите число");
                if (isScriptMode) {
                    throw new IllegalArgumentException("Неверный формат числа в скрипте");
                }
            }
        }
    }

    public String askName() {
        return askString("Введите имя:", false);
    }

    public long askDistance() {
        return askLong("Введите дистанцию (>1):", 1);
    }

    public Coordinates askCoordinates() {
        // Используем askInt для x и y
        int x = askInt("Введите координату X (> -414):", -414, false);
        int y = askInt("Введите координату Y (> -275):", -275, false);
        return new Coordinates(x, y);
    }

    public Location askLocation() {
        // В Location x - Double, y - Integer (могут быть null в ТЗ?)
        // Если в ТЗ "не может быть null", ставим nullable = false
        Double x = askDouble("Введите X (Double):", false);
        Integer y = askInt("Введите Y (Integer):", null, false);
        double z = askDouble("Введите Z (double):", false);
        return new Location(x, y, z);
    }

    public Address askAddress() {
        int x = askInt("Введите X назначения:", null, false);
        int y = askInt("Введите Y назначения:", null, false);
        long z = askLong("Введите Z назначения:", Long.MIN_VALUE);
        String name = askString("Введите название места (до 385 симв):", false);

        if (name.length() > 385) {
            printer.println("Слишком длинное имя, сокращение до 385 символов");
            name = name.substring(0, 385);
        }
        return new Address(x, y, z, name);
    }

    public Route askRoute() {
        String name = askName();
        Coordinates coordinates = askCoordinates();
        long distance = askDistance();
        Location from = askLocation();
        Address to = askAddress();
        return new Route(0, name, coordinates, LocalDateTime.now(), from, to, distance);
    }
}
