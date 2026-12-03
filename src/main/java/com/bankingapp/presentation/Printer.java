package com.bankingapp.presentation;

import com.bankingapp.model.Account;
import com.bankingapp.model.AccountNote;
import com.bankingapp.model.Transaction;
import com.bankingapp.model.ActivityLog;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class Printer {

    // Prints accounts as a table: account number, type (CHECKING/SAVINGS),
    // status (ACTIVE/FROZEN/CLOSED), and balance.
    // Should print "No accounts found." if the list is empty.
    public void printAccounts(List<Account> accounts) {
        if (accounts == null || accounts.isEmpty()){
            System.out.println("No accounts found.");
            return;
        }
    System.out.printf("%-16s| %-14s| %-10s| %10s%n", "Account Number", "Account Type", "Status", "Balance");
    System.out.println("-----------------------------------------------------------");
    for (Account a : accounts) {
        String balance = String.format("$%,.2f", a.getBalance());
        System.out.printf("%-16d| %-14s| %-10s| %10s%n",
                a.getAccountNum(), a.getAccountType(), a.getStatus(), balance);
    }
    }

    // Prints transactions as a table: ID, date, type (DEPOSIT, WITHDRAWAL,
    // TRANSFER_IN, TRANSFER_OUT, WIRE), amount, resulting balance, and the
    // other account involved (plus the employee ID for wires).
    public void printTransactions(List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        System.out.printf("%-6s| %-17s| %-13s| %12s| %14s| %-14s%n",
                "ID", "Date", "Type", "Amount", "Balance After", "Other Account");
        System.out.println("-------------------------------------------------------------------------------------");
        for (Transaction t : transactions) {
            String amount = String.format("$%,.2f", t.getAmount());
            String balance = String.format("$%,.2f", t.getResultingBalance());
            String other = switch (t.getTransactionType()) {
                case "TRANSFER_OUT", "WIRE" -> "To " + t.getReceiverAccountNum();
                case "TRANSFER_IN" -> "From " + t.getSenderAccountNum();
                default -> "-";
            };
            System.out.printf("%-6d| %-17s| %-13s| %12s| %14s| %-14s%n",
                    t.getTransactionId(), t.getTransactionDate().toLocalDate(),
                    t.getTransactionType(), amount, balance, other);
        }

    }

    // Prints account notes newest first: timestamp, authoring employee, tags, and text.
    // Should print "No notes found." if the list is empty.
    public void printNotes(List<AccountNote> notes) {
        if (notes == null || notes.isEmpty()) {
            System.out.println("No notes found.");
            return;
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (AccountNote n : notes) {
            String when = n.getTimestamp() == null ? "unknown time" : n.getTimestamp().format(fmt);
            System.out.println("[" + when + "] Employee #" + n.getEmployeeId()
                    + "  Tags: " + String.join(", ", n.getTags() == null ? List.of() : n.getTags()));
            System.out.println("    " + n.getNote());
        }
    }

    public void printLogs(List<ActivityLog> logs){
        if (logs == null || logs.isEmpty()) {
            System.out.println("No activity found.");
            return;
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (ActivityLog log : logs) {
            String when = log.getTimestamp() == null ? "unknown time" : log.getTimestamp().format(fmt);
            System.out.printf("[%s] Employee #%d  %-5s %s%n",
                    when, log.getEmployeeId(), log.getActionType(),
                    log.getDetails() == null ? "" : log.getDetails());
        }
    }

    public static void clearScreen(){
        System.out.println("\033[H\033[2J");
        System.out.flush();
    }
}
