package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record TransactionRecord(
        LocalDateTime timestamp,
        OperationType type,
        Integer fromAccount,
        Integer toAccount,
        BigDecimal amount,
        String details
) {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    @Override
    public String toString() {
        return String.format("[%s] %s | Сумма: %s | %s",
                timestamp.format(FORMATTER), type.getDescription(), amount, details);
    }
}
