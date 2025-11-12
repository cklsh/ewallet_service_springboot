package com.transaction.ewallet.controller;

import com.transaction.ewallet.entity.TransactionEntity;
import com.transaction.ewallet.service.EWalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final EWalletService eWalletService;

    public TransactionController(EWalletService eWalletService) {
        this.eWalletService = eWalletService;
    }

    @PostMapping("/credit")
    public ResponseEntity<?> credit(@RequestBody Map<String, Object> req) {
        try {
            Long userId = Long.valueOf(req.get("user_id").toString());
            BigDecimal amount = new BigDecimal(req.get("amount").toString());

            TransactionEntity tx = eWalletService.credit(userId, amount);
            BigDecimal newBalance = tx.getUser().getBalance();

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "transaction_id", tx.getId(),
                    "new_balance", newBalance
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/debit")
    public ResponseEntity<?> debit(@RequestBody Map<String, Object> req) {
        try {
            Long userId = Long.valueOf(req.get("user_id").toString());
            BigDecimal amount = new BigDecimal(req.get("amount").toString());

            TransactionEntity tx = eWalletService.debit(userId, amount);
            BigDecimal newBalance = tx.getUser().getBalance();

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "transaction_id", tx.getId(),
                    "new_balance", newBalance
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }
}
