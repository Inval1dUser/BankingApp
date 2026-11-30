package com.bankingapp;

import com.bankingapp.exception.TransactionNotFoundException;
import com.bankingapp.model.Customer;
import com.bankingapp.model.Employee;
import com.bankingapp.model.Account;
import com.bankingapp.model.Transaction;
import com.bankingapp.util.Postgres.ConnectionUtil;
import com.bankingapp.util.MongoDB.MongoConnectionUtil;
import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import org.bson.Document;

import com.bankingapp.dao.Customer.CustomerDao;
import com.bankingapp.dao.Customer.CustomerDaoImpl;
import com.bankingapp.dao.Employee.EmployeeDao;
import com.bankingapp.dao.Employee.EmployeeDaoImpl;
import com.bankingapp.dao.Account.AccountDao;
import com.bankingapp.dao.Account.AccountDaoImpl;
import com.bankingapp.dao.Transaction.TransactionDao;
import com.bankingapp.dao.Transaction.TransactionDaoImpl;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import java.util.List;

import java.math.BigDecimal;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {

        //testCustomerDao();
        //testEmployeeDao();
        //testAccountDao();
        testTransactionDao();

        try (Connection conn = ConnectionUtil.getConnection_prop()) {
            System.out.println("Connected to PostgresSQL");
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
        }

        try (MongoClient mongoClient = MongoConnectionUtil.getClient()) {
            // MongoClients.create() is lazy; ping forces a real round trip to the server.
            mongoClient.getDatabase("admin").runCommand(new Document("ping", 1));
            System.out.println("Connected to MongoDB");
        } catch (IOException | MongoException e) {
            System.out.println("MongoDB connection failed: " + e.getMessage());
        }
    }
/*     private static void testCustomerDao(){
                // Testing findById
                CustomerDao dao = new CustomerDaoImpl();
                Customer c = dao.findById(1L);
                if (c == null) {
                    System.out.println("Not found — did you run sample_data.sql?");
                } else {
                    System.out.println(c.getUsername());   // expect: alice
                    System.out.println(c.getFirstName());  // expect: Alice
                }
                
                //testing findbyusername
                Customer u = dao.findByUsername("alice");
                if(u != null){
                    System.out.println(u.getCustomerId());
                } else{
                    System.out.println("missing");
                }
        
                //testing customer creation
                //ssn needs to be different everytime if you want to create new customer
                //username needs to be diff too

                Customer neu = new Customer(
                    null, "Smith", "Dana",
                    LocalDate.of(1999, 1, 1),
                    "dana23", "hash_dana", "809-88-7777",
                    null
                );
                Customer saved = dao.create(neu);
                Customer check = dao.findByUsername("dana");
                if(saved != null){
                    System.out.println(check.getCustomerId());
                } else{
                    System.out.println("create failed");
                }
        
                //testing update
                c.setFirstName("Alicia");
                boolean ok = dao.update(c);
                System.out.println(ok);
        
                Customer again = dao.findById(c.getCustomerId());
                System.out.println(again.getFirstName());
        
    }
 */
    private static void testEmployeeDao(){
        EmployeeDao empDao = new EmployeeDaoImpl();
        Employee e = empDao.findById(1L);
        if(e!= null){
            System.out.println(e.getUsername());
        } else{
            System.out.println("missing");
        }
    }
    
    private static void testAccountDao(){
        AccountDao accountDao = new AccountDaoImpl();

        Account a = accountDao.findByAccountNum(1000000001L);
        System.out.println(a.getBalance());

        List<Account> list = accountDao.findByCustomerId(1L);
        System.out.println(list.size());

        boolean ok = accountDao.updateBalance(1000000001L, new BigDecimal("1600.00"));
        System.out.println(ok);
    }

    private static void testTransactionDao() {
        TransactionDao txDao = new TransactionDaoImpl();

        try {
            Transaction t = txDao.findById(1L);
            if (t == null) {
                throw new TransactionNotFoundException();
            }
            System.out.println(t.getTransactionType()); // expect: DEPOSIT
            System.out.println(t.getAmount());          // expect: 500.0
        } catch (TransactionNotFoundException e) {
            System.out.println(e.getMessage());
        }

        List<Transaction> history = txDao.findByAccountNum(1000000001L);
        System.out.println(history.size());

        List<Transaction> deposits = txDao.findByAccountNumAndType(1000000001L, "DEPOSIT");
        System.out.println(deposits.size());

        List<Transaction> ranged = txDao.findByAccountNumAndDateRange(
            1000000001L,
            LocalDateTime.of(2020, 1, 1, 0, 0),
            LocalDateTime.of(2030, 12, 31, 23, 59)
        );
        System.out.println(ranged.size());

        Transaction tr = new Transaction(
            null,
            null,
            "DEPOSIT",
            new BigDecimal("50.00"),
            new BigDecimal("1650.00"),
            1000000001L,
            "021000021",
            null,
            null,
            null
        );
        Transaction saved = txDao.create(tr);
        if (saved != null) {
            System.out.println("create ok");
            List<Transaction> after = txDao.findByAccountNum(1000000001L);
            System.out.println(after.size());
            System.out.println("create failed");
        }
    }
}
