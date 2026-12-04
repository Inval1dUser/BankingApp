package com.bankingapp.presentation;

import com.bankingapp.model.Account;
import com.bankingapp.model.Customer;
import com.bankingapp.model.Transaction;

import com.bankingapp.service.AccountService;
import com.bankingapp.service.CustomerService;
import com.bankingapp.service.TransactionService;

import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;


public class CustomerMenu {
    private final Customer customer;
    private final InputHelper input;
    private final Printer printer;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final CustomerService customerService;

    public CustomerMenu(Customer customer, InputHelper input, Printer printer,
                        AccountService accountService, TransactionService transactionService,
                        CustomerService customerService) {
        this.customer = customer;
        this.input = input;
        this.printer = printer;
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.customerService = customerService;
    }

    public void show() {
        while(true){
            try{
                System.out.println("\nLoading...");
                Thread.sleep(1000);
            } catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
            Printer.clearScreen();
            System.out.println("===== Customer Menu =====");
            System.out.println("[1] View my accounts");
            System.out.println("[2] Open a checking account");
            System.out.println("[3] Open a savings account");
            System.out.println("[4] Deposit");
            System.out.println("[5] Withdraw");
            System.out.println("[6] Transfer");
            System.out.println("[7] Transaction history");
            System.out.println("[8] Close an account");
            System.out.println("[9] Update my profile");
            System.out.println("[0] Logout");
            String choice = input.readLine("> ");
            switch(choice){
                case "1" -> {
                    viewAccounts(); 
                    input.pressEnterToContinue();
                    }
                case "2" -> {
                    openAccount("CHECKING");
                    input.pressEnterToContinue();
                }
                case "3" -> {
                    openAccount("SAVINGS");
                    input.pressEnterToContinue();
                }
                case "4" -> {
                    deposit();
                    input.pressEnterToContinue();
                }
                case "5" -> {
                    withdraw();
                    input.pressEnterToContinue();
                }
                case "6" -> {
                    transfer();
                    input.pressEnterToContinue();
                }
                case "7" -> {
                    viewHistory();
                    input.pressEnterToContinue();
                }
                case "8" -> {
                    closeAccount();
                    input.pressEnterToContinue();
                }
                case "9" -> updateProfile();
                case "0" -> {
                    System.out.println("Securely logged out of user: "+ customer.getUsername());
                    input.pressEnterToContinue();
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
        Account created;
        if (type.equals("CHECKING")) {
            created = accountService.openChecking(customer.getCustomerId());
        } else {
            created = accountService.openSaving(customer.getCustomerId());
        }
        if (created == null) {
            System.out.println("Could not open the account. Please try again.");
        } else {
            System.out.println(type + " account opened. Account number: " + created.getAccountNum());
        }
    }


    //US-03: As a customer, I want to update my profile information so that my account details remain accurate.
    private void updateProfile() {
        while (true) {
            System.out.println("===== Update Profile =====");
            System.out.println("[1] Change first name");
            System.out.println("[2] Change last name");
            System.out.println("[3] Change username");
            System.out.println("[4] Change password");
            System.out.println("[5] Change date of birth");
            System.out.println("[0] Back");
            String choice = input.readLine("> ");
            switch (choice) {
                case "1" -> changeFirstName();
                case "2" -> changeLastName();
                case "3" -> changeUsername();
                case "4" -> changePassword();
                case "5" -> changeDateOfBirth();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void changeFirstName() {
        String newFirstName = input.readLine("New first name [current: " + customer.getFirstName() + "]: ");
        try {
            if (customerService.changeFirstName(customer.getCustomerId(), newFirstName)) {
                customer.setFirstName(newFirstName.trim());
                System.out.println("First name updated.");
            } else {
                System.out.println("Could not change your first name. Please try again.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void changeLastName() {
        String newLastName = input.readLine("New last name [current: " + customer.getLastName() + "]: ");
        try {
            if (customerService.changeLastName(customer.getCustomerId(), newLastName)) {
                customer.setLastName(newLastName.trim());
                System.out.println("Last name updated.");
            } else {
                System.out.println("Could not change your last name. Please try again.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void changeUsername() {
        String newUsername = input.readLine("New username [current: " + customer.getUsername() + "]: ");
        try {
            if (customerService.changeUsername(customer.getCustomerId(), newUsername)) {
                customer.setUsername(newUsername.trim());
                System.out.println("Username changed. Use it the next time you log in.");
            } else {
                System.out.println("Could not change your username. Please try again.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void changePassword() {
        String current = input.readLine("Current password: ");
        String newPassword = input.readLine("New password: ");
        String confirm = input.readLine("Confirm new password: ");
        if (!newPassword.equals(confirm)) {
            System.out.println("The new passwords do not match.");
            return;
        }
        try {
            if (customerService.changePassword(customer.getCustomerId(), current, newPassword)) {
                System.out.println("Password changed.");
            } else {
                System.out.println("Could not change your password. Please try again.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void changeDateOfBirth() {
        String text = input.readLine("New date of birth, yyyy-mm-dd [current: " + customer.getDateOfBirth() + "]: ");
        LocalDate dateOfBirth;
        try {
            dateOfBirth = LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date. Use the format yyyy-mm-dd, for example 1998-02-14.");
            return;
        }
        try {
            if (customerService.updateDateOfBirth(customer.getCustomerId(), dateOfBirth)) {
                customer.setDateOfBirth(dateOfBirth);
                System.out.println("Date of birth updated.");
            } else {
                System.out.println("Could not update your date of birth. Please try again.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void deposit() {
        Account account = pickAccount();
        if(account == null){
            return;
        }
        BigDecimal amount = input.readAmount(("Amount to deposit: "));
        Transaction t = transactionService.deposit(account.getAccountNum(), amount);
        if(t==null){
            System.out.println("Deposit failed. The amount must be greater than 0 and the account must be active.");
        } else{
            System.out.println("Deposit successful. New Balance: $" + t.getResultingBalance());
        }
    }

    private void withdraw() {
        Account account = pickAccount();
        if(account == null){
            return;
        }
        BigDecimal amount = input.readAmount("Amount to withdraw: ");
        Transaction t = transactionService.withdraw(account.getAccountNum(), amount);
        if(t == null){
            System.out.println("Withdraw failed. Check the amount, your balance, and that the account is active.");
        } else{
            System.out.println("Withdrawal successful. New Balance: $" + t.getResultingBalance());
        }
    }

    private void transfer() {
        System.out.println("Transfer FROM:");
        Account from = pickAccount();
        if (from == null){
            return;
        }
        Long toAccountNum = input.readLong("Transfer TO (account number): ");
        BigDecimal amount = input.readAmount("Amount to transfer: ");
        boolean isOk = transactionService.transfer(from.getAccountNum(), toAccountNum, amount);
        if(isOk){
            Account updated = accountService.getAccount(from.getAccountNum());
            System.out.println("Transfer successful. New balance: $" + updated.getBalance());
        } else{
            System.out.println("Transfer failed. Check the account number, amount, and your balance.");
        }
    }

    //US-17 History Filters
    private void viewHistory() {
        Account account = pickAccount();
        if (account == null) {
            return;
        }
        Long accountNum = account.getAccountNum();
    
        System.out.println("[1] All transactions");
        System.out.println("[2] Filter by type");
        System.out.println("[3] Filter by date range");
        String choice = input.readLine("> ");
    
        if (choice.equals("2")) {
            System.out.println("Types: DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT, WIRE");
            String type = input.readLine("Type: ");
            printer.printTransactions(transactionService.getHistoryByType(accountNum, type));
        } else if (choice.equals("3")) {
            LocalDate from = input.readDate("From (YYYY-MM-DD): ");
            LocalDate to = input.readDate("To (YYYY-MM-DD): ");
            if (from == null || to == null) {
                System.out.println("Invalid date. Please use YYYY-MM-DD.");
            } else {
                printer.printTransactions(transactionService.getHistoryByDateRange(
                        accountNum, from.atStartOfDay(), to.atTime(LocalTime.MAX)));
            }
        } else if (choice.equals("1")) {
            printer.printTransactions(transactionService.getHistory(accountNum));
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private void closeAccount() {
        Account account = pickAccount();
        if(account == null){
            return;
        }
        if(accountService.closeAccount(account.getAccountNum())){
            System.out.println("Account " + account.getAccountNum() + " closed.");
        } else{
            System.out.println("Could not close the account. The balance must be $0.00 and the account can't already be closed.");
        }
    }

    private Account pickAccount(){
        List<Account> accounts = accountService.getAllCustomerAccounts(customer.getCustomerId());
        if(accounts.isEmpty()){
            System.out.println("You don't have any accounts.");
            return null;
        }
        System.out.println("Select an account:");
        for (int i = 0; i < accounts.size(); i++){
            Account a =accounts.get(i);
            System.out.printf("%d. %d  %s  $%,.2f%n",
            i + 1, a.getAccountNum(), a.getAccountType(), a.getBalance());
        }
        Long choice = input.readLong("> ");
        if(choice == null || choice < 1 || choice > accounts.size()){
            System.out.println("Invalid choice.");
            return null;
        }
        return accounts.get(choice.intValue()-1);
    }

}
