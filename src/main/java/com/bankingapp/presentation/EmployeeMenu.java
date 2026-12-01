package com.bankingapp.presentation;

import com.bankingapp.model.Employee;
import com.bankingapp.service.AccountService;
import com.bankingapp.service.TransactionService;

public class EmployeeMenu {
    private final Employee employee;
    private final InputHelper input;
    private final Printer printer;
    private final AccountService accountService;
    private final TransactionService transactionService;

    public EmployeeMenu(Employee employee, InputHelper input, Printer printer,
                        AccountService accountService, TransactionService transactionService) {
        this.employee = employee;
        this.input = input;
        this.printer = printer;
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    public void show() {
        while(true){
            System.out.println("===== Employee Menu =====");
            System.out.println("1. Look up a customer's accounts");
            System.out.println("2. View an account's transaction history");
            System.out.println("3. Wire transfer for a customer");
            System.out.println("4. Freeze an account");
            System.out.println("5. Unfreeze an account");
            System.out.println("0. Logout");
            String choice = input.readLine("> ");
            switch(choice){
                case "1" -> lookUpCustomer();
                case "2" -> viewAccountHistory();
                case "3" -> wireTransfer();
                case "4" -> freezeAccount();
                case "5" -> unfreezeAccount();
                case "0" -> {
                    System.out.println("Logged out.");
                    return;
                }
                default -> System.out.println("Invalid choice");
            }
        }

    }

    private void lookUpCustomer() {
    }

    private void viewAccountHistory() {
    }

    private void wireTransfer() {
    }

    private void freezeAccount() {
    }

    private void unfreezeAccount() {
    }
}
