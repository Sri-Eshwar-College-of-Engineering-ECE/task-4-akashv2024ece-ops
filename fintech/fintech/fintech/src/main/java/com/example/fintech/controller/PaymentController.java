package com.example.fintech.controller;

import com.example.fintech.model.Account;
import com.example.fintech.model.ErrorResponse;
import com.example.fintech.model.Transaction;
import com.example.fintech.service.AuthService;
import com.example.fintech.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PaymentController {
    
    private final AuthService authService;
    private final PaymentService paymentService;
    
    public PaymentController(AuthService authService, PaymentService paymentService) {
        this.authService = authService;
        this.paymentService = paymentService;
    }
    
    private String extractUsernameFromBasicAuth(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Basic ")) {
            String base64Credentials = authHeader.substring(6);
            String credentials = new String(Base64.getDecoder().decode(base64Credentials));
            return credentials.split(":")[0];
        }
        throw new RuntimeException("No authentication provided");
    }
    
    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        try {
            Account account = authService.register(
                request.get("username"),
                request.get("email"),
                request.get("password"),
                request.get("fullName"),
                request.get("phoneNumber")
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Registration successful");
            response.put("accountNumber", account.getAccountNumber());
            response.put("username", account.getUsername());
            response.put("balance", account.getBalance());
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), e.getMessage(), LocalDateTime.now()));
        }
    }
    
    @GetMapping("/auth/login")
    public ResponseEntity<?> login(@RequestHeader("Authorization") String authHeader) {
        try {
            String username = extractUsernameFromBasicAuth(authHeader);
            Account account = authService.getAccount(username);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Login successful");
            response.put("username", account.getUsername());
            response.put("accountNumber", account.getAccountNumber());
            response.put("balance", account.getBalance());
            response.put("fullName", account.getFullName());
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse(HttpStatus.UNAUTHORIZED.value(), e.getMessage(), LocalDateTime.now()));
        }
    }
    
    @PostMapping("/payments/process")
    public ResponseEntity<?> processPayment(@RequestBody Map<String, Object> request,
                                           @RequestHeader("Authorization") String authHeader) {
        try {
            String username = extractUsernameFromBasicAuth(authHeader);
            Account account = authService.getAccount(username);
            
            String toAccount = (String) request.get("toAccount");
            Double amount = Double.parseDouble(request.get("amount").toString());
            String description = (String) request.get("description");
            
            Transaction transaction = paymentService.processPayment(account, toAccount, amount, description);
            
            Map<String, Object> response = new HashMap<>();
            response.put("transactionId", transaction.getTransactionId());
            response.put("amount", transaction.getAmount());
            response.put("status", transaction.getStatus());
            response.put("newBalance", account.getBalance());
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), e.getMessage(), LocalDateTime.now()));
        }
    }
    
    @PostMapping("/payments/add-money")
    public ResponseEntity<?> addMoney(@RequestBody Map<String, Object> request,
                                     @RequestHeader("Authorization") String authHeader) {
        try {
            String username = extractUsernameFromBasicAuth(authHeader);
            Account account = authService.getAccount(username);
            
            Double amount = Double.parseDouble(request.get("amount").toString());
            
            Transaction transaction = paymentService.addMoney(account, amount);
            
            Map<String, Object> response = new HashMap<>();
            response.put("transactionId", transaction.getTransactionId());
            response.put("amount", transaction.getAmount());
            response.put("newBalance", account.getBalance());
            response.put("message", "Money added successfully");
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), e.getMessage(), LocalDateTime.now()));
        }
    }
    
    @GetMapping("/transactions/history")
    public ResponseEntity<?> getHistory(@RequestHeader("Authorization") String authHeader) {
        try {
            String username = extractUsernameFromBasicAuth(authHeader);
            Account account = authService.getAccount(username);
            List<Transaction> transactions = paymentService.getTransactionHistory(account);
            return ResponseEntity.ok(transactions);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), e.getMessage(), LocalDateTime.now()));
        }
    }
    
    @GetMapping("/account/balance")
    public ResponseEntity<?> getBalance(@RequestHeader("Authorization") String authHeader) {
        try {
            String username = extractUsernameFromBasicAuth(authHeader);
            Account account = authService.getAccount(username);
            
            Map<String, Object> response = new HashMap<>();
            response.put("balance", account.getBalance());
            response.put("accountNumber", account.getAccountNumber());
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), e.getMessage(), LocalDateTime.now()));
        }
    }
    
    @GetMapping("/public/health")
    public ResponseEntity<?> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now());
        health.put("service", "Fintech Payment Gateway");
        return ResponseEntity.ok(health);
    }
}