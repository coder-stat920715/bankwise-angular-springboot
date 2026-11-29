package com.example.bankwise.web;

import com.example.bankwise.dto.ApiDtos.*;
import com.example.bankwise.service.BankingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class BankingController {
    private final BankingService service;
    public BankingController(BankingService service) { this.service = service; }

    @GetMapping("/dashboard") public DashboardResponse dashboard() { return service.dashboard(); }
    @GetMapping("/customers") public List<CustomerResponse> customers() { return service.customers(); }
    @PostMapping("/customers") public CustomerResponse createCustomer(@Valid @RequestBody CustomerRequest request) {
        return service.createCustomer(request);
    }
    @GetMapping("/accounts") public List<AccountResponse> accounts() { return service.accounts(); }
    @GetMapping("/accounts/{number}") public AccountResponse account(@PathVariable String number) {
        return service.account(number);
    }
    @GetMapping("/accounts/{number}/transactions")
    public List<TransactionResponse> transactions(@PathVariable String number) {
        return service.transactions(number);
    }
    @PostMapping("/transfers") public TransferResponse transfer(@Valid @RequestBody TransferRequest request) {
        return service.transfer(request);
    }
}
