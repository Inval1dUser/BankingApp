package com.bankingapp.presentation;

import com.bankingapp.dao.Account.AccountDaoImpl;
import com.bankingapp.dao.Customer.CustomerDaoImpl;
import com.bankingapp.dao.Employee.EmployeeDaoImpl;
import com.bankingapp.dao.Transaction.TransactionDaoImpl;
import com.bankingapp.service.AccountService;
import com.bankingapp.service.CustomerService;
import com.bankingapp.service.EmployeeService;
import com.bankingapp.service.TransactionService;
import com.bankingapp.model.Customer;

public class ConsoleApp {
    private final InputHelper input;
    private final Printer printer;
    private final CustomerService customerService;
    private final EmployeeService employeeService;
    private final AccountService accountService;
    private final TransactionService transactionService;

    public ConsoleApp(InputHelper input, Printer printer,
                      CustomerService customerService, EmployeeService employeeService,
                      AccountService accountService, TransactionService transactionService) {
        this.input = input;
        this.printer = printer;
        this.customerService = customerService;
        this.employeeService = employeeService;
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    public static void main(String[] args) {
        AccountDaoImpl accountDao = new AccountDaoImpl();
        TransactionDaoImpl transactionDao = new TransactionDaoImpl();

        ConsoleApp app = new ConsoleApp(
            new InputHelper(),
            new Printer(),
            new CustomerService(new CustomerDaoImpl()),
            new EmployeeService(new EmployeeDaoImpl()),
            new AccountService(accountDao),
            new TransactionService(accountDao, transactionDao)
        );
        app.run();
    }

    public void run() {
        while(true){
            System.out.println("===== Welcome to the Bank =====");
            System.out.println("1. Customer login");
            System.out.println("2. Register");
            System.out.println("3. Employee login");
            System.out.println("0. Exit");

            String choice = input.readLine("> ");
            switch(choice){
                case "1" -> customerLogin();
                case "2" -> register();
                case "3" -> employeeLogin();
                case "0" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid Choice.");
            }
        }
    }

    private void customerLogin() {
        String username = input.readLine("Username: ");
        String password = input.readLine("Password: ");
        Customer customer = customerService.login(username, password);
        if(customer == null){
            System.out.println("Invalid username or password.");
            return;
        }
        new CustomerMenu(customer, input, printer, accountService, transactionService).show();
    }

    private void register() {
        
    }

    private void employeeLogin() {
    }
}
