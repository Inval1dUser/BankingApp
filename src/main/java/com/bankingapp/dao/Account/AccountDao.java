package com.bankingapp.dao.Account;

import com.bankingapp.model.Account;

import java.sql.SQLException;
import java.util.List;
import java.math.BigDecimal;

public interface AccountDao {
    Account create(Account account);
    Account findByAccountNum(Long accountNum);
    List<Account> findByCustomerId(Long customerId);
    boolean updateBalance(Long accountNum, BigDecimal newBalance);
    boolean updateStatus(Long accountNum, String status) throws NullPointerException; // ACTIVE / FROZEN / CLOSED
}
