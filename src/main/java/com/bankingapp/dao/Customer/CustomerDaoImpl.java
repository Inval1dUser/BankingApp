package com.bankingapp.dao.Customer;

import com.bankingapp.model.Customer;
import com.bankingapp.util.Postgres.ConnectionUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

public class CustomerDaoImpl implements CustomerDao {
    
    @Override
    public Customer findById(Long customerId){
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
    @Override
    public Customer create(Customer customer) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
    @Override
    public Customer findByUsername(String username) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
    @Override
    public boolean update(Customer customer) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
