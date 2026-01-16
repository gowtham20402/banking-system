package com.banking.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banking.entity.Account;
import com.banking.entity.Rating;
import com.banking.entity.RefundTransaction;
import com.banking.entity.User;
import com.banking.service.AccountService;
import com.banking.service.RatingService;
import com.banking.service.RefundTransactionService;
import com.banking.service.UserService;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:4200")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private RefundTransactionService refundTransactionService;

    @Autowired
    private RatingService ratingService;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard() {
        return ResponseEntity.ok("Welcome to Admin Dashboard");
    }

    @GetMapping("/customers")
    public ResponseEntity<?> getAllCustomers() {
        List<User> customers = userService.getAllCustomers();
        List<Map<String, Object>> responses = new ArrayList<>();

        for (User customer : customers) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", customer.getId());
            item.put("username", customer.getUsername());
            item.put("email", customer.getEmail());
            item.put("phone", customer.getPhone());
            item.put("address", customer.getAddress());
            item.put("city", customer.getCity());
            item.put("state", customer.getState());
            item.put("zipCode", customer.getZipCode());
            if (customer.getDateOfBirth() != null) {
                item.put("dateOfBirth", customer.getDateOfBirth().toString());
            }

            Account account = accountService.getAccountByUser(customer);
            if (account != null) {
                item.put("accountNumber", account.getAccountNumber());
                item.put("accountType", account.getAccountType());
            }

            responses.add(item);
        }

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/refund-transactions")
    public ResponseEntity<?> getAllRefundTransactions() {
        List<RefundTransaction> transactions = refundTransactionService.getAllRefundTransactions();
        List<Map<String, Object>> responses = new ArrayList<>();

        for (RefundTransaction t : transactions) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", t.getId());
            item.put("transactionId", t.getTransactionId());
            item.put("accountNumber", t.getAccount().getAccountNumber());
            item.put("transactionType", t.getTransactionType());
            item.put("status", t.getStatus());
            item.put("amount", t.getAmount().toString());
            if (t.getTransactionDate() != null) {
                item.put("transactionDate", t.getTransactionDate().toString());
            }
            item.put("description", t.getDescription());
            item.put("reason", t.getReason());
            item.put("originalTransactionId", t.getOriginalTransactionId());
            if (t.getCreatedAt() != null) {
                item.put("createdAt", t.getCreatedAt().toString());
            }
            responses.add(item);
        }

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/ratings")
    public ResponseEntity<?> getAllRatings() {
        List<Rating> ratings = ratingService.getAllRatings();
        List<Map<String, Object>> responses = new ArrayList<>();

        for (Rating r : ratings) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", r.getId());
            item.put("username", r.getUser().getUsername());
            item.put("rating", r.getRating());
            item.put("review", r.getReview());
            if (r.getCreatedAt() != null) {
                item.put("createdAt", r.getCreatedAt().toString());
            }
            responses.add(item);
        }

        return ResponseEntity.ok(responses);
    }
}

