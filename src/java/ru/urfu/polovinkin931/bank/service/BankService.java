package service;

import exception.*;
import model.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public class BankService {
    private static final int MAX_HISTORY_SIZE = 50;

    private final Map<Integer, Account> accounts = new LinkedHashMap<>();
    private final List<TransactionRecord> history = new ArrayList<>();

    public void registerAccount(Account account) {
        if (accounts.containsKey(account.getNumber())) {
            throw new AccountOperationException("Счёт с номером " + account.getNumber() + " уже существует");
        }
        accounts.put(account.getNumber(), account);
        addRecord(OperationType.CREATE_ACCOUNT, null, account.getNumber(), account.getBalance(),
                "Открыт: " + account.getDescription());
    }

    public void ensureAccountsExist() {
        if (accounts.isEmpty()) {
            throw new AccountOperationException("В системе нет ни одного открытого счёта. Сначала откройте счёт");
        }
    }

    public Account getAccount(int number) {
        ensureAccountsExist();
        Account account = accounts.get(number);
        if (account == null) {
            throw new AccountOperationException("Счёт №" + number + " не найден");
        }
        return account;
    }

    public Collection<Account> getAllAccounts() {
        return Collections.unmodifiableCollection(accounts.values());
    }

    public void deposit(int accountNumber, BigDecimal amount) {
        Account account = getAccount(accountNumber);
        account.deposit(amount);
        addRecord(OperationType.DEPOSIT, null, accountNumber, amount,
                "Пополнение счёта №" + accountNumber);
    }

    public void withdraw(int accountNumber, BigDecimal amount) throws InsufficientFundsException {
        Account account = getAccount(accountNumber);
        account.withdraw(amount);
        addRecord(OperationType.WITHDRAW, accountNumber, null, amount,
                "Снятие со счёта №" + accountNumber);
    }

    public void transfer(int fromNumber, int toNumber, BigDecimal amount) throws InsufficientFundsException {
        if (fromNumber == toNumber) {
            throw new IllegalArgumentException("Нельзя выполнить перевод на тот же самый счёт");
        }
        Account from = getAccount(fromNumber);
        Account to = getAccount(toNumber);

        from.withdraw(amount);
        to.deposit(amount);

        addRecord(OperationType.TRANSFER, fromNumber, toNumber, amount,
                "Перевод со счёта №" + fromNumber + " на счёт №" + toNumber);
    }

    public BigDecimal applySavingsInterest(int accountNumber) {
        Account account = getAccount(accountNumber);
        if (!(account instanceof SavingsAccount savings)) {
            throw new UnsupportedOperationException("Начисление процентов доступно только для сберегательного счёта");
        }
        BigDecimal interest = savings.applyInterest();
        addRecord(OperationType.FORECAST, null, accountNumber, interest,
                "Капитализация процентов (" + savings.getInterestRate() + "%) по счёту №" + accountNumber);
        return interest;
    }

    public BigDecimal calculateSavingsForecast(int accountNumber, int months) {
        Account account = getAccount(accountNumber);
        if (!(account instanceof SavingsAccount savings)) {
            throw new UnsupportedOperationException("Расчёт доходности доступен только для сберегательного счёта");
        }
        BigDecimal forecast = savings.calculateForecast(months);
        addRecord(OperationType.FORECAST, accountNumber, null, forecast,
                "Прогноз по счёту №" + accountNumber + " на " + months + " мес.");
        return forecast;
    }

    public AccountStatement getStatement() {
        return new AccountStatement(LocalDateTime.now(), history);
    }

    private void addRecord(OperationType type, Integer from, Integer to, BigDecimal amount, String details) {
        if (history.size() >= MAX_HISTORY_SIZE) {
            history.removeFirst();
        }
        String receiptDetails = switch (type) {
            case CREATE_ACCOUNT, FORECAST -> details;
            case DEPOSIT -> details + " (зачислено)";
            case WITHDRAW -> details + " (выдано)";
            case TRANSFER -> details + " (исполнено)";
        };
        history.add(new TransactionRecord(LocalDateTime.now(), type, from, to, amount, receiptDetails));
    }
}
