package com.bankingapp.dao.Account;

import com.bankingapp.model.Account;
import com.bankingapp.util.Postgres.ConnectionUtil;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class AccountDaoTest {
    private static SecureRandom secureRand = new SecureRandom();
    AccountDao accountDao = new AccountDaoImpl();

    private static Account getDefaultAccount() {
        return new Account(
                secureRand.nextLong(9_000_000_000L, 10_000_000_000L),        // accountNum (not generated in actual database, must be unique)
                String.valueOf(secureRand.nextInt(000000001, 999999999)),    // routingNum
                1L,                        // customerId (Alice in sample_data.sql)
                "CHECKING",                // accountType
                "ACTIVE",                  // status
                new BigDecimal("100.00"),  // balance
                null                       // closedAt
        );
    }

    private Set<Long> idsFor(Long customerId) {
        return accountDao.findByCustomerId(customerId).stream()
                .map(Account::getAccountNum)
                .collect(Collectors.toSet());
    }

    /// deletes only the customer's accounts that weren't there before the test
    private void deleteFromAccountsSince(Long customerId, Set<Long> before) throws SQLException {
        Set<Long> added = idsFor(customerId);
        added.removeAll(before);

        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM accounts WHERE account_num = ?")) {
            for (Long accountNum : added) {
                ps.setLong(1, accountNum);
                ps.executeUpdate();
            }
        }
    }

    @Test
    @Order(1)
    void create() throws SQLException {
        //init new default account e1
        Account e1 = getDefaultAccount(), e2;

        Set<Long> before = idsFor(e1.getCustomerId());

        try {
            //create default account as e2
            e2 = accountDao.create(e1);
            assertNotNull(e2);
            /** sudo code
             * tests to run
             * is e2 NotNull
             * is e1.accountNum = e2.accountNum
             * is e1.customerId = e2.customer_id
             *
             */
            assertAll(
                    () -> assertEquals(e1.getAccountNum(), e2.getAccountNum()),
                    () -> assertEquals(e1.getCustomerId(), e2.getCustomerId())
            );
        } finally {
            //safely remove even if assertion fails
            deleteFromAccountsSince(e1.getCustomerId(), before);
        }
    }

    @Test
    void findByAccountNum() throws SQLException {
        //create default e1
        Account e1 = getDefaultAccount(), e2, tmp;

        Set<Long> before = idsFor(e1.getCustomerId());

        //insert into db as e2,
        try {
            e2 = accountDao.create(e1);
            assertNotNull(e2);

            //tmp = findByAccountNum(e1)
            tmp = accountDao.findByAccountNum(e1.getAccountNum());
            /** sudo code
             * tests
             * is tmp NotNull
             * is e2.accountNum = e1.accountNum
             * is tmp.accountNum = e1.accountNum
             * is tmp.routingNum = e1.routingNum
             * is tmp.customerId = e1.customerId and e2.customerId
             */
            assertNotNull(tmp);

            assertAll(
                    () -> assertEquals(e1.getAccountNum(), e2.getAccountNum()),
                    () -> assertEquals(e1.getAccountNum(), tmp.getAccountNum()),
                    () -> assertEquals(e1.getRoutingNum(), tmp.getRoutingNum()),
                    () -> assertEquals(e1.getCustomerId(), tmp.getCustomerId()),
                    () -> assertEquals(e2.getCustomerId(), tmp.getCustomerId())
            );
        } finally {
            //safe delete
            deleteFromAccountsSince(e1.getCustomerId(), before);
        }
    }

    @Test
    void findByCustomerId() throws SQLException {
        /** sudo code
         * order
         * create default customer
         * insert into db as c1
         *
         * assertNotNull(c1)
         *
         * do tmp = findByCustomerId(c1)
         *
         * assertNotNull(tmp)
         *
         * tests:
         * tmp.customerId = c1.customerId and default.customerId
         * tmp.accountNum = c1.accountNum and c2.accountNum
         * tmp.routingNum = c1.routingNum and c1.routingNum
         * assertThrows(nullPointerException) for findByCustomerId with null input
         * assertThrows() for findByCustomerId with new customer object with out of bound accountNum and routingNum values
         */
        Account account = getDefaultAccount(), c1;
        Set<Long> before = idsFor(account.getCustomerId());

        try {
            c1 = accountDao.create(account);
            assertNotNull(c1);

            List<Account> tmp = accountDao.findByCustomerId(c1.getCustomerId());
            assertNotNull(tmp);

            // the customer has other accounts too, so pick out the new one
            Account found = tmp.stream()
                    .filter(a -> a.getAccountNum().equals(account.getAccountNum()))
                    .findFirst()
                    .orElse(null);

            assertNotNull(found);

            // an account with these values is rejected, and its unknown customer has no accounts.
            Account invalid = new Account(-1L, "9".repeat(21), -1L,
                    "CHECKING", "ACTIVE", BigDecimal.ZERO, null);

            assertAll(
                    () -> assertTrue(tmp.stream().allMatch(a -> a.getCustomerId().equals(account.getCustomerId()))),
                    () -> assertEquals(c1.getAccountNum(), found.getAccountNum()),
                    () -> assertEquals(c1.getRoutingNum(), found.getRoutingNum()),
                    () -> assertThrows(NullPointerException.class, () -> accountDao.findByCustomerId(null)),
                    () -> assertNull(accountDao.create(invalid)),
                    () -> assertTrue(accountDao.findByCustomerId(invalid.getCustomerId()).isEmpty())
            );
        } finally {
            //safe delete
            deleteFromAccountsSince(account.getCustomerId(), before);
        }
    }

    @Test
    void updateBalance() throws SQLException {
        Account account = getDefaultAccount();

        /** sudo code
         * create default account
         * get default account balance (bigdecimal bal = getbalance)
         * run boolean isUpdated = update balance (updatebalance, bal + BigDecimal(500))
         * check assertTrue(isUpdated)
         *
         * tests
         *  is getBalance = bal + 500
         *  check throws updateBalance SQLEXception
         *  check throws updateBalance with invalid input type
         */
        Set<Long> before = idsFor(account.getCustomerId());

        try {
            assertNotNull(accountDao.create(account));

            BigDecimal bal = account.getBalance();
            BigDecimal expected = bal.add(new BigDecimal("500"));
            boolean isUpdated = accountDao.updateBalance(account.getAccountNum(), expected);
            assertTrue(isUpdated);

            // updateBalance catches SQLException and returns false;
            // a negative balance breaks the CHECK constraint
            boolean negativeUpdated = accountDao.updateBalance(account.getAccountNum(), new BigDecimal("-1"));

            Account tmp = accountDao.findByAccountNum(account.getAccountNum());
            assertNotNull(tmp);

            assertAll(
                    // also confirms the rejected update left the balance alone
                    () -> assertEquals(0, expected.compareTo(tmp.getBalance()), "balance was " + tmp.getBalance()),
                    () -> assertFalse(negativeUpdated),
                    () -> assertThrows(NullPointerException.class, () -> accountDao.updateBalance(null, expected))
            );
        } finally {
            //safe delete
            deleteFromAccountsSince(account.getCustomerId(), before);
        }
    }

    @Test
    void updateStatus() throws SQLException, NullPointerException {
        Account account = getDefaultAccount();
        Set<Long> before = idsFor(account.getCustomerId());

        try {
            assertNotNull(accountDao.create(account));

            String status = account.getStatus();
            String expected = "FROZEN";
            boolean isUpdated = accountDao.updateStatus(account.getAccountNum(), expected);
            assertTrue(isUpdated);

            // updateBalance catches SQLException and returns false;
            // a negative balance breaks the CHECK constraint
            boolean negativeUpdated = accountDao.updateStatus(account.getAccountNum(), "FROZONE");

            Account tmp = accountDao.findByAccountNum(account.getAccountNum());
            assertNotNull(tmp);

            assertAll(
                    // also confirms the rejected update left the balance alone
                    () -> assertEquals(0, expected.compareTo(tmp.getStatus()), "status was " + tmp.getStatus()),
                    () -> assertFalse(negativeUpdated),
                    () -> assertThrows(NullPointerException.class, () -> accountDao.updateStatus(null, expected)),
                    () -> assertThrows(NullPointerException.class, () -> accountDao.updateStatus(tmp.getAccountNum(), null))
            );
        } finally {
            //safe delete
            deleteFromAccountsSince(account.getCustomerId(), before);
        }
    }
}