package com.example.fintech.repository;

import com.example.fintech.model.Account;
import com.example.fintech.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountOrderByCreatedAtDesc(Account account);
    List<Transaction> findByStatus(String status);
}