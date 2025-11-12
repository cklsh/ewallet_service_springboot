package com.transaction.ewallet.service;

import com.transaction.ewallet.entity.UserEntity;
import com.transaction.ewallet.repository.TransactionRepository;
import com.transaction.ewallet.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class EWalletServiceConcurrencyTest {

    @Autowired
    private EWalletService eWalletService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private UserEntity testUser;

    @BeforeEach
    public void setup() {
        // Clean DB before test
        transactionRepository.deleteAll();
        userRepository.deleteAll();

        // Create user with initial balance 0
        testUser = new UserEntity();
        testUser.setUsername("concurrent_user");
        testUser.setBalance(BigDecimal.ZERO);
        testUser = userRepository.save(testUser);
    }

    @Test
    public void testConcurrentCredits() throws InterruptedException {
        int threads = 100;
        int transactionsPerThread = 100;
        BigDecimal creditAmount = BigDecimal.valueOf(1000);

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < transactionsPerThread; j++) {
                        eWalletService.credit(testUser.getId(), creditAmount);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        // Reload user from DB
        UserEntity updatedUser = userRepository.findById(testUser.getId()).orElseThrow();

        BigDecimal expectedBalance = creditAmount
                .multiply(BigDecimal.valueOf(transactionsPerThread))
                .multiply(BigDecimal.valueOf(threads));

        assertEquals(new BigDecimal("10000000.00"), updatedUser.getBalance());
        System.out.println("Final balance: " + updatedUser.getBalance());
    }
}
