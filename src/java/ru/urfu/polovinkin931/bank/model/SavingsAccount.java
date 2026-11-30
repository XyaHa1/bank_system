package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class SavingsAccount extends Account {
    private static final BigDecimal PERCENT_DIVISOR = new BigDecimal("100");
    private static final BigDecimal MONTHLY_DIVISOR = new BigDecimal("1200");
    private static final int MONEY_SCALE = 2;
    private static final int CALCULATION_SCALE = 10;

    private final BigDecimal interestRate;

    public SavingsAccount(int number, String owner, BigDecimal balance, BigDecimal interestRate) {
        super(number, owner, balance);
        this.interestRate = interestRate;
        validate();
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public BigDecimal applyInterest() {
        BigDecimal interest = balance
                .multiply(interestRate)
                .divide(PERCENT_DIVISOR, MONEY_SCALE, RoundingMode.HALF_UP);

        balance = balance.add(interest);
        return interest;
    }

    public BigDecimal calculateForecast(int months) {
        if (months <= 0) {
            throw new IllegalArgumentException("Срок вклада должен быть больше нуля");
        }
        // A = P * (1 + r / 1200)^m
        BigDecimal monthlyRate = interestRate.divide(MONTHLY_DIVISOR, CALCULATION_SCALE, RoundingMode.HALF_UP);
        BigDecimal factor = BigDecimal.ONE.add(monthlyRate).pow(months);
        return balance.multiply(factor).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    @Override
    public String getDescription() {
        return "Сберегательный счёт (Ставка: " + interestRate + "%). " + super.getDescription();
    }

    @Override
    protected void validate() {
        super.validate();
        if (interestRate == null || interestRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Процентная ставка не может быть отрицательной");
        }
    }

    @Override
    public String toString() {
        return String.format("SavingsAccount{number=%d, owner=%s, balance=%s, interestRate=%s}",
                number, owner, balance, interestRate);
    }
}
