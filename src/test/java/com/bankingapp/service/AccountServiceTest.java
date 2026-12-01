package com.bankingapp.service;

import com.bankingapp.dao.Account.AccountDaoImpl;
import com.bankingapp.dao.Customer.CustomerDaoImpl;
import com.bankingapp.model.Account;
import com.bankingapp.model.Customer;
import com.bankingapp.util.Postgres.ConnectionUtil;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {

    private static final AccountDaoImpl accountDao = new AccountDaoImpl();
    private static final AccountService service = new AccountService(accountDao);
    private static final CustomerDaoImpl customerDao = new CustomerDaoImpl();

    private Set<Long> accountNumsFor(Long customerId) {
        Set<Long> nums = new HashSet<>();
        for (Account a : service.getAllCustomerAccounts(customerId)) {
            nums.add(a.getAccountNum());
        }
        return nums;
    }

    /// deletes only accounts that weren't there before the test
    private void deleteAccountsAddedSince(Long customerId, Set<Long> before) throws SQLException {
        Set<Long> added = accountNumsFor(customerId);
        added.removeAll(before);

        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM accounts WHERE account_num = ?")) {
            for (Long num : added) {
                ps.setLong(1, num);
                ps.executeUpdate();
            }
        }
    }

    /// inserts an already FROZEN account directly, so freeze tests don't depend on freezeAccount
    private Account openFrozen(Long customerId, String type) {
        Long accountNum;
        do {
            accountNum = ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L);
        } while (accountDao.findByAccountNum(accountNum) != null);

        return accountDao.create(new Account(accountNum, AccountService.BANK_ROUTING_NUM,
                customerId, type, "FROZEN", BigDecimal.ZERO, null));
    }

    @Test
    @Order(3)
    void openChecking() throws SQLException {
        /** Sudo-Code - refactored some of these tests to other tests
         * create a customer object of an existing customer in the database (customerObj)
         * confirm the costumer is in the database with
         * assertNotNull(getByCustomerID)
         * assertNotNUll(customerObj)
         * tests
         *
         * try {
         * Account checking = openChecking(customerObj.id)
         *
         * assertNotNull(checking)
         *
         * assertTrue(getAllCustomerAccounts contains checking)
         *
         * assertTrue(closeAccount(checking.accountNum))
         *
         * check that the account is CLOSED (closing only changes the status)
         *
         * finally {
         *  safe delete from database
         *  }
         */
        // existing customer from sample_data.sql
        Customer customerObj = customerDao.findByUsername("alice");
        assertNotNull(customerObj);
        assertNotNull(customerDao.findById(customerObj.getCustomerId()));

        Long customerId = customerObj.getCustomerId();
        Set<Long> before = accountNumsFor(customerId);

        try {
            Account checking = service.openChecking(customerId);
            assertNotNull(checking);

            List<Account> accounts = service.getAllCustomerAccounts(customerId);
            Account stored = service.getAccount(checking.getAccountNum());

            assertAll(
                    () -> assertTrue(accounts.stream().anyMatch(a -> a.getAccountNum().equals(checking.getAccountNum()))),
                    () -> assertEquals("CHECKING", stored.getAccountType()),
                    () -> assertEquals(customerId, stored.getCustomerId()),
                    () -> assertEquals(AccountService.BANK_ROUTING_NUM, stored.getRoutingNum()),
                    () -> assertEquals("ACTIVE", stored.getStatus()),
                    () -> assertEquals(0, BigDecimal.ZERO.compareTo(stored.getBalance())),
                    () -> assertThrows(NullPointerException.class, () -> service.openChecking(null))
            );

            // closing only sets the status to CLOSED; the row stays in the database
            assertTrue(service.closeAccount(checking.getAccountNum()));

            assertAll(
                    () -> assertEquals("CLOSED", service.getAccount(checking.getAccountNum()).getStatus()),
                    () -> assertFalse(service.closeAccount(checking.getAccountNum())) // already closed
            );
        } finally {
            deleteAccountsAddedSince(customerId, before);
        }
    }

    @Test
    @Order(2)
    void openSaving() throws SQLException {
        // existing customer from sample_data.sql
        Customer customerObj = customerDao.findByUsername("alice");
        assertNotNull(customerObj);
        assertNotNull(customerDao.findById(customerObj.getCustomerId()));

        Long customerId = customerObj.getCustomerId();
        Set<Long> before = accountNumsFor(customerId);

        try {
            Account saving = service.openSaving(customerId);
            assertNotNull(saving);

            List<Account> accounts = service.getAllCustomerAccounts(customerId);
            Account stored = service.getAccount(saving.getAccountNum());

            assertAll(
                    () -> assertTrue(accounts.stream().anyMatch(a -> a.getAccountNum().equals(saving.getAccountNum()))),
                    () -> assertEquals("SAVINGS", stored.getAccountType()),
                    () -> assertEquals(customerId, stored.getCustomerId()),
                    () -> assertEquals(AccountService.BANK_ROUTING_NUM, stored.getRoutingNum()),
                    () -> assertEquals("ACTIVE", stored.getStatus()),
                    () -> assertEquals(0, BigDecimal.ZERO.compareTo(stored.getBalance())),
                    () -> assertThrows(NullPointerException.class, () -> service.openSaving(null))
            );

            // closing only sets the status to CLOSED; the row stays in the database
            assertTrue(service.closeAccount(saving.getAccountNum()));

            assertAll(
                    () -> assertEquals("CLOSED", service.getAccount(saving.getAccountNum()).getStatus()),
                    () -> assertFalse(service.closeAccount(saving.getAccountNum())) // already closed
            );
        } finally {
            deleteAccountsAddedSince(customerId, before);
        }
    }

    @Test
    @Order(1)
    void closeAccount() throws SQLException {
        // existing customer from sample_data.sql
        Customer customerObj = customerDao.findByUsername("alice");
        assertNotNull(customerObj);

        Long customerId = customerObj.getCustomerId();
        Set<Long> before = accountNumsFor(customerId);

        try {
            Account checking = service.openChecking(customerId);
            Account saving = service.openSaving(customerId);
            assertNotNull(checking);
            assertNotNull(saving);


            // a new account has a zero balance, so it can be closed
            assertTrue(service.closeAccount(checking.getAccountNum()));
            assertTrue(service.closeAccount(saving.getAccountNum()));
            assertAll(
                    () -> assertEquals("CLOSED", service.getAccount(checking.getAccountNum()).getStatus()),
                    () -> assertEquals("CLOSED", service.getAccount(saving.getAccountNum()).getStatus()),
                    () -> assertFalse(service.closeAccount(checking.getAccountNum())), // already closed
                    () -> assertFalse(service.closeAccount(saving.getAccountNum())),
                    () -> assertFalse(service.closeAccount(0L)),                        // no such account
                    // null account number
                    () -> assertFalse(service.closeAccount(null))
            );
        } finally {
            deleteAccountsAddedSince(customerId, before);
        }
    }

    @Test
    @Order(4)
    void freezeAccount() throws SQLException {
        /** sudo-code
         * open generic checkingAccount (checking)
         * open generic savingAccount (saving)
         * open frozen checking and savings (frozenChecking/saving)
         * assertNotNull(checking)
         * asertNotNull(saving)
         *
         * run freezeAccount on both
         * assertTrue(freezeAccount(saving))
         * assertTrue(freezeAccount(checking))
         * assertFalse(freezeAccount(checking))
         * assertFalse(freezeAccount(saving))
         * assertFalse(freezeAccount(null))
         * assertFalse(freezeAccount(frozenChecking))
         * assertFalse(freezeAccount(frozenSavings))
         *
         * safe delete accounts
         */
        //
        Customer customerObj = customerDao.findByUsername("alice");
        assertNotNull(customerObj);

        Long customerId = customerObj.getCustomerId();
        Set<Long> before = accountNumsFor(customerId);

        try {
            Account checking = service.openChecking(customerId);
            Account saving = service.openSaving(customerId);
            Account frozenChecking = openFrozen(customerId, "CHECKING");
            Account frozenSaving = openFrozen(customerId, "SAVINGS");

            assertNotNull(checking);
            assertNotNull(saving);
            assertNotNull(frozenChecking);
            assertNotNull(frozenSaving);

            assertTrue(service.freezeAccount(saving.getAccountNum()));
            assertTrue(service.freezeAccount(checking.getAccountNum()));

            assertAll(
                    () -> assertEquals("FROZEN", service.getAccount(checking.getAccountNum()).getStatus()),
                    () -> assertEquals("FROZEN", service.getAccount(saving.getAccountNum()).getStatus()),
                    // already frozen
                    () -> assertFalse(service.freezeAccount(checking.getAccountNum())),
                    () -> assertFalse(service.freezeAccount(saving.getAccountNum())),
                    () -> assertFalse(service.freezeAccount(frozenChecking.getAccountNum())),
                    () -> assertFalse(service.freezeAccount(frozenSaving.getAccountNum())),
                    // no such account
                    () -> assertFalse(service.freezeAccount(0L)),
                    // null account number
                    () -> assertThrows(NullPointerException.class, () -> service.freezeAccount(null)),
                    // status is unchanged by the failed attempts
                    () -> assertEquals("FROZEN", service.getAccount(frozenChecking.getAccountNum()).getStatus())
            );
        } finally {
            deleteAccountsAddedSince(customerId, before);
        }
    }

    @Test
    @Order(5)
    void unfreezeAccount() throws SQLException {
        /** sudo-code
         * open generic unfrozen checkingAccount (checking)
         * open frozen savings (frozenSaving)
         * assertNotNull(checking)
         * asertNotNull(frozenSaving)
         *
         * run unfreezeAccount on both
         * assertTrue(unfreezeAccount(frozenSaving))
         * assertFalse(unfreezeAccount(checking))
         * assertFalse(unfreezeAccount(checking))
         * assertFalse(unfreezeAccount(frozenSaving))
         * assertThrows(nullPointerException, freezeAccount(null))
         *
         * safe delete accounts
         */
        // existing customer from sample_data.sql
        Customer customerObj = customerDao.findByUsername("alice");
        assertNotNull(customerObj);

        Long customerId = customerObj.getCustomerId();
        Set<Long> before = accountNumsFor(customerId);

        try {
            Account checking = service.openChecking(customerId);
            Account frozenSaving = openFrozen(customerId, "SAVINGS");

            assertNotNull(checking);
            assertNotNull(frozenSaving);

            assertTrue(service.unfreezeAccount(frozenSaving.getAccountNum()));

            assertAll(
                    () -> assertEquals("ACTIVE", service.getAccount(frozenSaving.getAccountNum()).getStatus()),
                    // already active
                    () -> assertFalse(service.unfreezeAccount(checking.getAccountNum())),
                    () -> assertFalse(service.unfreezeAccount(checking.getAccountNum())),
                    () -> assertFalse(service.unfreezeAccount(frozenSaving.getAccountNum())),
                    // no such account
                    () -> assertFalse(service.unfreezeAccount(0L)),
                    // null account number
                    () -> assertThrows(NullPointerException.class, () -> service.unfreezeAccount(null)),
                    // status is unchanged by the failed attempts
                    () -> assertEquals("ACTIVE", service.getAccount(checking.getAccountNum()).getStatus())
            );
        } finally {
            deleteAccountsAddedSince(customerId, before);
        }
    }
}