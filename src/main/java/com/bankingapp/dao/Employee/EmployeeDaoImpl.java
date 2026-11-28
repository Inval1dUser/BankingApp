package com.bankingapp.dao.Employee;

import com.bankingapp.model.Employee;
import com.bankingapp.util.Postgres.ConnectionUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.LocalDate;


public class EmployeeDaoImpl implements EmployeeDao {
    
    @Override 
    public Employee findById(Long employeeId) {
        String query = "SELECT * FROM employees WHERE employee_id = ?";

        try(Connection conn = ConnectionUtil.getConnection_prop();
            PreparedStatement ps = conn.prepareStatement(query)){

                ps.setLong(1, employeeId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Employee(
                            rs.getObject("created_at", LocalDateTime.class),
                            rs.getString("password_hash"),
                            rs.getString("username"),
                            rs.getString("last_name"),
                            rs.getObject("date_of_birth", LocalDate.class),
                            rs.getLong("employee_id"),
                            rs.getString("first_name")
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
    public Employee findByUsername(String username) {
        String query = "SELECT * FROM employees WHERE username = ?";

        try(Connection conn = ConnectionUtil.getConnection_prop();
            PreparedStatement ps = conn.prepareStatement(query)){

                ps.setString(1, username);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Employee(
                            rs.getObject("created_at", LocalDateTime.class),
                            rs.getString("password_hash"),
                            rs.getString("username"),
                            rs.getString("last_name"),
                            rs.getObject("date_of_birth", LocalDate.class),
                            rs.getLong("employee_id"),
                            rs.getString("first_name")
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
    public Employee create(Employee employee) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
