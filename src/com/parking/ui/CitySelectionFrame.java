package com.parking.ui;

import com.parking.models.City;
import com.parking.models.User;
import com.parking.services.ParkingService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Collection;

/**
 * City Selection Frame for choosing parking city
 */
public class CitySelectionFrame extends JFrame {
    private JComboBox<City> cityComboBox;
    private JButton selectButton;
    private JButton logoutButton;
    private JLabel vacancyLabel;
    private User currentUser;
    private ParkingService parkingService;

    public CitySelectionFrame(User user) {
        this.currentUser = user;
        this.parkingService = new ParkingService();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Smart Parking Management System - City Selection");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 350);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        mainPanel.setBackground(new Color(240, 240, 240));

        // Title and User Info
        JLabel titleLabel = new JLabel("Select Parking City");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);

        JLabel userLabel = new JLabel("User: " + currentUser.getUsername() + " (" + currentUser.getRole().toUpperCase() + ")");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(userLabel);
        mainPanel.add(Box.createVerticalStrut(30));

        // City Selection
        JLabel selectLabel = new JLabel("Choose a City:");
        selectLabel.setFont(new Font("Arial", Font.BOLD, 14));
        mainPanel.add(selectLabel);
        mainPanel.add(Box.createVerticalStrut(10));

        cityComboBox = new JComboBox<>();
        populateCities();
        cityComboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        cityComboBox.setFont(new Font("Arial", Font.PLAIN, 12));
        cityComboBox.addActionListener(new CitySelectionListener());
        mainPanel.add(cityComboBox);
        mainPanel.add(Box.createVerticalStrut(15));

        // Vacancy Info
        vacancyLabel = new JLabel("Available Slots: --");
        vacancyLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        vacancyLabel.setForeground(new Color(34, 139, 34));
        mainPanel.add(vacancyLabel);
        mainPanel.add(Box.createVerticalStrut(30));

        // Buttons Panel
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonsPanel.setBackground(new Color(240, 240, 240));
        buttonsPanel.setPreferredSize(new Dimension(420, 90));

        selectButton = new JButton("Select City");
        selectButton.setPreferredSize(new Dimension(120, 40));
        selectButton.setFont(new Font("Arial", Font.BOLD, 12));
        selectButton.setBackground(new Color(70, 130, 180));
        selectButton.setForeground(Color.WHITE);
        selectButton.setOpaque(true);
        selectButton.setBorderPainted(false);
        selectButton.addActionListener(new SelectCityAction());
        buttonsPanel.add(selectButton);

        JButton dashboardButton = new JButton("Dashboard");
        dashboardButton.setPreferredSize(new Dimension(120, 40));
        dashboardButton.setFont(new Font("Arial", Font.BOLD, 12));
        dashboardButton.setBackground(new Color(34, 139, 34));
        dashboardButton.setForeground(Color.WHITE);
        dashboardButton.setOpaque(true);
        dashboardButton.setBorderPainted(false);
        dashboardButton.setToolTipText("Open the user dashboard");
        dashboardButton.addActionListener(e -> openDashboard());
        buttonsPanel.add(dashboardButton);

        logoutButton = new JButton("Logout");
        logoutButton.setPreferredSize(new Dimension(120, 40));
        logoutButton.setFont(new Font("Arial", Font.BOLD, 12));
        logoutButton.setBackground(new Color(220, 20, 60));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setOpaque(true);
        logoutButton.setBorderPainted(false);
        logoutButton.addActionListener(e -> logout());
        buttonsPanel.add(logoutButton);

        mainPanel.add(buttonsPanel);

        // Update vacancy info for the first city
        if (cityComboBox.getItemCount() > 0) {
            updateVacancyInfo();
        }

        add(mainPanel);
    }

    private void populateCities() {
        for (City city : parkingService.getAllCities()) {
            cityComboBox.addItem(city);
        }
    }

    private class CitySelectionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            updateVacancyInfo();
        }
    }

    private void updateVacancyInfo() {
        City selectedCity = (City) cityComboBox.getSelectedItem();
        if (selectedCity != null) {
            int vacantSlots = parkingService.getVacancyCount(selectedCity.getCityId());
            vacancyLabel.setText("Available Slots: " + vacantSlots + " / " + selectedCity.getTotalSlots());
        }
    }

    private class SelectCityAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            City selectedCity = (City) cityComboBox.getSelectedItem();
            if (selectedCity != null) {
                // Open Parking Grid Frame
                ParkingGridFrame gridFrame = new ParkingGridFrame(currentUser, selectedCity);
                gridFrame.setVisible(true);
                dispose();
            }
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            MainLoginFrame mainLoginFrame = new MainLoginFrame();
            mainLoginFrame.setVisible(true);
            dispose();
        }
    }

    private void openDashboard() {
        UserDashboardFrame dashboardFrame = new UserDashboardFrame(currentUser);
        dashboardFrame.setVisible(true);
        dispose();
    }
}
