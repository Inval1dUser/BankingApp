package com.bankingapp.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.bankingapp.dao.Account.AccountDao;
import com.bankingapp.model.Account;

public class AccountService {
    private final AccountDao accountDao;
    public static final String BANK_ROUTING_NUM = "021000021";
    public AccountService(AccountDao accountDao){
        this.accountDao = accountDao;
    }

    // US-05 and US-06 - Creates a new bank account (checking or saving)
    private Account openAccount(Long customerId, String type) {
        if (customerId == null || type == null) {
            return null;
        }
        // try a few random 10-digit numbers in case one is already taken
        for (int attempt = 0; attempt < 5; attempt++) {
            Long accountNum = ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L);
            if (accountDao.findByAccountNum(accountNum) == null) {
                Account account = new Account(
                    accountNum,
                    BANK_ROUTING_NUM,
                    customerId,
                    type,
                    "ACTIVE",
                    BigDecimal.ZERO,
                    null
                );
                return accountDao.create(account);
            }
        }
        return null;
    }

    public Account openChecking(Long customerId) throws NullPointerException {
        if (customerId == null) {
            throw new NullPointerException("Null paramaters are not accepted");
        }
        return openAccount(customerId,"CHECKING");
    }
    public Account openSaving(Long customerId) throws NullPointerException {
        if (customerId == null) {
            throw new NullPointerException("Null paramaters are not accepted");
        }
        return openAccount(customerId, "SAVINGS");
    }
    /* 
        US-07 and US-20 
        list accounts for customer. 
        can be used when customer wants to see there acc or 
        employee is trying to view customers accounts.
    */
    public List<Account> getAllCustomerAccounts(Long customerId){
        if(customerId == null){
            return List.of();
        }
        return accountDao.findByCustomerId(customerId);
    }

    // US-08 - view one account or balance
    public Account getAccount(Long accountNum){
        if(accountNum == null){
            return null;
        }
        return accountDao.findByAccountNum(accountNum);
    }
    
    // US-09 - close Account (balance has to be zero)
    public boolean closeAccount(Long accountNum) {
        if(accountNum == null) return false;

        Account account = accountDao.findByAccountNum(accountNum);
        if(account == null){
            return false;
        }
        // Account needs to be 0 in order to close the account
        if(account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            return false;
        }
        // If the account is already closed then dont close again
        if("CLOSED".equals(account.getStatus())){
            return false;
        }

        return accountDao.updateStatus(accountNum, "CLOSED");
    }

    // US-24 - freeze the account
    public boolean freezeAccount(Long accountNum) {
        Account account = accountDao.findByAccountNum(accountNum);
        if (account == null || !"ACTIVE".equals(account.getStatus())) {
            return false;
        }
        return accountDao.updateStatus(accountNum, "FROZEN");
    }

    // US-25 - changes account to active
    public boolean unfreezeAccount(Long accountNum) {
        Account account = accountDao.findByAccountNum(accountNum);
        if (account == null || !"FROZEN".equals(account.getStatus())) {
            return false;
        }
        return accountDao.updateStatus(accountNum, "ACTIVE");
    }
}
