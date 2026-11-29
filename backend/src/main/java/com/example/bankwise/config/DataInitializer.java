package com.example.bankwise.config;

import com.example.bankwise.domain.*;
import com.example.bankwise.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import java.math.BigDecimal;

@Configuration
public class DataInitializer {
    @Bean CommandLineRunner seed(CustomerRepository customers, BankAccountRepository accounts,
                                 BankTransactionRepository txns) {
        return args -> {
            if (customers.count() > 0) return;
            Customer a = customers.save(new Customer("Aarav Sharma", "aarav@example.com", "CIF10001"));
            Customer b = customers.save(new Customer("Diya Iyer", "diya@example.com", "CIF10002"));
            BankAccount a1 = accounts.save(new BankAccount("1000000001", "SAVINGS", new BigDecimal("125000.00"), a));
            BankAccount a2 = accounts.save(new BankAccount("1000000002", "CURRENT", new BigDecimal("82000.00"), b));
            txns.save(new BankTransaction("TXN-OPEN-1001", "CREDIT", new BigDecimal("125000.00"),
                    "SUCCESS", "Opening balance", a1));
            txns.save(new BankTransaction("TXN-OPEN-1002", "CREDIT", new BigDecimal("82000.00"),
                    "SUCCESS", "Opening balance", a2));
        };
    }
}
