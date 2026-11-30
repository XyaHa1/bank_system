package model;

import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;

public record AccountStatement(
        LocalDateTime generatedAt,
        List<TransactionRecord> transactions
) implements Iterable<TransactionRecord> {

    public AccountStatement {
        transactions = List.copyOf(transactions);
    }

    @Override
    public Iterator<TransactionRecord> iterator() {
        return transactions.iterator();
    }
}
