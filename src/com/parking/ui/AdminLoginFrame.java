package com.parking.ui;

import com.parking.models.User;
import com.parking.services.AuthService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Admin Login Frame
 */
public class AdminLoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton backButton;
    private AuthService authService;
    private MainLoginFrame mainFrame;

    public AdminLoginFrame(MainLoginFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.authService = new AuthService();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Smart Parking Management System - Admin Login");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        mainPanel.setBackground(new Color(240, 240, 240));

        // Title
        JLabel titleLabel = new JLabel("Admin Login");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        // Username
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        mainPanel.add(usernameLabel);
        
        usernameField = new JTextField();
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        usernameField.setFont(new Font("Arial", Font.PLAIN, 12));
        mainPanel.add(usernameField);
        mainPanel.add(Box.createVerticalStrut(15));

        // Password
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        mainPanel.add(passwordLabel);
        
        passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        passwordField.setFont(new Font("Arial", Font.PLAIN, 12));
        mainPanel.add(passwordField);
        mainPanel.add(Box.createVerticalStrut(20));

        // Buttons Panel
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonsPanel.setBackground(new Color(240, 240, 240));

        loginButton = new JButton("Login");
        loginButton.setPreferredSize(new Dimension(100, 40));
        loginButton.setFont(new Font("Arial", Font.BOLD, 12));
        loginButton.setBackground(new Color(220, 20, 60));
        loginButton.setForeground(Color.WHITE);
        loginButton.addActionListener(new LoginAction());
        buttonsPanel.add(loginButton);

        backButton = new JButton("Back");
        backButton.setPreferredSize(new Dimension(100, 40));
        backButton.setFont(new Font("Arial", Font.BOLD, 12));
        backButton.addActionListener(e -> {
            dispose();
            mainFrame.setVisible(true);
        });
        buttonsPanel.add(backButton);

        mainPanel.add(buttonsPanel);

        add(mainPanel);
    }

    private class LoginAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(AdminLoginFrame.this,
                        "Please enter both username and password!",
                        "Input Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!authService.isDatabaseAvailable()) {
                JOptionPane.showMessageDialog(AdminLoginFrame.this,
                        "Database is unavailable. Please check the database connection.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            User user = authService.adminLogin(username, password);

            if (user != null && authService.isAdmin(user)) {
                JOptionPane.showMessageDialog(AdminLoginFrame.this,
                        "Admin login successful!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                
                // Open Admin Dashboard
                openAdminDashboard(user);
                dispose();
                mainFrame.dispose();
            } else {
                JOptionPane.showMessageDialog(AdminLoginFrame.this,
                        "Invalid admin credentials!",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            }
        }
    }

    private void openAdminDashboard(User admin) {
        AdminDashboardFrame dashboardFrame = new AdminDashboardFrame(admin);
        dashboardFrame.setVisible(true);
    }
}
