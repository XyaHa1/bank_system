package model;

import exception.InsufficientFundsException;

import java.math.BigDecimal;

public class CreditAccount extends Account {
    private final BigDecimal creditLimit;

    public CreditAccount(int number, String owner, BigDecimal balance, BigDecimal creditLimit) {
        super(number, owner, balance);
        this.creditLimit = creditLimit;
        validate();
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    @Override
    public void withdraw(BigDecimal amount) throws InsufficientFundsException {
        validateAmount(amount, "Сумма снятия должна быть больше нуля");

        BigDecimal availableFunds = this.balance.add(this.creditLimit);
        if (availableFunds.subtract(amount).compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientFundsException("Превышен кредитный лимит. Недостаточно доступных средств");
        }

        balance = balance.subtract(amount);
    }

    @Override
    public String getDescription() {
        return String.format("Кредитный счёт (Лимит: %s). %s", creditLimit, super.getDescription());
    }

    @Override
    protected void validate() {
        if (number <= 0) {
            throw new IllegalArgumentException("Номер счёта должен быть положительным");
        }
        if (owner == null || owner.isBlank()) {
            throw new IllegalArgumentException("Владелец не может быть пустым");
        }
        if (creditLimit == null || creditLimit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Кредитный лимит должен быть положительным");
        }
        if (balance == null || balance.add(creditLimit).compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Начальный баланс выходит за пределы кредитного лимита");
        }
    }

    @Override
    public String toString() {
        return String.format("CreditAccount{number=%d, owner=%s, balance=%s, creditLimit=%s}",
                number, owner, balance, creditLimit);
    }
}
