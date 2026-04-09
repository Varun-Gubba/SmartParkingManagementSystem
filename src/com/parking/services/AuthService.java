package com.parking.services;

import com.parking.models.User;
import com.parking.util.DatabaseConnection;

/**
 * Authentication Service for login validation
 */
public class AuthService {

    private DatabaseConnection db = DatabaseConnection.getInstance();
    public User login(String username, String password) {

    username = username.trim();
    password = password.trim();

    System.out.println("🔍 Login attempt: " + username);

    // ✅ 1. Check ADMIN table first
    User admin = db.getAdminByUsername(username);

    if (admin != null) {
        System.out.println("Found in ADMIN table");

        if (admin.getPassword().equals(password)) {
            System.out.println("✅ Admin login success");
            return admin;
        } else {
            System.out.println("❌ Admin password wrong");
            return null;
        }
    }

    // ✅ 2. Check USER table
    User user = db.getUserByUsername(username);

    if (user != null) {
        System.out.println("Found in USER table");

        if (user.getPassword().equals(password)) {
            System.out.println("✅ User login success");
            return user;
        } else {
            System.out.println("❌ User password wrong");
            return null;
        }
    }

    System.out.println("❌ Username not found anywhere");
    return null;
}

    public User adminLogin(String username, String password) {
        if (username == null || password == null) {
            return null;
        }

        username = username.trim();
        password = password.trim();

        if (username.isEmpty() || password.isEmpty()) {
            return null;
        }

        System.out.println("Entered Username: " + username);
        System.out.println("Entered Password: " + password);

        User admin = db.getAdminByUsername(username);

        if (admin == null) {
            System.out.println("❌ Admin not found!");
            return null;
        }

        System.out.println("DB Username: " + admin.getUsername());
        System.out.println("DB Password: " + admin.getPassword());

        if (admin.getPassword().equals(password)) {
            System.out.println("✅ Login SUCCESS");
            return admin;
        } else {
            System.out.println("❌ Wrong password");
            return null;
        }
    }

    public User userLogin(String username, String password) {
        if (username == null || password == null) {
            return null;
        }

        username = username.trim();
        password = password.trim();

        User user = db.getUserByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    /**
     * Check if user is admin
     */
    public boolean isAdmin(User user) {
        return user != null && user.getRole().equals("admin");
    }

    public boolean isDatabaseAvailable() {
        return db != null && db.isConnected();
    }

    /**
     * Check if user is regular user
     */
    public boolean isRegularUser(User user) {
        return user != null && user.getRole().equals("user");
    }
}