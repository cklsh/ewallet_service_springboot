package com.transaction.ewallet.service;

import com.transaction.ewallet.entity.TransactionEntity;
import com.transaction.ewallet.entity.UserEntity;
import com.transaction.ewallet.repository.TransactionRepository;
import com.transaction.ewallet.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class EWalletService {

    private static final Logger logger = LoggerFactory.getLogger(EWalletService.class);

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public EWalletService(UserRepository userRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public TransactionEntity credit(Long userId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid amount");
        }

        // Fetch user with database row lock
        UserEntity user = userRepository.findByIdForUpdate(userId);

        user.setBalance(user.getBalance().add(amount));
        userRepository.save(user);

        TransactionEntity tx = new TransactionEntity();
        tx.setUser(user);
        tx.setAmount(amount);
        tx.setType("credit");

        TransactionEntity savedTx = transactionRepository.save(tx);

        logger.info("Credit {} to user {}, new balance: {}", amount, user.getUsername(), user.getBalance());
        return savedTx;
    }


    @Transactional
    public synchronized TransactionEntity debit(Long userId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid amount");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        user.setBalance(user.getBalance().subtract(amount));
        userRepository.save(user);

        TransactionEntity tx = new TransactionEntity();
        tx.setUser(user);
        tx.setAmount(amount);
        tx.setType("debit");
        TransactionEntity savedTx = transactionRepository.save(tx);

        logger.info("Debit {} from user {}, new balance: {}", amount, user.getUsername(), user.getBalance());
        return savedTx;
    }
}