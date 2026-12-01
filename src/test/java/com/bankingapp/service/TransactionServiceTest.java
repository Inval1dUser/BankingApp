package com.bankingapp.service;

import com.bankingapp.dao.Account.AccountDao;
import com.bankingapp.dao.Account.AccountDaoImpl;
import com.bankingapp.dao.Employee.EmployeeDaoImpl;
import com.bankingapp.dao.Transaction.TransactionDao;
import com.bankingapp.dao.Transaction.TransactionDaoImpl;
import com.bankingapp.model.Account;
import com.bankingapp.model.Employee;
import com.bankingapp.model.Transaction;
import com.bankingapp.util.Postgres.ConnectionUtil;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;


class TransactionServiceTest {

    private static Account acc1, acc2;
    private static AccountDao accountDao = new AccountDaoImpl();
    private static TransactionDao transactionDao = new TransactionDaoImpl();
    TransactionService service = new TransactionService(accountDao, transactionDao);

    private static Set<Long> idsFor(Long accountNum) {
        return transactionDao.findByAccountNum(accountNum).stream()
                .map(Transaction::getTransactionId)
                .collect(Collectors.toSet());
    }

    private static void deleteTransactionsAddedSince(Long accountNum, Set<Long> before) throws SQLException {
        Set<Long> added = idsFor(accountNum);
        added.removeAll(before);

        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM transactions WHERE transaction_id = ?")) {
            for (Long id : added) {
                ps.setLong(1, id);
                ps.executeUpdate();
            }
        }
    }

    @Test
    void deposit() {
        /** sudo code
         * take an existing account as an abject (acc1)
         * assertNotNull(acc1)
         *
         * get its current balance (bal1)
         * declare a set deposit amount (depAmount)
         * make a transaction obj (trans1)
         * run trans1 = deposit(acc1.getAccountNum(), depAmount)
         * get resulting balance (resultingBal)
         *
         * tests
         *  assertNotNull(trans1)
         *  assertEquals(resultingBal, bal1 + depAmount)
         *
         *  in finally block, reverse change to balance by
         **/
        AccountDao accountDao = new AccountDaoImpl();

        // sample accounts from sample_data.sql
        acc1 = accountDao.findByAccountNum(1000000001L);
        assertNotNull(acc1);

        BigDecimal bal1 = acc1.getBalance();
        assertNotNull(bal1);

        BigDecimal depAmount, resultingBal, expected;
        depAmount = new BigDecimal(500);
        expected = bal1.add(depAmount);
        Transaction trans1;

        try {
            trans1 = service.deposit(acc1.getAccountNum(), depAmount);
            resultingBal = accountDao.findByAccountNum(acc1.getAccountNum()).getBalance();

            //System.out.println("expected balance: " + expected + " resulting balance: " + resultingBal);

            assertNotNull(trans1);
            assertEquals(resultingBal, expected);
        } finally {
            accountDao.updateBalance(acc1.getAccountNum(), bal1);
            assertEquals(bal1, accountDao.findByAccountNum(acc1.getAccountNum()).getBalance());
        }
    }

    @Test
    void withdraw() {
        /** sudo code
         * get existing account object
         * get its current bal as variable (bal1)
         *
         * set a variable to a determined withraw amount (setAmount)
         * make a transaction object (trans1)
         * assertNotNull(trans1)
         *
         * trans1.withdraw(bal1.getAccountNum(), setAmount)
         * get the resulting balance (newBalance)
         *
         * assertEquals(newBalance, bal1.add(setAmount)
         */
        // sample accounts from sample_data.sql
        acc1 = accountDao.findByAccountNum(1000000001L);
        assertNotNull(acc1);

        BigDecimal bal1 = acc1.getBalance();
        assertNotNull(bal1);

        System.out.println("initial balance: " + bal1);

        BigDecimal setAmount, resultingBal, expected;
        setAmount = new BigDecimal(500);
        expected = bal1.subtract(setAmount);
        Transaction trans1;

        try {
            trans1 = service.withdraw(acc1.getAccountNum(), setAmount);
            resultingBal = accountDao.findByAccountNum(acc1.getAccountNum()).getBalance();

            //System.out.println("expected balance: " + expected + " \nresulting balance: "  + resultingBal);

            assertNotNull(trans1);
            assertEquals(resultingBal, expected);
        } finally {
            accountDao.updateBalance(acc1.getAccountNum(), bal1);
            assertEquals(bal1, accountDao.findByAccountNum(acc1.getAccountNum()).getBalance());
        }
    }

    @Test
    void transfer() throws SQLException {
        /** sudo code
         * take 2 existing accounts as objects (acc1, acc2)
         * assertNotNull(acc1)
         * assertNotNull(acc2)
         *
         * take their current existing balances (bal1, bal2)
         * assertNotNull(bal1)
         * assertNotNull(bal2)
         *
         * make TransferService object (transfer)
         * assertNotNull(transfer)
         * perform transfer between both accounts
         *
         * get resulting balance (newBal1, newBal2)
         */

        // sample accounts from sample_data.sql
        acc1 = accountDao.findByAccountNum(1000000001L);
        acc2 = accountDao.findByAccountNum(1000000002L);
        assertNotNull(acc1);
        assertNotNull(acc2);

        BigDecimal bal1 = acc1.getBalance();
        BigDecimal bal2 = acc2.getBalance();
        assertNotNull(bal1);
        assertNotNull(bal2);

        BigDecimal amount = new BigDecimal("100.00");
        Set<Long> before1 = idsFor(acc1.getAccountNum());
        Set<Long> before2 = idsFor(acc2.getAccountNum());

        try {
            assertTrue(service.transfer(acc1.getAccountNum(), acc2.getAccountNum(), amount));

            BigDecimal newBal1 = accountDao.findByAccountNum(acc1.getAccountNum()).getBalance();
            BigDecimal newBal2 = accountDao.findByAccountNum(acc2.getAccountNum()).getBalance();

            Set<Long> added1 = idsFor(acc1.getAccountNum());
            added1.removeAll(before1);
            Set<Long> added2 = idsFor(acc2.getAccountNum());
            added2.removeAll(before2);

            assertAll(
                    () -> assertEquals(0, bal1.subtract(amount).compareTo(newBal1), "sender balance was " + newBal1),
                    () -> assertEquals(0, bal2.add(amount).compareTo(newBal2), "receiver balance was " + newBal2),
                    // one history row for each side
                    () -> assertEquals(1, added1.size()),
                    () -> assertEquals(1, added2.size())
            );
        } finally {
            // put both balances back and remove the history rows this test added
            accountDao.updateBalance(acc1.getAccountNum(), bal1);
            accountDao.updateBalance(acc2.getAccountNum(), bal2);
            deleteTransactionsAddedSince(acc1.getAccountNum(), before1);
            deleteTransactionsAddedSince(acc2.getAccountNum(), before2);
        }
    }

    @Test
    void wireTransfer() throws SQLException {
        /** sudo code
         * take 2 existing accounts as objects (acc1, acc2)
         * assertNotNull(acc1)
         * assertNotNull(acc2)
         *
         * take 1 existing employee account as an object (empAcc)
         * get their employeeID (empID)
         *
         *
         * take their current existing balances (bal1, bal2)
         * assertNotNull(bal1)
         * assertNotNull(bal2)
         *
         * declare transferAmount
         *
         * make TransferService object (transfer)
         * assertNotNull(transfer)
         * get expected bal1_endingBalance = bal1.getBalance + bal2.getBalance
         * bal2_endingBalance = bal2.getBalance - transferAmount
         *
         * perform transfer between both accounts
         * wireTransfer(acc1.getAccountNum, acc2.getAccountNum, N
         *
         * get resulting balance (newBal1, newBal2)
         *
         **/
        // sample accounts from sample_data.sql
        acc1 = accountDao.findByAccountNum(1000000001L);
        acc2 = accountDao.findByAccountNum(1000000002L);
        assertNotNull(acc1);
        assertNotNull(acc2);

        Employee empAcc = new EmployeeDaoImpl().findById(1L);
        assertNotNull(empAcc);
        Long empID = empAcc.getEmployeeId();

        BigDecimal bal1 = acc1.getBalance();
        BigDecimal bal2 = acc2.getBalance();
        assertNotNull(bal1);
        assertNotNull(bal2);

        BigDecimal transferAmount = new BigDecimal("100.00");
        // money moves from acc1 to acc2
        BigDecimal bal1EndingBalance = bal1.subtract(transferAmount);
        BigDecimal bal2EndingBalance = bal2.add(transferAmount);

        Set<Long> before1 = idsFor(acc1.getAccountNum());
        Set<Long> before2 = idsFor(acc2.getAccountNum());

        try {
            // wireTransfer is on TransactionService
            assertTrue(service.wireTransfer(acc1.getAccountNum(), acc2.getAccountNum(), transferAmount, empID));

            BigDecimal newBal1 = accountDao.findByAccountNum(acc1.getAccountNum()).getBalance();
            BigDecimal newBal2 = accountDao.findByAccountNum(acc2.getAccountNum()).getBalance();

            Set<Long> added1 = idsFor(acc1.getAccountNum());
            added1.removeAll(before1);
            Set<Long> added2 = idsFor(acc2.getAccountNum());
            added2.removeAll(before2);

            assertAll(
                    () -> assertEquals(0, bal1EndingBalance.compareTo(newBal1), "sender balance was " + newBal1),
                    () -> assertEquals(0, bal2EndingBalance.compareTo(newBal2), "receiver balance was " + newBal2),
                    () -> assertEquals(1, added1.size()),
                    () -> assertEquals(1, added2.size())
            );

            Transaction wire = transactionDao.findById(added1.iterator().next());
            assertNotNull(wire);
            assertAll(
                    () -> assertEquals("WIRE", wire.getTransactionType()),
                    () -> assertEquals(empID, wire.getInitiatedByEmployeeId())
            );
        } finally {
            // put both balances back and remove the history rows this test added
            accountDao.updateBalance(acc1.getAccountNum(), bal1);
            accountDao.updateBalance(acc2.getAccountNum(), bal2);
            deleteTransactionsAddedSince(acc1.getAccountNum(), before1);
            deleteTransactionsAddedSince(acc2.getAccountNum(), before2);
        }
    }

}