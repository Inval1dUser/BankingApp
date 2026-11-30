package com.bankingapp.presentation;

import com.bankingapp.model.Account;
import com.bankingapp.model.Customer;
import com.bankingapp.service.AccountService;
import com.bankingapp.service.TransactionService;

import java.util.List;

public class CustomerMenu {
    private final Customer customer;
    private final InputHelper input;
    private final Printer printer;
    private final AccountService accountService;
    private final TransactionService transactionService;

    public CustomerMenu(Customer customer, InputHelper input, Printer printer,
                        AccountService accountService, TransactionService transactionService) {
        this.customer = customer;
        this.input = input;
        this.printer = printer;
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    public void show() {
        while(true){
            System.out.println("===== Customer Menu =====");
            System.out.println("1. View my accounts");
            System.out.println("2. Open a checking account");
            System.out.println("3. Open a savings account");
            System.out.println("4. Deposit");
            System.out.println("5. Withdraw");
            System.out.println("6. Transfer");
            System.out.println("7. Transaction history");
            System.out.println("8. Close an account");
            System.out.println("0. Logout");
            String choice = input.readLine("> ");
            switch(choice){
                case "1" -> viewAccounts();
                case "2" -> openAccount("CHECKING");
                case "3" -> openAccount("SAVINGS");
                case "4" -> deposit();
                case "5" -> withdraw();
                case "6" -> transfer();
                case "7" -> viewHistory();
                case "8" -> closeAccount();
                case "0" -> {
                    System.out.println("Logged out.");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }

    }

    private void viewAccounts() {
        List<Account> accounts = accountService.getAllCustomerAccounts(customer.getCustomerId());
        printer.printAccounts(accounts);
    }

    private void openAccount(String type) {
    }

    private void deposit() {
    }

    private void withdraw() {
    }

    private void transfer() {
    }

    private void viewHistory() {
    }

    private void closeAccount() {
    }
}
