package com.bankingapp;

import com.bankingapp.model.Customer;

import com.bankingapp.util.Postgres.ConnectionUtil;
import com.bankingapp.util.MongoDB.MongoConnectionUtil;
import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import org.bson.Document;

import com.bankingapp.dao.Customer.CustomerDao;
import com.bankingapp.dao.Customer.CustomerDaoImpl;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {

    CustomerDao dao = new CustomerDaoImpl();
    Customer c = dao.findById(1L);
    if (c == null) {
        System.out.println("Not found — did you run sample_data.sql?");
    } else {
        System.out.println(c.getUsername());   // expect: alice
        System.out.println(c.getFirstName());  // expect: Alice
    }
    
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
}
