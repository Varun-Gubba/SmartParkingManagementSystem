package com.parking.ui;

import com.parking.models.User;
import com.parking.services.AuthService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Login Frame for user and admin authentication
 */
public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton exitButton;
    private AuthService authService;
    private User loggedUser;

    public LoginFrame() {
        authService = new AuthService();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Smart Parking Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        mainPanel.setBackground(new Color(240, 240, 240));

        // Title
        JLabel titleLabel = new JLabel("Login");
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
        loginButton.setBackground(new Color(70, 130, 180));
        loginButton.setForeground(Color.WHITE);
        loginButton.addActionListener(new LoginAction());
        buttonsPanel.add(loginButton);

        exitButton = new JButton("Exit");
        exitButton.setPreferredSize(new Dimension(100, 40));
        exitButton.setFont(new Font("Arial", Font.BOLD, 12));
        exitButton.setBackground(new Color(220, 20, 60));
        exitButton.setForeground(Color.WHITE);
        exitButton.addActionListener(e -> System.exit(0));
        buttonsPanel.add(exitButton);

        mainPanel.add(buttonsPanel);

        add(mainPanel);
    }

    private class LoginAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(LoginFrame.this,
                        "Please enter both username and password!",
                        "Input Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!authService.isDatabaseAvailable()) {
                JOptionPane.showMessageDialog(LoginFrame.this,
                        "Cannot login because the database connection is not available.\nPlease verify MySQL is running and the parking_system database exists.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            User user = authService.login(username, password);

            if (user != null && authService.isRegularUser(user)) {
                loggedUser = user;
                JOptionPane.showMessageDialog(LoginFrame.this,
                        "Login successful! Welcome " + user.getUsername(),
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                
                // Open City Selection Frame
                openCitySelectionFrame(user);
                dispose();
            } else {
                JOptionPane.showMessageDialog(LoginFrame.this,
                        "Invalid username or password!",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            }
        }
    }

    private void openCitySelectionFrame(User user) {
        CitySelectionFrame cityFrame = new CitySelectionFrame(user);
        cityFrame.setVisible(true);
    }

    public User getLoggedUser() {
        return loggedUser;
    }
}
