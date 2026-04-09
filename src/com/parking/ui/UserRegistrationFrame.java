package com.parking.ui;

import com.parking.models.User;
import com.parking.util.DatabaseConnection;
import com.parking.ui.CitySelectionFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * User Registration Frame - For new users to register
 */
public class UserRegistrationFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton registerButton;
    private JButton cancelButton;
    private UserLoginFrame parentFrame;
    private DatabaseConnection db;

    public UserRegistrationFrame(UserLoginFrame parentFrame) {
        this.parentFrame = parentFrame;
        this.db = DatabaseConnection.getInstance();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Smart Parking Management - User Registration");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(400, 350);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        mainPanel.setBackground(new Color(240, 240, 240));

        // Title
        JLabel titleLabel = new JLabel("User Registration");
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
        mainPanel.add(Box.createVerticalStrut(15));

        // Confirm Password
        JLabel confirmLabel = new JLabel("Confirm Password:");
        confirmLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        mainPanel.add(confirmLabel);
        
        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        confirmPasswordField.setFont(new Font("Arial", Font.PLAIN, 12));
        mainPanel.add(confirmPasswordField);
        mainPanel.add(Box.createVerticalStrut(20));

        // Buttons Panel
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonsPanel.setBackground(new Color(240, 240, 240));

        registerButton = new JButton("Register");
        registerButton.setPreferredSize(new Dimension(100, 40));
        registerButton.setFont(new Font("Arial", Font.BOLD, 12));
        registerButton.setBackground(new Color(34, 139, 34));
        registerButton.setForeground(Color.WHITE);
        registerButton.addActionListener(new RegisterAction());
        buttonsPanel.add(registerButton);

        cancelButton = new JButton("Cancel");
        cancelButton.setPreferredSize(new Dimension(100, 40));
        cancelButton.setFont(new Font("Arial", Font.BOLD, 12));
        cancelButton.addActionListener(e -> dispose());
        buttonsPanel.add(cancelButton);

        mainPanel.add(buttonsPanel);

        add(mainPanel);
    }

    private class RegisterAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            // Validation
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(UserRegistrationFrame.this,
                        "Please fill all fields!",
                        "Input Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (username.length() < 3) {
                JOptionPane.showMessageDialog(UserRegistrationFrame.this,
                        "Username must be at least 3 characters!",
                        "Input Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (password.length() < 4) {
                JOptionPane.showMessageDialog(UserRegistrationFrame.this,
                        "Password must be at least 4 characters!",
                        "Input Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(UserRegistrationFrame.this,
                        "Passwords do not match!",
                        "Password Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Check if username already exists
            if (!db.isConnected()) {
                JOptionPane.showMessageDialog(UserRegistrationFrame.this,
                        "Cannot register because the database connection is not available.\nPlease verify MySQL is running and the parking_system database exists.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (db.getUserByUsername(username) != null) {
                JOptionPane.showMessageDialog(UserRegistrationFrame.this,
                        "Username already exists! Choose a different username.",
                        "Registration Error",
                        JOptionPane.WARNING_MESSAGE);
                usernameField.setText("");
                return;
            }

            // Register new user
            User newUser = new User(username, password, "user");
            User savedUser = db.addUser(newUser);
            if (savedUser == null) {
                JOptionPane.showMessageDialog(UserRegistrationFrame.this,
                        "Registration failed. Please try again. Check database or username.",
                        "Registration Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(UserRegistrationFrame.this,
                    "Registration successful!\n\nUsername: " + username +
                    "\n\nYou will now see places to select.",
                    "Registration Success",
                    JOptionPane.INFORMATION_MESSAGE);

            dispose();
            parentFrame.dispose();
            openCitySelectionFrame(savedUser);
        }
    }

    private void openCitySelectionFrame(User user) {
        CitySelectionFrame citySelectionFrame = new CitySelectionFrame(user);
        citySelectionFrame.setVisible(true);
    }
}
