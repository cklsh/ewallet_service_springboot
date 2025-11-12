package com.transaction.ewallet.repository;

import com.transaction.ewallet.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    // Pessimistic lock method
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM UserEntity u WHERE u.id = :id")
    UserEntity findByIdForUpdate(@Param("id") Long id);

    // Atomic balance update method
    @Transactional
    @Modifying
    @Query("UPDATE UserEntity u SET u.balance = u.balance + :amount WHERE u.id = :userId")
    void addBalance(@Param("userId") Long userId, @Param("amount") java.math.BigDecimal amount);
}
