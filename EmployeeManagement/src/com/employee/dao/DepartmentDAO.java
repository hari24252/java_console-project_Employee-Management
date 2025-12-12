package com.employee.dao;

import com.employee.db.ConnectionManager;
import com.employee.model.Department;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDAO {
    public List<Department> listAll() {
        String q = "SELECT id,name FROM departments";
        List<Department> res = new ArrayList<>();
        Connection c = null;
        try {
            c = ConnectionManager.getConnection();
            try (PreparedStatement ps = c.prepareStatement(q);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    res.add(new Department(rs.getInt("id"), rs.getString("name")));
                }
            }
        } catch (Exception e) { e.printStackTrace();
        } finally { ConnectionManager.releaseConnection(c); }
        return res;
    }
}
