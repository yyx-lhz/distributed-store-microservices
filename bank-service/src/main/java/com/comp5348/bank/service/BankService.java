package com.comp5348.bank.service;

import com.comp5348.bank.dto.PaymentRequest;
import com.comp5348.bank.dto.PaymentResponse;
import com.comp5348.bank.entity.Account;
import com.comp5348.bank.entity.Transaction;
import com.comp5348.bank.repository.AccountRepository;
import com.comp5348.bank.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class BankService {
    
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        log.info("Processing payment: orderId={}, from={}, to={}, amount={}", 
                 request.getOrderId(), request.getFromAccount(), 
                 request.getToAccount(), request.getAmount());
        
        // Simulate 30% failure rate for testing failure scenarios
        boolean simulateFailure = Math.random() < 0.3;
        
        if (simulateFailure) {
            log.warn("Payment simulation failed for order: {}", request.getOrderId());
            return saveFailedTransaction(request, "PAYMENT", "Simulated payment failure - Please try again");
        }
        
        // Verify source account
        Account fromAccount = accountRepository.findByAccountNumber(request.getFromAccount())
                .orElse(null);
        
        if (fromAccount == null) {
            log.error("Source account not found: {}", request.getFromAccount());
            return saveFailedTransaction(request, "PAYMENT", "Source account not found");
        }
        
        // Verify destination account
        Account toAccount = accountRepository.findByAccountNumber(request.getToAccount())
                .orElse(null);
        
        if (toAccount == null) {
            log.error("Destination account not found: {}", request.getToAccount());
            return saveFailedTransaction(request, "PAYMENT", "Destination account not found");
        }
        
        // Check balance
        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            log.error("Insufficient balance for account: {}", request.getFromAccount());
            return saveFailedTransaction(request, "PAYMENT", "Insufficient balance");
        }
        
        // Execute transfer
        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));
        
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
        
        // Save transaction record
        Transaction transaction = new Transaction();
        transaction.setOrderId(request.getOrderId());
        transaction.setFromAccount(request.getFromAccount());
        transaction.setToAccount(request.getToAccount());
        transaction.setAmount(request.getAmount());
        transaction.setType("PAYMENT");
        transaction.setStatus("SUCCESS");
        transaction.setMessage("Payment processed successfully");
        transaction = transactionRepository.save(transaction);
        
        log.info("Payment successful: transactionId={}, orderId={}", 
                 transaction.getId(), request.getOrderId());
        
        return new PaymentResponse("SUCCESS", "Payment processed successfully", transaction.getId());
    }
    
    @Transactional
    public PaymentResponse processRefund(PaymentRequest request) {
        log.info("Processing refund: orderId={}, from={}, to={}, amount={}", 
                 request.getOrderId(), request.getFromAccount(), 
                 request.getToAccount(), request.getAmount());
        
        // Verify store account
        Account fromAccount = accountRepository.findByAccountNumber(request.getFromAccount())
                .orElse(null);
        
        if (fromAccount == null) {
            log.error("Store account not found: {}", request.getFromAccount());
            return saveFailedTransaction(request, "REFUND", "Store account not found");
        }
        
        // Verify customer account
        Account toAccount = accountRepository.findByAccountNumber(request.getToAccount())
                .orElse(null);
        
        if (toAccount == null) {
            log.error("Customer account not found: {}", request.getToAccount());
            return saveFailedTransaction(request, "REFUND", "Customer account not found");
        }
        
        // Check store account balance
        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            log.error("Insufficient balance in store account");
            return saveFailedTransaction(request, "REFUND", "Insufficient balance in store account");
        }
        
        // Execute refund
        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));
        
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
        
        // Save transaction record
        Transaction transaction = new Transaction();
        transaction.setOrderId(request.getOrderId());
        transaction.setFromAccount(request.getFromAccount());
        transaction.setToAccount(request.getToAccount());
        transaction.setAmount(request.getAmount());
        transaction.setType("REFUND");
        transaction.setStatus("SUCCESS");
        transaction.setMessage("Refund processed successfully");
        transaction = transactionRepository.save(transaction);
        
        log.info("Refund successful: transactionId={}, orderId={}", 
                 transaction.getId(), request.getOrderId());
        
        return new PaymentResponse("SUCCESS", "Refund completed", transaction.getId());
    }
    
    @Transactional
    public Account createAccount(String accountNumber, String accountHolder, java.math.BigDecimal initialBalance) {
        log.info("Creating account: accountNumber={}, holder={}, initialBalance={}",
                 accountNumber, accountHolder, initialBalance);

        // Check if account already exists
        if (accountRepository.findByAccountNumber(accountNumber).isPresent()) {
            log.warn("Account already exists: {}", accountNumber);
            throw new IllegalArgumentException("Account already exists: " + accountNumber);
        }

        Account account = new Account();
        account.setAccountNumber(accountNumber);
        account.setAccountHolder(accountHolder);
        account.setBalance(initialBalance);
        account.setAccountType("CUSTOMER");

        account = accountRepository.save(account);
        log.info("Account created successfully: {}", accountNumber);

        return account;
    }

    private PaymentResponse saveFailedTransaction(PaymentRequest request, String type, String message) {
        log.info(request.toString());
        Transaction transaction = new Transaction();
        transaction.setOrderId(request.getOrderId());
        transaction.setFromAccount(request.getFromAccount());
        transaction.setToAccount(request.getToAccount());
        transaction.setAmount(request.getAmount());
        transaction.setType(type);
        transaction.setStatus("FAILED");
        transaction.setMessage(message);
        transaction = transactionRepository.save(transaction);

        return new PaymentResponse("FAILED", message, transaction.getId());
    }
}
