package com.bankingapp.dao.Account;

import com.bankingapp.model.Account;

import java.util.List;
import java.math.BigDecimal;

public class AccountDaoImpl implements AccountDao{
    
    @Override
    public Account create(Account account){
        throw new UnsupportedOperationException("Not implemented yet");

    }

    @Override
    public Account findByAccountNum(Long accountNum){
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public List<Account> findByCustomerId(Long customerId){
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override 
    public boolean updateBalance(Long accountNum, BigDecimal newBalance){
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public boolean updateStatus(Long accountNum, String status){
        throw new UnsupportedOperationException("Not implemented yet");
    }


}
