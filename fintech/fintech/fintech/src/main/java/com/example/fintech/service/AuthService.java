package com.example.fintech.service;

import com.example.fintech.model.Account;
import com.example.fintech.repository.AccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    
    public AuthService(AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    public Account register(String username, String email, String password, String fullName, String phoneNumber) {
        if (accountRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (accountRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }
        
        Account account = new Account();
        account.setUsername(username);
        account.setEmail(email);
        account.setPassword(passwordEncoder.encode(password));
        account.setFullName(fullName);
        account.setPhoneNumber(phoneNumber);
        
        return accountRepository.save(account);
    }
    
    public Account authenticate(String username, String password) {
        Account account = accountRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        
        if (!passwordEncoder.matches(password, account.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        
        return account;
    }
    
    public Account getAccount(String username) {
        return accountRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("Account not found"));
    }
}