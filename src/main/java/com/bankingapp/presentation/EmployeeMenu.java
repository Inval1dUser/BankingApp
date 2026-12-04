package com.bankingapp.presentation;

import com.bankingapp.model.Employee;
import com.bankingapp.model.Account;
import com.bankingapp.model.ActivityLog;
import com.bankingapp.model.AccountNote;
import com.bankingapp.service.AccountNoteService;
import com.bankingapp.service.AccountService;
import com.bankingapp.service.ActivityLogService;
import com.bankingapp.service.TransactionService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;

public class EmployeeMenu {
    private final Employee employee;
    private final InputHelper input;
    private final Printer printer;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final AccountNoteService noteService;
    private final ActivityLogService logService;

    public EmployeeMenu(Employee employee, InputHelper input, Printer printer,
                        AccountService accountService, TransactionService transactionService,
                        AccountNoteService noteService, ActivityLogService logService) {
        this.noteService = noteService;
        this.employee = employee;
        this.input = input;
        this.printer = printer;
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.logService = logService;
    }

    public void show() {
        while(true){
            try{
                System.out.println("\nLoading...");
                Thread.sleep(500);
            } catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
            Printer.clearScreen();
            System.out.println("===== Employee Menu =====");
            System.out.println("[1] Look up a customer's accounts");
            System.out.println("[2] View an account's transaction history");
            System.out.println("[3] Wire transfer for a customer");
            System.out.println("[4] Freeze an account");
            System.out.println("[5] Unfreeze an account");
            System.out.println("[6] Add a note to an account");
            System.out.println("[7] View notes on an account");
            System.out.println("[8] View activity log for a customer");
            System.out.println("[9] Search notes by tag");
            System.out.println("[0] Logout");
            String choice = input.readLine("> ");
            switch(choice){
                case "1" -> lookUpCustomer();
                case "2" -> viewAccountHistory();
                case "3" -> wireTransfer();
                case "4" -> freezeAccount();
                case "5" -> unfreezeAccount();
                case "6" -> addNotes();
                case "7" -> viewNotes();
                case "8" -> viewActivityLog();
                case "9" -> searchNotesByTag();
                case "0" -> {
                    System.out.println("Securely logged out of user: " + employee.getUsername());
                    input.pressEnterToContinue();
                    return;
                }
                default -> {
                    System.out.println("Invalid choice");
                    input.pressEnterToContinue();
                }
            }
        }

    }

    private void lookUpCustomer() {
        Long customerId = input.readLong("Customer ID: ");
        List<Account> accounts = accountService.getAllCustomerAccounts(customerId);
        printer.printAccounts(accounts);
        if (customerId != null){
            record(customerId, ActivityLogService.VIEW_ACCOUNTS, "Viewed customer's accounts");
        }
        input.pressEnterToContinue();
    }

    private void viewAccountHistory() {
        Account account = pickCustomerAccount();
        if (account == null) {
            System.out.println("Account not found.");
            input.pressEnterToContinue();
            return;
        }
        System.out.println("History for account " + account.getAccountNum()
                + " (" + account.getAccountType() + ", " + account.getStatus() + ")");
        printer.printTransactions(transactionService.getHistory(account.getAccountNum()));
        input.pressEnterToContinue();
    }

    private void wireTransfer() {
        System.out.println("Wire FROM:");
        Account from = pickCustomerAccount();
        if (from == null) {
            input.pressEnterToContinue();
            return;
        }
        Long toAccountNum = input.readLong("Wire TO (account number): ");
        BigDecimal amount = input.readAmount("Amount to wire: ");

        String text = input.readLine("Internal Note (required):  ");
        while (text.isEmpty()) {
            System.out.println("Note text is required.");
            text = input.readLine("Internal Note (required): ");
        }
        boolean isConfirm = transactionService.wireTransfer(
                from.getAccountNum(), toAccountNum, amount, employee.getEmployeeId());
        
        if (isConfirm) {
            Account updated = accountService.getAccount(from.getAccountNum());
            System.out.println("Wire successful. New balance on " + from.getAccountNum()
                    + ": $" + updated.getBalance());
            try {
                noteService.addNote(from.getAccountNum(), employee.getEmployeeId(), text, List.of("wire-transfer"));
            } catch (RuntimeException e) {
                System.out.println("Warning: the wire worked, but the note could not be saved.");
            }            
            record(from.getCustomerId(), ActivityLogService.WIRE_TRANSFER,
            "Wired $" + amount + " from account " + from.getAccountNum() + " to account " + toAccountNum);
        } else {
            System.out.println("Wire failed. Check the account numbers, amount, balance, and that both accounts are active.");
        }
        input.pressEnterToContinue();
    }

    private void freezeAccount() {
        Account account = pickCustomerAccount();
        if (account == null) {
            input.pressEnterToContinue();
            return;
        }
        String text = input.readLine("Reason for freeze (required):");
        while(text.isEmpty()){
            System.out.println("Note text is required.");
            text = input.readLine("Reason for freeze (required): ");
        }
        if (accountService.freezeAccount(account.getAccountNum())) {
            System.out.println("Account " + account.getAccountNum() + " is now FROZEN.");
            try {
                noteService.addNote(account.getAccountNum(), employee.getEmployeeId(),
                        text, List.of("account-frozen"));
            } catch (RuntimeException e) {
                System.out.println("Warning: freeze worked, but the note could not be saved.");
            }
            record(account.getCustomerId(), ActivityLogService.FREEZE_ACCOUNT,
                    "Froze account " + account.getAccountNum());
        } else{
            System.out.println("Could not freeze. Only ACTIVE accounts can be frozen.");
        }
        input.pressEnterToContinue();
    }
    
    private void unfreezeAccount() {
        Account account = pickCustomerAccount();
        if (account == null) {
            input.pressEnterToContinue();
            return;
        }
        String text = input.readLine("Reason for unfreeze (required): ");
        while(text.isEmpty()){
            System.out.println("Note text is required.");
            text = input.readLine("Reason for unfreeze (required): ");
        }
        if (accountService.unfreezeAccount(account.getAccountNum())) {
            System.out.println("Account " + account.getAccountNum() + " is now ACTIVE.");
            try{
                noteService.addNote(account.getAccountNum(), employee.getEmployeeId(),
                                    text, List.of("account-unfrozen"));
            } catch(RuntimeException e){
                System.out.println("Warning: unfreeze worked, but the note could not be saved.");
            }
            record(account.getCustomerId(), ActivityLogService.UNFREEZE_ACCOUNT,
            "Unfroze account " + account.getAccountNum());
        } else{
            System.out.println("Could not unfreeze. Only FROZEN accounts can be unfrozen.");
        }
        input.pressEnterToContinue();
    }

    private void addNotes(){
        Account account = pickCustomerAccount();
        if (account == null) {
            input.pressEnterToContinue();
            return;
        }
        String text = input.readLine("Note: ");
        if (text.isEmpty()) {
            System.out.println("Note text is required.");
            input.pressEnterToContinue();
            return;
        }
        System.out.println("Suggested tags: " + String.join(", ", AccountNoteService.SUGGESTED_TAGS));
        String tagLine = input.readLine("Tags (comma-separated, blank for \"general\"): ");
        List<String> tags = Arrays.asList(tagLine.split(","));

        try {
            noteService.addNote(account.getAccountNum(), employee.getEmployeeId(), text, tags);
            System.out.println("Note added to account " + account.getAccountNum() + ".");
            record(account.getCustomerId(), ActivityLogService.CREATE_NOTE,
            "Added a note to account " + account.getAccountNum());
        } catch (IllegalArgumentException e) {
            System.out.println("Could not add note: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Could not add note: database error.");
        }
        input.pressEnterToContinue();
    }

    private void viewNotes(){
        Account account = pickCustomerAccount();
        if (account == null) {
            input.pressEnterToContinue();
            return;
        }
        System.out.println("Notes for account " + account.getAccountNum() + ":");
        try {
            printer.printNotes(noteService.getNotes(account.getAccountNum()));
        } catch (RuntimeException e) {
            System.out.println("Could not load notes: database error.");
        }
        input.pressEnterToContinue();
    }

    private void viewActivityLog() {
        Long customerId = input.readLong("Customer ID: ");
        if (customerId == null) {
            System.out.println("Invalid customer ID.");
            input.pressEnterToContinue();
            return;
        }
    
        System.out.println("[1] All activity");
        System.out.println("[2] Filter by employee ID");
        System.out.println("[3] Filter by action type");
        System.out.println("[4] Filter by date range");
        String choice = input.readLine("> ");
    
        try {
            List<ActivityLog> logs = new ArrayList<>(logService.getLogsByCustomerId(customerId));
    
            if (choice.equals("2")) {
                Long employeeId = input.readLong("Employee ID: ");
                if (employeeId == null) {
                    System.out.println("Invalid employee ID.");
                    input.pressEnterToContinue();
                    return;
                }
                List<ActivityLog> filtered = new ArrayList<>();
                for (ActivityLog log : logs) {
                    if (employeeId.equals(log.getEmployeeId())) {
                        filtered.add(log);
                    }
                }
                logs = filtered;
            } else if (choice.equals("3")) {
                System.out.println("Actions: VIEW_ACCOUNTS, WIRE_TRANSFER, FREEZE_ACCOUNT, UNFREEZE_ACCOUNT, CREATE_NOTE");
                String action = input.readLine("Action type: ").trim().toUpperCase();
                List<ActivityLog> filtered = new ArrayList<>();
                for (ActivityLog log : logs) {
                    if (action.equals(log.getActionType())) {
                        filtered.add(log);
                    }
                }
                logs = filtered;
            } else if (choice.equals("4")) {
                LocalDate from = input.readDate("From (YYYY-MM-DD): ");
                LocalDate to = input.readDate("To (YYYY-MM-DD): ");
                if (from == null || to == null) {
                    System.out.println("Invalid date. Please use YYYY-MM-DD.");
                    input.pressEnterToContinue();
                    return;
                }
                List<ActivityLog> filtered = new ArrayList<>();
                for (ActivityLog log : logs) {
                    if (log.getTimestamp() == null) {
                        continue;
                    }
                    LocalDate day = log.getTimestamp().toLocalDate();
                    if (!day.isBefore(from) && !day.isAfter(to)) {
                        filtered.add(log);
                    }
                }
                logs = filtered;
            } else if (!choice.equals("1")) {
                System.out.println("Invalid choice.");
                input.pressEnterToContinue();
                return;
            }
    
            logs.sort(Comparator.comparing(ActivityLog::getTimestamp,
                    Comparator.nullsLast(Comparator.reverseOrder())));
            printer.printLogs(logs);
        } catch (RuntimeException e) {
            System.out.println("Could not load activity log: database error.");
        }
        input.pressEnterToContinue();
    }


    private void record(Long customerId, String action, String details) {
        try {
            logService.log(employee.getEmployeeId(), customerId, action, details);
        } catch (RuntimeException e) {
            System.out.println("Warning: the action worked, but it could not be saved to the activity log.");
        }
    }

    private void searchNotesByTag() {
        Account account = pickCustomerAccount();
        if (account == null) {
            input.pressEnterToContinue();
            return;
        }
    
        System.out.println("Suggested tags: " + String.join(", ", AccountNoteService.SUGGESTED_TAGS));
        String tag = input.readLine("Tag to search for: ");
    
        try {
            List<AccountNote> found = noteService.getNotesByTag(account.getAccountNum(), tag);
            System.out.println("Notes for account " + account.getAccountNum() + " tagged '" + tag + "':");
            printer.printNotes(found);   // prints "No notes found." if the list is empty
        } catch (RuntimeException e) {
            System.out.println("Could not search notes: database error.");
        }
        input.pressEnterToContinue();
    }

    private Account pickCustomerAccount(){
        Long customerId = input.readLong("Customer ID: ");
        List<Account> accounts = accountService.getAllCustomerAccounts(customerId);
        if(accounts.isEmpty()){
            System.out.println("No accounts found for that customer");
            return null;
        }
        System.out.println("Select an account:");
        for(int i = 0; i < accounts.size();i++){
            Account a = accounts.get(i);
            System.out.printf("%d. %d %s %s $%,.2f%n",
                i + 1, a.getAccountNum(), a.getAccountType(), a.getStatus(), a.getBalance());
        }
        Long choice = input.readLong("> ");
        if (choice == null || choice < 1 || choice > accounts.size()) {
            System.out.println("Invalid choice.");
            return null;
        }
        return accounts.get(choice.intValue() - 1);
    }
}
