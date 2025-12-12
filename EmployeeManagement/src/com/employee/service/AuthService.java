package com.employee.service;

import com.employee.dao.UserDAO;
import com.employee.model.User;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    // for demo uses plain password compare
    public User login(String username, String password) {
        try {
            User u = userDAO.findByUsername(username);
            if (u==null) return null;
            if (u.getPassword().equals(password)) return u;
            return null;
        } catch (Exception e) { 
            e.printStackTrace(); 
            return null; 
        }
    }
}
