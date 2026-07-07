package com.comp5348.app.config;

import com.comp5348.app.entity.Product;
import com.comp5348.app.entity.User;
import com.comp5348.app.repository.ProductRepository;
import com.comp5348.app.repository.UserRepository;
import com.comp5348.app.service.BankConnector;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BankConnector bankConnector;

    private static final BigDecimal INITIAL_BANK_BALANCE = new BigDecimal("100000");

    @Override
    public void run(String... args) {
        log.info("Initializing store data...");

        // Initialize products
        initializeProducts();

        // Initialize test users
        initializeUsers();

        log.info("Store data initialization complete");
    }

    private void initializeProducts() {
        if (productRepository.count() > 0) {
            log.info("Products already exist, skipping product initialization");
            return;
        }

        log.info("Creating initial products...");

        createProduct("P001", "Laptop", "High-performance laptop with 16GB RAM", new BigDecimal("1299.99"), "Dell", "laptop.jpg");
        createProduct("P002", "Smartphone", "Latest smartphone with advanced camera", new BigDecimal("899.99"), "Samsung", "galaxy.jpg");
        createProduct("P003", "Headphones", "Wireless noise-cancelling headphones", new BigDecimal("299.99"), "Sony", "headphones.jpg");
        createProduct("P004", "Keyboard", "Mechanical gaming keyboard with RGB", new BigDecimal("149.99"), "Logitech", "keyboard.jpg");
        createProduct("P005", "Mouse", "Wireless ergonomic mouse", new BigDecimal("79.99"), "Logitech", "mouse.jpg");

        log.info("Created 5 initial products");
    }

    private void createProduct(String productId, String name, String description, BigDecimal price, String brand, String image) {
        Product product = new Product();
        product.setProductId(productId);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setBrand(brand);
        product.setImage(image);
        productRepository.save(product);
        log.info("Created product: {} - {} (${}) ", productId, name, price);
    }

    private void initializeUsers() {
        if (userRepository.count() > 0) {
            log.info("Users already exist, skipping user initialization");
            return;
        }

        log.info("Creating test users...");

        // Required test account as per assignment specification
        createUser("customer", "COMP5348", "customer@store.com", "CUSTOMER_001");
        
        // Additional test accounts
        createUser("testuser", "password123", "testuser@example.com", "CUSTOMER_002");
        createUser("admin", "admin123", "admin@example.com", "CUSTOMER_003");

        log.info("Created 3 test users");
    }

    private void createUser(String username, String password, String email, String bankAccountParam) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);

        // Create bank account with initial balance via bank service
        String bankAccount = bankConnector.createBankAccount(username, INITIAL_BANK_BALANCE);

        if (bankAccount == null) {
            log.warn("Failed to create bank account for user: {}, using parameter: {}", username, bankAccountParam);
            bankAccount = bankAccountParam; // Fallback to parameter if bank service call fails
        }

        user.setBankAccount(bankAccount);
        userRepository.save(user);
        log.info("Created user: {} ({}) with bank account: {}, initialBalance: {}",
                 username, email, bankAccount, INITIAL_BANK_BALANCE);
    }
}
