package model;

import exception.InsufficientFundsException;

import java.math.BigDecimal;
import java.util.Objects;

public abstract class Account {
    protected final int number;
    protected final String owner;
    protected BigDecimal balance;

    public Account(int number, String owner, BigDecimal balance) {
        this.number = number;
        this.owner = owner;
        this.balance = balance;
    }

    public int getNumber() {
        return number;
    }

    public String getOwner() {
        return owner;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getDescription() {
        return String.format("Счёт №%d, владелец: %s, баланс: %s", number, owner, balance);
    }

    public void deposit(BigDecimal amount) {
        validateAmount(amount, "Сумма пополнения должна быть больше нуля");
        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) throws InsufficientFundsException {
        validateAmount(amount, "Сумма снятия должна быть больше нуля");
        if (balance.subtract(amount).compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientFundsException("Недостаточно средств на счёте №" + number);
        }
        balance = balance.subtract(amount);
    }

    protected void validateAmount(BigDecimal amount, String message) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(message);
        }
    }

    protected void validate() {
        if (balance == null || balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Баланс не может быть отрицательным");
        }
        if (number <= 0) {
            throw new IllegalArgumentException("Номер счёта должен быть положительным");
        }
        if (owner == null || owner.isBlank()) {
            throw new IllegalArgumentException("Владелец не может быть пустым");
        }
    }

    @Override
    public String toString() {
        return String.format("Account{number=%d, owner=%s, balance=%s}", number, owner, balance);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Account account = (Account) obj;
        return number == account.number;
    }
}
