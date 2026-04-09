package com.parking.ui;

import com.parking.models.User;
import com.parking.services.AuthService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * User Login Frame - For regular users to login or register
 */
public class UserLoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JButton backButton;
    private AuthService authService;
    private MainLoginFrame mainFrame;

    public UserLoginFrame(MainLoginFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.authService = new AuthService();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Smart Parking Management System - User Login");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(400, 350);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        mainPanel.setBackground(new Color(240, 240, 240));

        // Title
        JLabel titleLabel = new JLabel("User Login");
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
        loginButton.setPreferredSize(new Dimension(90, 40));
        loginButton.setFont(new Font("Arial", Font.BOLD, 12));
        loginButton.setBackground(new Color(70, 130, 180));
        loginButton.setForeground(Color.WHITE);
        loginButton.addActionListener(new LoginAction());
        buttonsPanel.add(loginButton);

        registerButton = new JButton("Register");
        registerButton.setPreferredSize(new Dimension(90, 40));
        registerButton.setFont(new Font("Arial", Font.BOLD, 12));
        registerButton.setBackground(new Color(34, 139, 34));
        registerButton.setForeground(Color.WHITE);
        registerButton.addActionListener(e -> openRegistration());
        buttonsPanel.add(registerButton);

        backButton = new JButton("Back");
        backButton.setPreferredSize(new Dimension(90, 40));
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
                JOptionPane.showMessageDialog(UserLoginFrame.this,
                        "Please enter both username and password!",
                        "Input Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!authService.isDatabaseAvailable()) {
                JOptionPane.showMessageDialog(UserLoginFrame.this,
                        "Cannot login because the database connection is not available.\nPlease verify MySQL is running and the parking_system database exists.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            User user = authService.login(username, password);

            if (user != null && authService.isRegularUser(user)) {
                JOptionPane.showMessageDialog(UserLoginFrame.this,
                        "Login successful! Welcome " + user.getUsername(),
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                
                // Open City Selection Frame
                openCitySelectionFrame(user);
                dispose();
                mainFrame.dispose();
            } else {
                JOptionPane.showMessageDialog(UserLoginFrame.this,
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

    private void openRegistration() {
        UserRegistrationFrame registrationFrame = new UserRegistrationFrame(this);
        registrationFrame.setVisible(true);
    }
}
