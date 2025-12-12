package com.employee.dao;

import com.employee.db.ConnectionManager;
import com.employee.model.Employee;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public void add(Employee emp, String username) throws SQLException {
        String q = "INSERT INTO employees(name,age,salary,department_id) VALUES(?,?,?,?)";
        Connection c = null;
        try {
            c = ConnectionManager.getConnection();
            try (PreparedStatement ps = c.prepareStatement(q)) {
                ps.setString(1, emp.getName());
                ps.setInt(2, emp.getAge());
                ps.setDouble(3, emp.getSalary());
                if (emp.getDepartmentId()==null) ps.setNull(4, Types.INTEGER);
                else ps.setInt(4, emp.getDepartmentId());
                ps.executeUpdate();
            }
            // audit
            audit(username, "Added employee: " + emp.getName(), c);
        } finally { ConnectionManager.releaseConnection(c); }
    }

    public List<Employee> listAll(int page, int pageSize) throws SQLException {
        String q = "SELECT * FROM employees ORDER BY id LIMIT ? OFFSET ?";
        List<Employee> out = new ArrayList<>();
        Connection c = null;
        try {
            c = ConnectionManager.getConnection();
            try (PreparedStatement ps = c.prepareStatement(q)) {
                ps.setInt(1, pageSize);
                ps.setInt(2, (page-1)*pageSize);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Employee e = new Employee();
                        e.setId(rs.getInt("id"));
                        e.setName(rs.getString("name"));
                        e.setAge(rs.getInt("age"));
                        e.setSalary(rs.getDouble("salary"));
                        int did = rs.getInt("department_id");
                        if (rs.wasNull()) e.setDepartmentId(null); else e.setDepartmentId(did);
                        e.setCreatedAt(rs.getTimestamp("created_at"));
                        out.add(e);
                    }
                }
            }
        } finally { ConnectionManager.releaseConnection(c); }
        return out;
    }

    public Employee findById(int id) throws SQLException {
        String q = "SELECT * FROM employees WHERE id=?";
        Connection c = null;
        try {
            c = ConnectionManager.getConnection();
            try (PreparedStatement ps = c.prepareStatement(q)) {
                ps.setInt(1,id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Employee e = new Employee();
                        e.setId(rs.getInt("id"));
                        e.setName(rs.getString("name"));
                        e.setAge(rs.getInt("age"));
                        e.setSalary(rs.getDouble("salary"));
                        int did = rs.getInt("department_id");
                        if (rs.wasNull()) e.setDepartmentId(null); else e.setDepartmentId(did);
                        e.setCreatedAt(rs.getTimestamp("created_at"));
                        return e;
                    }
                }
            }
        } finally { ConnectionManager.releaseConnection(c); }
        return null;
    }

    public void updateSalary(int id, double newSalary, String username) throws SQLException {
        String q = "UPDATE employees SET salary=? WHERE id=?";
        Connection c = null;
        try {
            c = ConnectionManager.getConnection();
            try (PreparedStatement ps = c.prepareStatement(q)) {
                ps.setDouble(1,newSalary);
                ps.setInt(2,id);
                ps.executeUpdate();
            }
            audit(username, "Updated salary for id="+id+" to "+newSalary, c);
        } finally { ConnectionManager.releaseConnection(c); }
    }

    public void delete(int id, String username) throws SQLException {
        String q = "DELETE FROM employees WHERE id=?";
        Connection c = null;
        try {
            c = ConnectionManager.getConnection();
            try (PreparedStatement ps = c.prepareStatement(q)) {
                ps.setInt(1,id);
                ps.executeUpdate();
            }
            audit(username, "Deleted employee id="+id, c);
        } finally { ConnectionManager.releaseConnection(c); }
    }

    public void transferSalary(int fromId, int toId, double amount, String username) throws SQLException {
        String getQ = "SELECT salary FROM employees WHERE id=?";
        String updQ = "UPDATE employees SET salary=? WHERE id=?";
        Connection c = null;
        try {
            c = ConnectionManager.getConnection();
            c.setAutoCommit(false);
            double fromSalary, toSalary;
            try (PreparedStatement ps = c.prepareStatement(getQ)) {
                ps.setInt(1, fromId);
                try (ResultSet rs = ps.executeQuery()) { if (!rs.next()) throw new SQLException("From employee not found"); fromSalary = rs.getDouble(1); }
                ps.setInt(1, toId);
                try (ResultSet rs = ps.executeQuery()) { if (!rs.next()) throw new SQLException("To employee not found"); toSalary = rs.getDouble(1); }
            }
            if (fromSalary < amount) throw new SQLException("Insufficient funds in source");
            try (PreparedStatement ps = c.prepareStatement(updQ)) {
                ps.setDouble(1, fromSalary - amount); ps.setInt(2, fromId); ps.executeUpdate();
                ps.setDouble(1, toSalary + amount); ps.setInt(2, toId); ps.executeUpdate();
            }
            c.commit();
            audit(username, "Transferred "+amount+" from "+fromId+" to "+toId, c);
        } catch (Exception e) {
            if (c!=null) try { c.rollback(); } catch (Exception ignored) {}
            throw e;
        } finally {
            if (c!=null) try { c.setAutoCommit(true); } catch (Exception ignored) {}
            ConnectionManager.releaseConnection(c);
        }
    }

    private void audit(String username, String action, Connection c) {
        if (c==null) return;
        String q = "INSERT INTO audits(username,action) VALUES(?,?)";
        try (PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, username); ps.setString(2, action); ps.executeUpdate();
        } catch (Exception ignored) {}
    }
}
