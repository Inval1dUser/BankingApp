package com.bankingapp.dao.Employee;

import com.bankingapp.model.Employee;
import com.bankingapp.util.Postgres.ConnectionUtil;

import javax.swing.plaf.basic.BasicInternalFrameTitlePane;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class EmployeeDaoImpl implements EmployeeDao {
    
    // US-22, US-40 - wire / activity log author lookup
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

    // US-19 - employee login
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
    public List<Long> listByLastName(String lastName) {
        String query = "SELECT employee_id FROM employees WHERE last_name = ? ORDER BY employee_id";
        List<Long> ids = new ArrayList<>();

        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, lastName);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getLong("employee_id"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ids;
    }


    // create employee accounts
    @Override
    public Employee create(Employee employee) {
        String query = """
            INSERT INTO employees
              (first_name, last_name, date_of_birth, username, password_hash)
            VALUES (?, ?, ?, ?, ?)
            RETURNING employee_id, created_at
            """;
        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, employee.getFirstName());
            ps.setString(2, employee.getLastName());
            ps.setObject(3, employee.getDateOfBirth());
            ps.setString(4, employee.getUsername());
            ps.setString(5, employee.getPasswordHash());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    employee.setEmployeeId(rs.getLong("employee_id"));
                    employee.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
        return employee;
    }
}
