package model;

public enum OperationType {
    CREATE_ACCOUNT(1, "Открытие счёта"),
    DEPOSIT(2, "Пополнение счёта"),
    WITHDRAW(3, "Снятие средств"),
    TRANSFER(4, "Межсчетовой перевод"),
    FORECAST(5, "Расчёт доходности вклада");

    private final int code;
    private final String description;

    OperationType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static OperationType fromCode(int code) {
        for (OperationType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Неизвестный код операции: " + code);
    }
}
