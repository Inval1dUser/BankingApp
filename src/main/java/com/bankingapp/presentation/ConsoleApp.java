package com.bankingapp.presentation;

import com.bankingapp.dao.Account.AccountDaoImpl;
import com.bankingapp.dao.AccountNote.AccountNotesDaoImpl;
import com.bankingapp.dao.ActivityLogs.ActivityLogsDaoImpl;
import com.bankingapp.service.AccountNoteService;
import com.bankingapp.service.ActivityLogService;
import com.bankingapp.dao.Customer.CustomerDaoImpl;
import com.bankingapp.dao.Employee.EmployeeDaoImpl;
import com.bankingapp.dao.Transaction.TransactionDaoImpl;
import com.bankingapp.service.AccountService;
import com.bankingapp.service.CustomerService;
import com.bankingapp.service.EmployeeService;
import com.bankingapp.service.TransactionService;
import com.bankingapp.model.Customer;
import com.bankingapp.model.Employee;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
public class ConsoleApp {
    private final InputHelper input;
    private final Printer printer;
    private final CustomerService customerService;
    private final EmployeeService employeeService;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final AccountNoteService noteService;
    private final ActivityLogService logService;

    public ConsoleApp(InputHelper input, Printer printer,
                      CustomerService customerService, EmployeeService employeeService,
                      AccountService accountService, TransactionService transactionService,
                      AccountNoteService noteService, ActivityLogService logService) {
        this.input = input;
        this.printer = printer;
        this.customerService = customerService;
        this.employeeService = employeeService;
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.noteService = noteService;
        this.logService = logService;
    }

    public static void main(String[] args) {
        AccountDaoImpl accountDao = new AccountDaoImpl();
        TransactionDaoImpl transactionDao = new TransactionDaoImpl();

        AccountNotesDaoImpl noteDao;
        ActivityLogsDaoImpl logDao;
        try {
            noteDao = new AccountNotesDaoImpl();
            logDao = new ActivityLogsDaoImpl();
        } catch (IOException e) {
            System.out.println("Could not connect to the notes database: " + e.getMessage());
            return;
        }

        ConsoleApp app = new ConsoleApp(
            new InputHelper(),
            new Printer(),
            new CustomerService(new CustomerDaoImpl()),
            new EmployeeService(new EmployeeDaoImpl()),
            new AccountService(accountDao),
            new TransactionService(accountDao, transactionDao),
            new AccountNoteService(noteDao),
            new ActivityLogService(logDao)
        );
        try {
            app.run();
        } finally {
            noteDao.close();
            logDao.close();
        }
    }

    public void run() {
        while(true){
            Printer.clearScreen();
            System.out.println("===== Welcome to the Bank =====");
            System.out.println("[1] Customer login");
            System.out.println("[2] Register");
            System.out.println("[3] Employee login");
            System.out.println("[0] Exit");
            String choice = input.readLine("> ");
            switch(choice){
                case "1" -> customerLogin();
                case "2" -> register();
                case "3" -> employeeLogin();
                case "0" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> {
                    System.out.println("Invalid Choice.");
                    input.pressEnterToContinue();

                }
            }
        }
    }

    private void customerLogin() {
        String username = input.readLine("Username: ");
        String password = input.readLine("Password: ");
        Customer customer = customerService.login(username, password);
        if(customer == null){
            System.out.println("Invalid username or password.");
            input.pressEnterToContinue();
            return;
        }
        new CustomerMenu(customer, input, printer, accountService, transactionService, customerService).show();
    }

    private void register() {
        String username = input.readLine("Username: ");
        String password = input.readLine("Password: ");
        String firstName = input.readLine("First Name: ");
        String lastName = input.readLine("Last Name: ");
        LocalDate dob = input.readDate("Date of birth (YYYY-MM-DD): ");
        if(dob == null){
            System.out.println("Invalid date. Please use YYYY-MM-DD.");
            input.pressEnterToContinue();
            return;
        }
        String ssn = input.readLine("SSN (XXX-XX-XXXX): ");
        try {
            Customer customer = customerService.register(username, password, firstName, lastName, dob, ssn);
            System.out.println("Registration successful! You can now log in as " + customer.getUsername() + ".");
            input.pressEnterToContinue();
        } catch (IllegalArgumentException e) {
            System.out.println("Registration failed: " + e.getMessage());
            input.pressEnterToContinue();
        } catch (SQLException e) {
            System.out.println("Registration failed: database error.");
            input.pressEnterToContinue();
        }
    }

    private void employeeLogin() {
        String username = input.readLine("Username: ");
        String password = input.readLine("Password: ");

        Employee employee = employeeService.login(username, password);
        if(employee == null){
            System.out.println("Invalid username or passowrd.");
            input.pressEnterToContinue();
            return;
        }
        new EmployeeMenu(employee, input, printer, accountService, transactionService, noteService,logService).show();
    }
}
