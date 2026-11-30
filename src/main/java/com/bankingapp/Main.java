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
