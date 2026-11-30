package io;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class ConsoleIO implements UserIO {
    private final Scanner scanner;

    public ConsoleIO() {
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void print(String message) {
        System.out.print(message);
    }

    @Override
    public void println(String message) {
        System.out.println(message);
    }

    @Override
    public String readLine(String prompt) {
        print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }

    @Override
    public int readIntInRange(String prompt, int min, int max) {
        while (true) {
            print(prompt);
            if (scanner.hasNextLine()) {
                try {
                    int value = Integer.parseInt(scanner.nextLine().trim());
                    if (value >= min && value <= max) {
                        return value;
                    }
                    println("— Неверный пункт меню! Введите число от " + min + " до " + max + ".");
                } catch (NumberFormatException e) {
                    println("— Некорректный ввод! Введите только целое число.");
                }
            }
        }
    }

    @Override
    public int readPositiveIntOrCancel(String prompt, int cancelCode) {
        while (true) {
            print(prompt);
            if (scanner.hasNextLine()) {
                try {
                    int value = Integer.parseInt(scanner.nextLine().trim());
                    if (value == cancelCode || value > 0) {
                        return value;
                    }
                    println("— Число должно быть положительным (или " + cancelCode + " для отмены)!");
                } catch (NumberFormatException e) {
                    println("— Некорректный ввод! Введите только целое число.");
                }
            }
        }
    }

    @Override
    public BigDecimal readPositiveAmountOrCancel(String prompt, int cancelCode) {
        while (true) {
            print(prompt);
            if (scanner.hasNextLine()) {
                String raw = scanner.nextLine().trim().replace(',', '.');
                try {
                    BigDecimal value = new BigDecimal(raw);
                    if (value.compareTo(BigDecimal.valueOf(cancelCode)) == 0) {
                        return BigDecimal.ZERO;
                    }
                    if (value.compareTo(BigDecimal.ZERO) > 0) {
                        return value.setScale(2, RoundingMode.HALF_UP);
                    }
                    println("— Сумма не может быть отрицательной!");
                } catch (NumberFormatException e) {
                    println("— Некорректный ввод! Введите только число.");
                }
            }
        }
    }

    @Override
    public BigDecimal readNonNegativeAmountOrCancel(String prompt, int cancelCode) {
        while (true) {
            print(prompt);
            if (scanner.hasNextLine()) {
                String raw = scanner.nextLine().trim().replace(',', '.');
                try {
                    BigDecimal value = new BigDecimal(raw);
                    if (value.compareTo(BigDecimal.valueOf(cancelCode)) == 0) {
                        return null;
                    }
                    if (value.compareTo(BigDecimal.ZERO) >= 0) {
                        return value.setScale(2, RoundingMode.HALF_UP);
                    }
                    println("— Баланс не может быть отрицательным (введите " + cancelCode + " для отмены)!");
                } catch (NumberFormatException e) {
                    println("— Некорректный ввод! Введите только число.");
                }
            }
        }
    }

    @Override
    public void close() {
        scanner.close();
    }
}
