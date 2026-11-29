package com.example.bankwise.service;

import com.example.bankwise.domain.*;
import com.example.bankwise.dto.ApiDtos.*;
import com.example.bankwise.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
import java.util.UUID;

@Service
public class BankingService {
    private final CustomerRepository customers;
    private final BankAccountRepository accounts;
    private final BankTransactionRepository transactions;

    public BankingService(CustomerRepository customers, BankAccountRepository accounts,
                          BankTransactionRepository transactions) {
        this.customers = customers; this.accounts = accounts; this.transactions = transactions;
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> customers() {
        return customers.findAll().stream().map(c -> new CustomerResponse(
                c.getId(), c.getCustomerNumber(), c.getFullName(), c.getEmail(), c.getStatus())).toList();
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        if (customers.existsByEmailIgnoreCase(request.email()))
            throw new IllegalArgumentException("Email is already registered");
        String number = "CIF" + System.currentTimeMillis();
        Customer c = customers.save(new Customer(request.fullName(), request.email(), number));
        return new CustomerResponse(c.getId(), c.getCustomerNumber(), c.getFullName(), c.getEmail(), c.getStatus());
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> accounts() {
        return accounts.findAll().stream().map(this::toAccount).toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse account(String number) {
        return toAccount(accounts.findByAccountNumber(number)
                .orElseThrow(() -> new NoSuchElementException("Account not found")));
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> transactions(String accountNumber) {
        if (accounts.findByAccountNumber(accountNumber).isEmpty())
            throw new NoSuchElementException("Account not found");
        return transactions.findTop20ByAccount_AccountNumberOrderByCreatedAtDesc(accountNumber)
                .stream().map(t -> new TransactionResponse(t.getReference(), t.getType(), t.getAmount(),
                        t.getStatus(), t.getDescription(), t.getCreatedAt())).toList();
    }

    @Transactional
    public TransferResponse transfer(TransferRequest request) {
        if (request.fromAccountNumber().equals(request.toAccountNumber()))
            throw new IllegalArgumentException("Source and destination accounts must differ");
        if (request.amount().scale() > 2)
            throw new IllegalArgumentException("Amount can have at most 2 decimal places");

        // Lock in deterministic account-number order to reduce deadlock risk.
        String first = request.fromAccountNumber().compareTo(request.toAccountNumber()) < 0
                ? request.fromAccountNumber() : request.toAccountNumber();
        String second = first.equals(request.fromAccountNumber())
                ? request.toAccountNumber() : request.fromAccountNumber();

        BankAccount a1 = accounts.findByAccountNumberForUpdate(first)
                .orElseThrow(() -> new NoSuchElementException("Account not found: " + first));
        BankAccount a2 = accounts.findByAccountNumberForUpdate(second)
                .orElseThrow(() -> new NoSuchElementException("Account not found: " + second));
        BankAccount from = a1.getAccountNumber().equals(request.fromAccountNumber()) ? a1 : a2;
        BankAccount to = from == a1 ? a2 : a1;

        if (!"ACTIVE".equals(from.getStatus()) || !"ACTIVE".equals(to.getStatus()))
            throw new IllegalArgumentException("Both accounts must be active");
        if (!from.getCurrency().equals(to.getCurrency()))
            throw new IllegalArgumentException("Currency mismatch");

        from.debit(request.amount());
        to.credit(request.amount());
        String ref = "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        transactions.save(new BankTransaction(ref, "DEBIT", request.amount(), "SUCCESS",
                request.description(), from));
        transactions.save(new BankTransaction(ref + "-C", "CREDIT", request.amount(), "SUCCESS",
                request.description(), to));
        return new TransferResponse(ref, "SUCCESS", request.amount(),
                from.getAccountNumber(), to.getAccountNumber());
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        BigDecimal total = accounts.findAll().stream().map(BankAccount::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new DashboardResponse(customers.count(), accounts.count(), transactions.count(), total);
    }

    private AccountResponse toAccount(BankAccount a) {
        return new AccountResponse(a.getId(), a.getAccountNumber(), a.getAccountType(),
                a.getBalance(), a.getCurrency(), a.getStatus(), a.getCustomer().getFullName());
    }
}
