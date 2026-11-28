package com.bankingapp.dao.Transaction;

import com.bankingapp.model.Transaction;
import java.util.List;
import java.time.LocalDateTime;

public class TransactionDaoImpl implements TransactionDao {

    @Override 
    public Transaction create(Transaction transaction){
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override 
    public Transaction findById(Long transactionId){
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override 
    public List<Transaction> findByAccountNum(Long accountNum){
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override 
    public List<Transaction> findByAccountNumAndType(Long accountNum, String type){
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override 
    public List<Transaction> findByAccountNumAndDateRange(
        Long accountNum, LocalDateTime start, LocalDateTime end){
            throw new UnsupportedOperationException("Not implemented yet");
        }
}
