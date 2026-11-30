package model;

import java.math.BigDecimal;

public class BankAccount extends Account {

    public BankAccount(int number, String owner, BigDecimal balance) {
        super(number, owner, balance);
        validate();
    }

    @Override
    public String getDescription() {
        return String.format("Банковский счёт. %s", super.getDescription());
    }

    @Override
    public String toString() {
        return String.format("BankAccount{number=%d, owner='%s', balance=%s}",
                number, owner, balance);
    }
}
