package com.comp5348.bank.config;

import com.comp5348.bank.entity.Account;
import com.comp5348.bank.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final AccountRepository accountRepository;
    
    @Override
    public void run(String... args) {
        if (accountRepository.count() > 0) {
            log.info("Accounts already exist, skipping initialization");
            return;
        }
        
        log.info("Initializing bank accounts...");
        
        // Create store account
        createAccount("STORE_ACCOUNT", "PhoneShop Store", new BigDecimal("1000000.00"), "STORE");
        
        // Create test customer accounts
        createAccount("CUSTOMER_001", "customer", new BigDecimal("50000.00"), "CUSTOMER");
        createAccount("CUSTOMER_002", "testuser", new BigDecimal("50000.00"), "CUSTOMER");
        createAccount("CUSTOMER_003", "admin", new BigDecimal("50000.00"), "CUSTOMER");
        
        log.info("Bank accounts initialized successfully");
    }
    
    private void createAccount(String accountNumber, String accountHolder, 
                               BigDecimal balance, String accountType) {
        Account account = new Account();
        account.setAccountNumber(accountNumber);
        account.setAccountHolder(accountHolder);
        account.setBalance(balance);
        account.setAccountType(accountType);
        accountRepository.save(account);
        log.info("Created {} account: {} for {} with balance ${}", 
                 accountType, accountNumber, accountHolder, balance);
    }
}
