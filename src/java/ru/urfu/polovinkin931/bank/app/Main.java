package app;

import io.*;
import service.BankService;

public class Main {
    public static void main(String[] args) {
        try (UserIO io = new ConsoleIO()) {
            BankService bankService = new BankService();
            BankApplication app = new BankApplication(io, bankService);
            app.run();
        }
    }
}
