package com.banking.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.banking.entity.Account;
import com.banking.entity.RefundTransaction;
import com.banking.entity.User;
import com.banking.repository.RefundTransactionRepository;

@Service
public class RefundTransactionService {
    @Autowired
    private RefundTransactionRepository refundTransactionRepository;

    @Autowired
    private AccountService accountService;

    public List<RefundTransaction> getRefundTransactionsByUser(User user) {
        Account account = accountService.getAccountByUser(user);
        if (account == null) {
            return List.of();
        }
        return refundTransactionRepository.findByAccountOrderByTransactionDateDesc(account);
    }

    public List<RefundTransaction> getAllRefundTransactions() {
        return refundTransactionRepository.findAllByOrderByTransactionDateDesc();
    }

    public RefundTransaction createRefundTransaction(Account account, String transactionType, 
                                                     String status, BigDecimal amount, 
                                                     String description, String reason, 
                                                     String originalTransactionId) {
        RefundTransaction transaction = new RefundTransaction();
        transaction.setAccount(account);
        transaction.setTransactionType(transactionType);
        transaction.setStatus(status);
        transaction.setAmount(amount);
        transaction.setDescription(description);
        transaction.setReason(reason);
        transaction.setOriginalTransactionId(originalTransactionId);
        transaction.setTransactionDate(LocalDateTime.now());
        return refundTransactionRepository.save(transaction);
    }
}







