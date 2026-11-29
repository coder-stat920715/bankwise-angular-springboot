package com.example.bankwise.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "customers")
public class Customer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String fullName;
    @Column(nullable = false, unique = true) private String email;
    @Column(nullable = false, unique = true) private String customerNumber;
    @Column(nullable = false) private String status = "ACTIVE";
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();

    protected Customer() {}
    public Customer(String fullName, String email, String customerNumber) {
        this.fullName = fullName; this.email = email; this.customerNumber = customerNumber;
    }
    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getCustomerNumber() { return customerNumber; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
