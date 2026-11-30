package com.bankingapp.service;

import java.math.BigDecimal;
import java.util.List;

import com.bankingapp.dao.Account.AccountDao;
import com.bankingapp.model.Account;

public class AccountService {
    private final AccountDao accountDao;
    public static final String BANK_ROUTING_NUM = "021000021";
    public AccountService(AccountDao accountDao){
        this.accountDao = accountDao;
    }

    // US-05 and US-06 - Creates a new bank account (checking or saving)
    private Account openAccount(Long customerId, Long accountNum, String type){
        if(customerId == null || accountNum == null){
            return null;
        }

        //returns null if account already exists
        if(accountDao.findByAccountNum(accountNum) != null){
            return null;
        }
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
    public Account openChecking(Long customerId, Long accountNum, String type) {
        return openAccount(customerId, accountNum, "CHECKING");
    }
    public Account openSaving(Long customerId, Long accountNum, String type) {
        return openAccount(customerId, accountNum, "SAVINGS");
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
        Account account = accountDao.findByAccountNum(accountNum);
        if(account == null){
            return false;
        }
        // Account needs to be 0 in order to close the account
        if(account.getBalance().compareTo(BigDecimal.ZERO) != 0){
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
