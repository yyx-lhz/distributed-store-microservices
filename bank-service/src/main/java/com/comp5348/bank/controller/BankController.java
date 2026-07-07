package com.comp5348.bank.controller;

import com.comp5348.bank.dto.AccountCreateRequest;
import com.comp5348.bank.dto.PaymentRequest;
import com.comp5348.bank.dto.PaymentResponse;
import com.comp5348.bank.entity.Account;
import com.comp5348.bank.entity.Transaction;
import com.comp5348.bank.repository.TransactionRepository;
import com.comp5348.bank.service.BankService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/bank")
@RequiredArgsConstructor
@Slf4j
public class BankController {

    private final BankService bankService;
    private final TransactionRepository transactionRepository;
    
    @PostMapping("/payment")
    public ResponseEntity<PaymentResponse> processPayment(@RequestBody PaymentRequest request) {
        log.info("Received payment request: {}", request);
        PaymentResponse response = bankService.processPayment(request);
        
        if ("SUCCESS".equals(response.getStatus())) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @PostMapping("/refund")
    public ResponseEntity<PaymentResponse> processRefund(@RequestBody PaymentRequest request) {
        log.info("Received refund request: {}", request);
        // Refund requires swapping from and to accounts
        PaymentRequest refundRequest = new PaymentRequest(
            request.getOrderId(),
            request.getToAccount(),   // From store account
            request.getFromAccount(), // Back to customer account
            request.getAmount()
        );
        PaymentResponse response = bankService.processRefund(refundRequest);
        
        if ("SUCCESS".equals(response.getStatus())) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @GetMapping("/transactions")
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        return ResponseEntity.ok(transactionRepository.findAllByOrderByCreatedAtDesc());
    }
    
    @GetMapping("/transactions/{orderId}")
    public ResponseEntity<List<Transaction>> getTransactionsByOrderId(@PathVariable String orderId) {
        return ResponseEntity.ok(transactionRepository.findByOrderIdOrderByCreatedAtDesc(orderId));
    }

    @PostMapping("/accounts")
    public ResponseEntity<?> createAccount(@RequestBody AccountCreateRequest request) {
        log.info("Received account creation request: {}", request.getAccountNumber());

        try {
            Account account = bankService.createAccount(
                request.getAccountNumber(),
                request.getAccountHolder(),
                request.getInitialBalance()
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                        "status", "SUCCESS",
                        "message", "Account created successfully",
                        "accountNumber", account.getAccountNumber(),
                        "balance", account.getBalance()
                    ));
        } catch (IllegalArgumentException e) {
            log.error("Account creation failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                        "status", "FAILED",
                        "message", e.getMessage()
                    ));
        } catch (Exception e) {
            log.error("Unexpected error creating account", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                        "status", "ERROR",
                        "message", "Internal server error"
                    ));
        }
    }
}
