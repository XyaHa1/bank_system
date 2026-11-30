package app;

import exception.*;
import io.UserIO;
import model.*;
import service.BankService;

import java.math.BigDecimal;
import java.util.Collection;

public class BankApplication {
    private static final String DEVELOPER_INFO = "Половинкин Артём, РИ-250931";
    private static final int MIN_OPTION = 1;
    private static final int MAX_OPTION = 9;
    private static final int CANCEL_CODE = 0;
    private static final int BALANCE_CANCEL_CODE = -1;

    private final UserIO io;
    private final BankService bankService;

    public BankApplication(UserIO io, BankService bankService) {
        this.io = io;
        this.bankService = bankService;
    }

    public void run() {
        while (true) {
            printMenu();
            int choice = io.readIntInRange("> Выберите пункт меню (" + MIN_OPTION + "-" + MAX_OPTION + "): ",
                    MIN_OPTION, MAX_OPTION);

            switch (choice) {
                case 1 -> io.println("— Консольное приложение «Банковская система» для управления счетами и вкладами.");
                case 2 -> io.println("— Разработчик: " + DEVELOPER_INFO);
                case 3 -> printAllAccounts();
                case 4 -> printHistory();
                case 5 -> executeBankOperation(OperationType.CREATE_ACCOUNT);
                case 6 -> executeBankOperation(OperationType.DEPOSIT);
                case 7 -> executeBankOperation(OperationType.WITHDRAW);
                case 8 -> executeBankOperation(OperationType.TRANSFER);
                case 9 -> {
                    io.println("— Спасибо за использование программы! Автор: Половинкин Артём.");
                    return;
                }
            }
        }
    }

    private void printMenu() {
        io.println(
                """
                \n>>> Меню
                1. Информация о программе
                2. Информация о разработчике
                3. Список открытых счетов
                4. Выписка операций (история)
                5. Открыть новый счёт
                6. Пополнить счёт
                7. Снять средства со счёта
                8. Перевод между счетами / Операции по вкладу
                9. Выход
                """
        );
    }

    private void executeBankOperation(OperationType type) {
        try {
            switch (type) {
                case CREATE_ACCOUNT -> handleCreateAccount();
                case DEPOSIT -> handleDeposit();
                case WITHDRAW -> handleWithdraw();
                case TRANSFER -> handleTransferOrSavings();
                default -> throw new IllegalArgumentException("Неподдерживаемая операция");
            }
        } catch (InsufficientFundsException e) {
            io.println("— Отказ в операции (недостаточно средств): " + e.getMessage());
        } catch (AccountOperationException e) {
            io.println("— Ошибка реестра счетов: " + e.getMessage());
        } catch (IllegalArgumentException | UnsupportedOperationException e) {
            io.println("— Ошибка ввода или типа счёта: " + e.getMessage());
        }
    }

    private void handleCreateAccount() {
        io.println("— Открытие нового счёта. Выберите тип:");
        io.println("1. Обычный банковский счёт | 2. Кредитный счёт | 3. Сберегательный счёт | 0. Отмена");
        int type = io.readIntInRange("> Тип счёта (0-3): ", CANCEL_CODE, 3);
        if (type == CANCEL_CODE) return;

        int number = io.readPositiveIntOrCancel("> Введите номер счёта (или 0 для отмены): ", CANCEL_CODE);
        if (number == CANCEL_CODE) return;

        String owner = io.readLine("> Введите ФИО владельца: ");
        BigDecimal balance = io.readNonNegativeAmountOrCancel(
                "> Введите начальный баланс (0 — нулевой счёт, -1 — отмена): ",
                BALANCE_CANCEL_CODE
        );
        if (balance == null) return;

        Account account = switch (type) {
            case 1 -> new BankAccount(number, owner, balance);
            case 2 -> {
                BigDecimal limit = io.readPositiveAmountOrCancel("> Введите кредитный лимит (или 0 для отмены): ", CANCEL_CODE);
                if (limit.compareTo(BigDecimal.ZERO) == 0) yield null;
                yield new CreditAccount(number, owner, balance, limit);
            }
            case 3 -> {
                BigDecimal rate = io.readPositiveAmountOrCancel("> Введите годовую ставку % (или 0 для отмены): ", CANCEL_CODE);
                if (rate.compareTo(BigDecimal.ZERO) == 0) yield null;
                yield new SavingsAccount(number, owner, balance, rate);
            }
            default -> null;
        };

        if (account == null) return;
        bankService.registerAccount(account);
        io.println("— Счёт успешно открыт: " + account.getDescription());
    }

    private void handleDeposit() {
        bankService.ensureAccountsExist();

        int number = io.readPositiveIntOrCancel("> Введите номер счёта для пополнения (или 0 для отмены): ", CANCEL_CODE);
        if (number == CANCEL_CODE) return;
        bankService.getAccount(number);

        BigDecimal amount = io.readPositiveAmountOrCancel("> Введите сумму пополнения (или 0 для отмены): ", CANCEL_CODE);
        if (amount.compareTo(BigDecimal.ZERO) == 0) return;

        bankService.deposit(number, amount);
        io.println("— Счёт №" + number + " пополнен. Текущий баланс: " + bankService.getAccount(number).getBalance());
    }

    private void handleWithdraw() throws InsufficientFundsException {
        bankService.ensureAccountsExist();

        int number = io.readPositiveIntOrCancel("> Введите номер счёта для снятия (или 0 для отмены): ", CANCEL_CODE);
        if (number == CANCEL_CODE) return;
        bankService.getAccount(number);

        BigDecimal amount = io.readPositiveAmountOrCancel("> Введите сумму снятия (или 0 для отмены): ", CANCEL_CODE);
        if (amount.compareTo(BigDecimal.ZERO) == 0) return;

        bankService.withdraw(number, amount);
        io.println("— Средства сняты. Текущий баланс: " + bankService.getAccount(number).getBalance());
    }

    private void handleTransferOrSavings() throws InsufficientFundsException {
        bankService.ensureAccountsExist();

        io.println("1. Межсчетовой перевод | 2. Начислить проценты по вкладу | 3. Прогноз доходности вклада | 0. Отмена");
        int subOption = io.readIntInRange("> Выберите действие (0-3): ", CANCEL_CODE, 3);
        if (subOption == CANCEL_CODE) return;

        if (subOption == 1) {
            int from = io.readPositiveIntOrCancel("> Счёт списания (или 0 для отмены): ", CANCEL_CODE);
            if (from == CANCEL_CODE) return;
            bankService.getAccount(from);

            int to = io.readPositiveIntOrCancel("> Счёт зачисления (или 0 для отмены): ", CANCEL_CODE);
            if (to == CANCEL_CODE) return;
            bankService.getAccount(to);

            BigDecimal amount = io.readPositiveAmountOrCancel("> Сумма перевода (или 0 для отмены): ", CANCEL_CODE);
            if (amount.compareTo(BigDecimal.ZERO) == 0) return;

            bankService.transfer(from, to, amount);
            io.println("— Перевод успешно выполнен.");
        } else if (subOption == 2) {
            int number = io.readPositiveIntOrCancel("> Номер сберегательного счёта (или 0 для отмены): ", CANCEL_CODE);
            if (number == CANCEL_CODE) return;

            BigDecimal interest = bankService.applySavingsInterest(number);
            io.println("— Начислены проценты: " + interest + ". Новый баланс: " + bankService.getAccount(number).getBalance());
        } else if (subOption == 3) {
            int number = io.readPositiveIntOrCancel("> Номер сберегательного счёта (или 0 для отмены): ", CANCEL_CODE);
            if (number == CANCEL_CODE) return;
            bankService.getAccount(number);

            int months = io.readPositiveIntOrCancel("> Срок вклада в месяцах (или 0 для отмены): ", CANCEL_CODE);
            if (months == CANCEL_CODE) return;

            BigDecimal forecast = bankService.calculateSavingsForecast(number, months);
            io.println("— Прогнозируемая сумма через " + months + " мес.: " + forecast);
        }
    }


    private void printAllAccounts() {
        Collection<Account> accounts = bankService.getAllAccounts();
        if (accounts.isEmpty()) {
            io.println("— Открытых счетов пока нет.");
            return;
        }
        io.println("— Зарегистрированные счета (Полиморфный вызов getDescription()):");
        for (Account account : accounts) {
            io.println("  • " + account.getDescription());
        }
    }

    private void printHistory() {
        AccountStatement statement = bankService.getStatement();
        if (statement.transactions().isEmpty()) {
            io.println("— История операций пуста.");
            return;
        }
        io.println("— Выписка по операциям (сформирована " + statement.generatedAt() + "):");
        int index = 1;
        for (TransactionRecord record : statement) {
            io.println(index++ + ") " + record);
        }
    }
}
