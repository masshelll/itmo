package managers;

import utility.Coordinates;

import utility.Location;

import utility.Address;

import java.util.Scanner;

public class ConsoleManager {
    private Scanner scanner;
    private boolean isScriptMode = false;
    private PrintManager printer;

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

    public String askName() {
        while (true) {
            if (!isScriptMode) {
                printer.println
("Введите имя:");
            };
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                printer.println
("Ошибка, введите снова");
                continue;
            }
            return name;
        }
    }

    public long askDistance() {
        while (true) {
            if (!isScriptMode) {
                printer.println
("Введите дистанцию:");
            };
            String line = scanner.nextLine();
            try {
                long distance = Long.parseLong(line);
                if (distance <= 1) {
                    printer.println
("Ошибка, дистанция должна быть больше 1");
                    continue;
                }
                return distance;
            } catch (NumberFormatException e) {
                printer.println
("Ошибка, это не число, введите снова");
            }
        }
    }

    public Coordinates askCoordinates() {
        int x;
        while (true) {
            if (!isScriptMode) {
                printer.println
("Введите координату X (целое число > -414):");
            };
            String line = scanner.nextLine();
            try {
                x = Integer.parseInt(line);
                if (x <= -414) {
                    printer.println
("Ошибка, значение должно быть больше -414");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                printer.println
("Ошибка, это не число, введите снова");
                continue;
            }
        }
        int y;
        while (true) {
            if (!isScriptMode) {
                printer.println
("Введите координату Y (целое число > -275):");
            };
            String line = scanner.nextLine();
            try {
                y = Integer.parseInt(line);
                if (y <= -275) {
                    printer.println
("Ошибка, значение должно быть больше -275");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                printer.println
("Ошибка, это не число, введите снова");
                continue;
            }
        }
        return new Coordinates(x, y);
    }

    public Location askLocation() {
        Double x;
        while (true) {
            if (!isScriptMode) {
                printer.println
("Введите X (дробное число):");
            };
            try {
                String line = scanner.nextLine();
                if (line.isEmpty()) {
                    printer.println
("Поле не может быть пустым.");
                    continue;
                }
                x = Double.parseDouble(line);
                break;
            } catch (NumberFormatException e) {
                printer.println
("Ошибка. Неправильное число");
            }
        }

        Integer y;
        while (true) {
            if (!isScriptMode) {
                printer.println
("Введите Y (целое число):");
            };
            try {
                String line = scanner.nextLine();
                if (line.isEmpty()) {
                    printer.println
("Поле не может быть пустым.");
                    continue;
                }
                y = Integer.parseInt(line);
                break;
            } catch (NumberFormatException e) {
                printer.println
("Ошибка. Введите целое число.");
            }
        }

        double z;
        while (true) {
            if (!isScriptMode) {
                printer.println
("Введите Z (дробное число):");
            };
            try {
                String line = scanner.nextLine();
                z = Double.parseDouble(line);
                break;
            } catch (NumberFormatException e) {
                printer.println
("Ошибка. Неправильное число.");
            }
        }
        return new Location(x, y, z);
    }

    public Address askAddress() {
        int x;
        while (true) {
            if (!isScriptMode) {
                printer.println
("Введите X (целое число):");
            }
            String line = scanner.nextLine();
            try {
                x = Integer.parseInt(line);
                break;
            } catch (NumberFormatException e) {
                printer.println
("Ошибка: введите целое число.");
            }
        }

        int y;
        while (true) {
            if (!isScriptMode) {
                printer.println
("Введите Y (целое число):");
            }
            String line = scanner.nextLine();
            try {
                y = Integer.parseInt(line);
                break;
            } catch (NumberFormatException e) {
                printer.println
("Ошибка: введите целое число.");
            }
        }

        long z;
        while (true) {
            if (!isScriptMode) {
                printer.println
("Введите Z (целое число long):");
            }
            String line = scanner.nextLine();
            try {
                z = Long.parseLong(line);
                break;
            } catch (NumberFormatException e) {
                printer.println
("Ошибка: введите целое число.");
            }
        }

        String name;
        while (true) {
            if (!isScriptMode) {
                printer.println
("Введите название места (не более 385 символов):");
            }
            name = scanner.nextLine().trim();

            if (name.isEmpty()) {
                printer.println
("Ошибка: название не может быть пустым.");
                continue;
            }
            if (name.length() > 385) {
                printer.println
("Ошибка: слишком длинное название (макс 385).");
                continue;
            }
            break;
        }
        return new Address(x, y, z, name);
    }
}
