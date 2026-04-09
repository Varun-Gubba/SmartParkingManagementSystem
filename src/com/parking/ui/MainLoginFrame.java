package com.parking.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Main Login Frame - Choose between Admin and User Login
 */
public class MainLoginFrame extends JFrame {
    private JButton adminLoginButton;
    private JButton userLoginButton;
    private JButton exitButton;

    public MainLoginFrame() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Smart Parking Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 40, 50, 40));
        mainPanel.setBackground(new Color(240, 240, 240));

        // Title
        JLabel titleLabel = new JLabel("Smart Parking Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(10));

        JLabel subtitleLabel = new JLabel("Select Login Type");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(subtitleLabel);
        mainPanel.add(Box.createVerticalStrut(50));

        // Admin Login Button
        adminLoginButton = new JButton("Admin Login");
        adminLoginButton.setMaximumSize(new Dimension(250, 50));
        adminLoginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        adminLoginButton.setFont(new Font("Arial", Font.BOLD, 14));
        adminLoginButton.setBackground(new Color(220, 20, 60));
        adminLoginButton.setForeground(Color.WHITE);
        adminLoginButton.addActionListener(e -> openAdminLogin());
        mainPanel.add(adminLoginButton);
        mainPanel.add(Box.createVerticalStrut(20));

        // User Login Button
        userLoginButton = new JButton("User Login");
        userLoginButton.setMaximumSize(new Dimension(250, 50));
        userLoginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        userLoginButton.setFont(new Font("Arial", Font.BOLD, 14));
        userLoginButton.setBackground(new Color(70, 130, 180));
        userLoginButton.setForeground(Color.WHITE);
        userLoginButton.addActionListener(e -> openUserLogin());
        mainPanel.add(userLoginButton);
        mainPanel.add(Box.createVerticalStrut(20));

        // Exit Button
        exitButton = new JButton("Exit");
        exitButton.setMaximumSize(new Dimension(250, 50));
        exitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitButton.setFont(new Font("Arial", Font.BOLD, 14));
        exitButton.setBackground(new Color(100, 100, 100));
        exitButton.setForeground(Color.WHITE);
        exitButton.addActionListener(e -> System.exit(0));
        mainPanel.add(exitButton);

        add(mainPanel);
    }

    private void openAdminLogin() {
        AdminLoginFrame adminLoginFrame = new AdminLoginFrame(this);
        adminLoginFrame.setVisible(true);
    }

    private void openUserLogin() {
        UserLoginFrame userLoginFrame = new UserLoginFrame(this);
        userLoginFrame.setVisible(true);
    }
}
