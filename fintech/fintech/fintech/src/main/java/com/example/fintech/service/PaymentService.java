package com.example.fintech.service;

import com.example.fintech.model.Account;
import com.example.fintech.model.Transaction;
import com.example.fintech.repository.AccountRepository;
import com.example.fintech.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PaymentService {
    
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    
    public PaymentService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }
    
    @Transactional
    public Transaction processPayment(Account fromAccount, String toAccountNumber, Double amount, String description) {
        Account toAccount = accountRepository.findByAccountNumber(toAccountNumber)
            .orElseThrow(() -> new RuntimeException("Destination account not found"));
        
        if (fromAccount.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }
        
        Transaction transaction = new Transaction();
        transaction.setFromAccount(fromAccount.getAccountNumber());
        transaction.setToAccount(toAccount.getAccountNumber());
        transaction.setAmount(amount);
        transaction.setDescription(description);
        transaction.setAccount(fromAccount);
        
        // Process payment
        fromAccount.setBalance(fromAccount.getBalance() - amount);
        toAccount.setBalance(toAccount.getBalance() + amount);
        
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
        
        transaction.setStatus("SUCCESS");
        
        return transactionRepository.save(transaction);
    }
    
    @Transactional
    public Transaction addMoney(Account account, Double amount) {
        if (amount <= 0 || amount > 10000) {
            throw new RuntimeException("Invalid amount");
        }
        
        Transaction transaction = new Transaction();
        transaction.setFromAccount("EXTERNAL");
        transaction.setToAccount(account.getAccountNumber());
        transaction.setAmount(amount);
        transaction.setDescription("Money added to wallet");
        transaction.setAccount(account);
        transaction.setStatus("SUCCESS");
        
        account.setBalance(account.getBalance() + amount);
        accountRepository.save(account);
        
        return transactionRepository.save(transaction);
    }
    
    public List<Transaction> getTransactionHistory(Account account) {
        return transactionRepository.findByAccountOrderByCreatedAtDesc(account);
    }
    
    public Double getBalance(Account account) {
        return account.getBalance();
    }
}