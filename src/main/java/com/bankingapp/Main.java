package com.bankingapp;

import com.bankingapp.model.Customer;
import com.bankingapp.model.Employee;
import com.bankingapp.model.Account;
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


import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import java.util.List;

import java.math.BigDecimal;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {

        //testCustomerDao();
        testEmployeeDao();
        testAccountDao();
        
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
}
