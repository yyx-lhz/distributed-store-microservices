package com.comp5348.app.service;

import com.comp5348.app.dto.LoginRequest;
import com.comp5348.app.dto.LoginResponse;
import com.comp5348.app.entity.User;
import com.comp5348.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BankConnector bankConnector;

    private static final BigDecimal INITIAL_BANK_BALANCE = new BigDecimal("100000");

    @Transactional
    public User registerUser(String username, String password, String email) {
        log.info("Registering new user: {}", username);

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists: " + username);
        }

        // Create user in database
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);

        // Create bank account with initial balance of 100,000
        String bankAccount = bankConnector.createBankAccount(username, INITIAL_BANK_BALANCE);

        if (bankAccount == null) {
            log.error("Failed to create bank account for user: {}", username);
            throw new RuntimeException("Failed to create bank account. Please try again later.");
        }

        user.setBankAccount(bankAccount);
        User savedUser = userRepository.save(user);

        log.info("User registered successfully: {}, bankAccount: {}, initialBalance: {}",
                 username, bankAccount, INITIAL_BANK_BALANCE);

        return savedUser;
    }

    public LoginResponse login(LoginRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        log.info("User logged in successfully: {}", request.getUsername());

        return new LoginResponse(
                "Login successful",
                user.getUsername(),
                user.getEmail()
        );
    }

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
    }
}
