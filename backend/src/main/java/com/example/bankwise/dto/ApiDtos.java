package com.example.bankwise.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class ApiDtos {
    private ApiDtos() {}
    public record CustomerRequest(@NotBlank String fullName, @Email @NotBlank String email) {}
    public record CustomerResponse(Long id, String customerNumber, String fullName, String email, String status) {}
    public record AccountResponse(Long id, String accountNumber, String accountType, BigDecimal balance,
                                  String currency, String status, String customerName) {}
    public record TransactionResponse(String reference, String type, BigDecimal amount, String status,
                                       String description, LocalDateTime createdAt) {}
    public record TransferRequest(@NotBlank String fromAccountNumber, @NotBlank String toAccountNumber,
                                  @NotNull @DecimalMin("0.01") BigDecimal amount,
                                  @NotBlank @Size(max=120) String description) {}
    public record TransferResponse(String reference, String status, BigDecimal amount,
                                   String fromAccountNumber, String toAccountNumber) {}
    public record DashboardResponse(long customers, long accounts, long transactions,
                                    BigDecimal totalDeposits) {}
}
