package io;

import java.math.BigDecimal;

public interface UserIO extends AutoCloseable {
    void print(String message);
    void println(String message);
    String readLine(String prompt);
    int readIntInRange(String prompt, int min, int max);
    int readPositiveIntOrCancel(String prompt, int cancelCode);
    BigDecimal readPositiveAmountOrCancel(String prompt, int cancelCode);
    BigDecimal readNonNegativeAmountOrCancel(String prompt, int cancelCode);

    @Override
    void close();
}
