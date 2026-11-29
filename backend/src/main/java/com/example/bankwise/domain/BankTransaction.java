package com.example.bankwise.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bank_transactions")
public class BankTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true) private String reference;
    @Column(nullable = false) private String type;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(nullable = false) private String status;
    @Column(nullable = false) private String description;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    @ManyToOne(fetch = FetchType.LAZY, optional = false) private BankAccount account;

    protected BankTransaction() {}
    public BankTransaction(String reference, String type, BigDecimal amount, String status,
                           String description, BankAccount account) {
        this.reference = reference; this.type = type; this.amount = amount;
        this.status = status; this.description = description; this.account = account;
    }
    public Long getId() { return id; }
    public String getReference() { return reference; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public BankAccount getAccount() { return account; }
}
