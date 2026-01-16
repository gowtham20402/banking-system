package com.banking.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banking.entity.RefundTransaction;
import com.banking.entity.User;
import com.banking.service.RefundTransactionService;
import com.banking.service.UserService;

@RestController
@RequestMapping("/api/customer")
@CrossOrigin(origins = "http://localhost:4200")
public class RefundsController {

    @Autowired
    private UserService userService;

    @Autowired
    private RefundTransactionService refundTransactionService;

    @GetMapping("/refund-transactions")
    public ResponseEntity<?> getRefunds(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        List<RefundTransaction> transactions = refundTransactionService.getRefundTransactionsByUser(user);
        List<Map<String, Object>> responseList = new ArrayList<>();

        for (RefundTransaction t : transactions) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", t.getId());
            item.put("transactionId", t.getTransactionId());
            item.put("accountNumber", t.getAccount().getAccountNumber());
            item.put("transactionType", t.getTransactionType());
            item.put("status", t.getStatus());
            item.put("amount", String.valueOf(t.getAmount()));
            if (t.getTransactionDate() != null) {
                item.put("transactionDate", String.valueOf(t.getTransactionDate()));
            }
            item.put("description", t.getDescription());
            item.put("reason", t.getReason());
            item.put("originalTransactionId", t.getOriginalTransactionId());
            if (t.getCreatedAt() != null) {
                item.put("createdAt", String.valueOf(t.getCreatedAt()));
            }

            responseList.add(item);
        }

        return ResponseEntity.ok(responseList);
    }
}
