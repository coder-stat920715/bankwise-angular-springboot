package com.example.bankwise.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "bank_accounts")
public class BankAccount {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true) private String accountNumber;
    @Column(nullable = false) private String accountType;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal balance;
    @Column(nullable = false) private String currency = "INR";
    @Column(nullable = false) private String status = "ACTIVE";
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Customer customer;

    protected BankAccount() {}
    public BankAccount(String accountNumber, String accountType, BigDecimal balance, Customer customer) {
        this.accountNumber = accountNumber; this.accountType = accountType;
        this.balance = balance; this.customer = customer;
    }
    public Long getId() { return id; }
    public String getAccountNumber() { return accountNumber; }
    public String getAccountType() { return accountType; }
    public BigDecimal getBalance() { return balance; }
    public String getCurrency() { return currency; }
    public String getStatus() { return status; }
    public Customer getCustomer() { return customer; }
    public void debit(BigDecimal amount) {
        if (balance.compareTo(amount) < 0) throw new IllegalArgumentException("Insufficient funds");
        balance = balance.subtract(amount);
    }
    public void credit(BigDecimal amount) { balance = balance.add(amount); }
}
