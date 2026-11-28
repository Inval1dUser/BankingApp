package com.bankingapp.dao.Transaction;

import com.bankingapp.model.Transaction;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionDao {
    Transaction create(Transaction transaction);
    Transaction findById(Long transactionId);
    List<Transaction> findByAccountNum(Long accountNum);
    List<Transaction> findByAccountNumAndType(Long accountNum, String type);
    List<Transaction> findByAccountNumAndDateRange(
        Long accountNum, LocalDateTime start, LocalDateTime end);
}