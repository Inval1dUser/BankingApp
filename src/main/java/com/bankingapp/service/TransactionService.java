package com.bankingapp.service;

import com.bankingapp.dao.Account.AccountDao;
import com.bankingapp.dao.Transaction.TransactionDao;
import com.bankingapp.model.Account;
import com.bankingapp.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class TransactionService {
    private final AccountDao accountDao;
    private final TransactionDao transactionDao;

    // we need both daos here, accounts for the balances and transactions for the history
    public TransactionService(AccountDao accountDao, TransactionDao transactionDao) {
        this.accountDao = accountDao;
        this.transactionDao = transactionDao;
    }

    // makes sure the amount is actually there and bigger than 0
    private boolean isValidAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }
    // makes sure the account exists and isn't frozen or closed
    private boolean isActive(Account account) {
        return account != null && "ACTIVE".equals(account.getStatus());
    }

    // US-10 - deposit 
    public Transaction deposit(Long accountNum, BigDecimal amount) {
        // no account number or a bad amount means we stop right here
        if (accountNum == null || !isValidAmount(amount)) {
            return null;
        }
        Account account = accountDao.findByAccountNum(accountNum);
        // frozen and closed accounts won't take deposits
        if (!isActive(account)) {
            return null;
        }

        // add the money to whatever's already there and save it
        BigDecimal newBalance = account.getBalance().add(amount);
        if (!accountDao.updateBalance(accountNum, newBalance)) {
            return null;
        }
        // save the deposit so it shows up in the history
        // sender and receiver are the same account since the money just stays here
        return transactionDao.create(new Transaction(
            null, 
            LocalDateTime.now(), 
            "DEPOSIT",
             amount, 
            newBalance,
            accountNum, 
            account.getRoutingNum(),
            account.getRoutingNum(),
            accountNum,
            null
        ));
    }

    // US-11 and US-12 - withdraw
    public Transaction withdraw(Long accountNum, BigDecimal amount) {
        // no account number or a bad amount means we stop right here
        if (accountNum == null || !isValidAmount(amount)) {
            return null;
        }
        Account account = accountDao.findByAccountNum(accountNum);
        // can't pull money out of a frozen or closed account
        if (!isActive(account)) {
            return null;
        }
        // not enough money, so no overdrafts
        if (account.getBalance().compareTo(amount) < 0) {
            return null;
        }

        // take the money out and save the new balance
        BigDecimal newBalance = account.getBalance().subtract(amount);
        if (!accountDao.updateBalance(accountNum, newBalance)) {
            return null;
        }
        // save the withdrawal so it shows up in the history
        // there's no receiver since the money is leaving the bank
        return transactionDao.create(new Transaction(
            null, 
            LocalDateTime.now(), 
            "WITHDRAWAL", 
            amount, 
            newBalance,
            accountNum, 
            account.getRoutingNum(),
            null, 
            null,
            null
        ));
    }

    // US-13, US-14 and US-15 - customer transfer
    // no employee id here because the customer is doing it themselves
    public boolean transfer(Long fromAccountNum, Long toAccountNum, BigDecimal amount) {
        return moveMoney(fromAccountNum, toAccountNum, amount, "TRANSFER_OUT", null);
    }

    // US-22 - employee wire on a customer's behalf
    public boolean wireTransfer(Long fromAccountNum, Long toAccountNum,
                                BigDecimal amount, Long employeeId) {
        // only employees can do wires so we need their id
        if (employeeId == null) {
            return false;
        }
        // works just like a transfer but gets saved as WIRE with the employee's id
        return moveMoney(fromAccountNum, toAccountNum, amount, "WIRE", employeeId);
    }

    // US-16 and US-18 - gets the full history
    public List<Transaction> getHistory(Long accountNum) {
        // hand back an empty list instead of null so whoever calls this can still loop over it
        if (accountNum == null) {
            return List.of();
        }
        return transactionDao.findByAccountNum(accountNum);
    }

    // US-17 - filters by type
    public List<Transaction> getHistoryByType(Long accountNum, String type) {
        if (accountNum == null || type == null || type.isBlank()) {
            return List.of();
        }
        // types are saved in all caps, so this way " deposit " still finds DEPOSIT
        return transactionDao.findByAccountNumAndType(accountNum, type.trim().toUpperCase());
    }

    // US-17 - filter by date range
    public List<Transaction> getHistoryByDateRange(Long accountNum,
                                                   LocalDateTime start, LocalDateTime end) {
        // the start date can't come after the end date
        if (accountNum == null || start == null || end == null || start.isAfter(end)) {
            return List.of();
        }
        return transactionDao.findByAccountNumAndDateRange(accountNum, start, end);
    }

    // transfer and wire both use this, it pulls money from one account, adds it to the other,
    // and saves a history row for each side
    private boolean moveMoney(Long fromAccountNum, Long toAccountNum, BigDecimal amount,
                              String outType, Long employeeId) {
        // no account numbers or a bad amount means we stop right here
        if (fromAccountNum == null || toAccountNum == null || !isValidAmount(amount)) {
            return false;
        }
        // sending money to the same account doesn't make sense
        if (fromAccountNum.equals(toAccountNum)) {
            return false;
        }

        // both accounts need to exist and be active
        Account from = accountDao.findByAccountNum(fromAccountNum);
        Account to = accountDao.findByAccountNum(toAccountNum);
        if (!isActive(from) || !isActive(to)) {
            return false;
        }
        // the sender has to actually have enough money
        if (from.getBalance().compareTo(amount) < 0) {
            return false;
        }

        // figure out both new balances before we save anything
        BigDecimal fromNew = from.getBalance().subtract(amount);
        BigDecimal toNew = to.getBalance().add(amount);

        // take the money out of the sender first
        if (!accountDao.updateBalance(fromAccountNum, fromNew)) {
            return false;
        }
        // then give it to the receiver
        if (!accountDao.updateBalance(toAccountNum, toNew)) {
            // if that didn't work, give the sender their money back
            accountDao.updateBalance(fromAccountNum, from.getBalance());
            return false;
        }

        // using the same time for both rows so they match up in the history
        LocalDateTime now = LocalDateTime.now();
        // this is the sender's row, it's TRANSFER_OUT or WIRE and shows the sender's new balance
        transactionDao.create(new Transaction(
            null, 
            now, 
            outType, 
            amount, 
            fromNew,
            fromAccountNum, 
            from.getRoutingNum(),
            to.getRoutingNum(), 
            toAccountNum,
            employeeId
        ));
        // this is the receiver's row, it's TRANSFER_IN and shows the receiver's new balance
        transactionDao.create(new Transaction(
            null, 
            now, 
            "TRANSFER_IN", 
            amount, 
            toNew,
            fromAccountNum, 
            from.getRoutingNum(),
            to.getRoutingNum(), 
            toAccountNum,
            employeeId
        ));
        return true;
    }

}