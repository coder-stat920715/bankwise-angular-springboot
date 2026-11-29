package com.example.bankwise.repository;
import com.example.bankwise.domain.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {
    List<BankTransaction> findTop20ByAccount_AccountNumberOrderByCreatedAtDesc(String accountNumber);
    long count();
}
