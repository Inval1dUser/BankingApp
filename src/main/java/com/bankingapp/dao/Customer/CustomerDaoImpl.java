package com.bankingapp.dao.Customer;

import com.bankingapp.model.Customer;
import com.bankingapp.service.hashStringHandler;
import com.bankingapp.util.Postgres.ConnectionUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class CustomerDaoImpl implements CustomerDao {
    final hashStringHandler hashStringHandler = new hashStringHandler();
    
    // US-03, US-20 — load customer / employee lookup
    @Override
    public Customer findById(Long customerId) {
        String query = "SELECT * FROM customers WHERE customer_id = ?";

        try(Connection conn = ConnectionUtil.getConnection_prop();
            PreparedStatement ps = conn.prepareStatement(query)){

            ps.setLong(1, customerId);
            
            try(ResultSet rs = ps.executeQuery()){
                if (rs.next()) {
                    return new Customer(
                        rs.getLong("customer_id"),
                        rs.getString("last_name"),
                        rs.getString("first_name"),
                        rs.getObject("date_of_birth", LocalDate.class),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("ssn"),
                        rs.getObject("account_creation_date", LocalDate.class)
                    );
                }
            } 
            return null;
        } catch(SQLException e){
            e.printStackTrace();
        }
        return null;
    }
    // US-01 — register
    @Override
    public Customer create(Customer customer) throws SQLException {
        String query = """
                INSERT INTO customers(first_name, last_name, date_of_birth, username, password_hash, ssn) VALUES(?,?,?,?,?,?)
                RETURNING customer_id, account_creation_date
                """;
            try(Connection conn = ConnectionUtil.getConnection_prop();
                PreparedStatement ps = conn.prepareStatement(query)){
                    ps.setString(1, customer.getFirstName());
                    ps.setString(2, customer.getLastName());
                    ps.setObject(3, customer.getDateOfBirth());
                    ps.setString(4, customer.getUsername());
                    ps.setString(5, customer.getPasswordHash());
                    ps.setString(6, customer.getSsn());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            customer.setCustomerId(rs.getLong("customer_id"));
                            customer.setAccountCreationDate(rs.getObject("account_creation_date", LocalDate.class));
                        }
                    }

                } catch(SQLException e){
                    return null;
                }
                return customer;
    }
    // US-02 - login
    @Override
    public Customer findByUsername(String username) {
        String query = "SELECT * FROM customers WHERE username = ?";
        try(Connection conn = ConnectionUtil.getConnection_prop();
            PreparedStatement ps = conn.prepareStatement(query)){
                ps.setString(1, username);

                try(ResultSet rs = ps.executeQuery()){
                    if (rs.next()) {
                        return new Customer(
                            rs.getLong("customer_id"),
                            rs.getString("last_name"),
                            rs.getString("first_name"),
                            rs.getObject("date_of_birth", LocalDate.class),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getString("ssn"),
                            rs.getObject("account_creation_date", LocalDate.class)
                        );
                    }
                } 
                return null;
            } catch(SQLException e) {
                e.printStackTrace();
            }
            return null;
    }
    // US-03, US-04 - update profile / password
    @Override
    public boolean update(Customer customer) {
        String query = """
                UPDATE customers
                    SET first_name = ?,
                    last_name =?,
                    date_of_birth=?,
                    username=?,
                    password_hash=?,
                    ssn=?
                WHERE customer_id = ?
                """;
        try(Connection conn = ConnectionUtil.getConnection_prop();
            PreparedStatement ps = conn.prepareStatement(query)){
                ps.setString(1, customer.getFirstName());
                ps.setString(2, customer.getLastName());
                ps.setObject(3, customer.getDateOfBirth());
                ps.setString(4, customer.getUsername());
                ps.setString(5, customer.getPasswordHash());
                ps.setString(6, customer.getSsn());
                ps.setLong(7, customer.getCustomerId());

                int rows = ps.executeUpdate();
                return rows == 1;
            } catch(SQLException e) {
                e.printStackTrace();
                return false;
            }
    }
}
