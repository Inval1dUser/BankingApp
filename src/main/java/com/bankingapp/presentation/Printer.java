package com.bankingapp.presentation;

import com.bankingapp.model.Account;
import com.bankingapp.model.Transaction;

import java.util.List;


public class Printer {

    // Prints accounts as a table: account number, type (CHECKING/SAVINGS),
    // status (ACTIVE/FROZEN/CLOSED), and balance.
    // Should print "No accounts found." if the list is empty.
    public void printAccounts(List<Account> accounts) {
    }

    // Prints transactions as a table: ID, date, type (DEPOSIT, WITHDRAWAL,
    // TRANSFER_IN, TRANSFER_OUT, WIRE), amount, resulting balance, and the
    // other account involved (plus the employee ID for wires).
    public void printTransactions(List<Transaction> transactions) {
    }
}
