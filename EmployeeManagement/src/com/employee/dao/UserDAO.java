package com.employee.dao;

import com.employee.db.ConnectionManager;
import com.employee.model.User;

import java.sql.*;

public class UserDAO {
    public User findByUsername(String username) throws SQLException {
        String q = "SELECT id,username,password,role FROM users WHERE username=?";
        Connection c = null;
        try {
            c = ConnectionManager.getConnection();
            try (PreparedStatement ps = c.prepareStatement(q)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        User u = new User();
                        u.setId(rs.getInt("id"));
                        u.setUsername(rs.getString("username"));
                        u.setPassword(rs.getString("password"));
                        u.setRole(rs.getString("role"));
                        return u;
                    }
                }
            }
        } finally { ConnectionManager.releaseConnection(c); }
        return null;
    }
}
