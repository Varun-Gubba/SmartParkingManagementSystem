package com.parking.ui;

import com.parking.models.Booking;
import com.parking.models.City;
import com.parking.models.Slot;
import com.parking.models.User;
import com.parking.services.ParkingService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Parking Grid Frame for displaying and booking parking slots
 */
public class ParkingGridFrame extends JFrame {
    private User currentUser;
    private City selectedCity;
    private ParkingService parkingService;
    private JPanel slotsPanel;
    private JButton[] slotButtons;
    private JLabel statusLabel;
    private JLabel hourlyRateLabel;

    public ParkingGridFrame(User user, City city) {
        this.currentUser = user;
        this.selectedCity = city;
        this.parkingService = new ParkingService();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Smart Parking Management System - " + selectedCity.getCityName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 240));

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel(selectedCity.getCityName() + " - Parking Slots");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 5));
        infoPanel.setBackground(new Color(70, 130, 180));

        JLabel userLabel = new JLabel("User: " + currentUser.getUsername());
        userLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        userLabel.setForeground(Color.WHITE);
        infoPanel.add(userLabel);

        hourlyRateLabel = new JLabel("Hourly Rate: Rs. " + selectedCity.getHourlyRate());
        hourlyRateLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        hourlyRateLabel.setForeground(Color.WHITE);
        infoPanel.add(hourlyRateLabel);

        headerPanel.add(infoPanel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Slots Panel (Grid)
        slotsPanel = new JPanel();
        slotsPanel.setLayout(new GridLayout(5, 5, 10, 10));
        slotsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        slotsPanel.setBackground(new Color(240, 240, 240));

        displaySlots();

        JScrollPane scrollPane = new JScrollPane(slotsPanel);
        scrollPane.setBackground(new Color(240, 240, 240));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Footer Panel
        JPanel footerPanel = new JPanel();
        footerPanel.setLayout(new BoxLayout(footerPanel, BoxLayout.Y_AXIS));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        footerPanel.setBackground(new Color(240, 240, 240));

        statusLabel = new JLabel("Select an available slot (Green) to book");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        statusLabel.setForeground(new Color(34, 139, 34));
        footerPanel.add(statusLabel);

        JPanel legendPanel = new JPanel();
        legendPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 5));
        legendPanel.setBackground(new Color(240, 240, 240));

        JLabel availableLabel = new JLabel("●");
        availableLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        availableLabel.setForeground(new Color(34, 139, 34));
        legendPanel.add(availableLabel);
        legendPanel.add(new JLabel("Available"));

        JLabel occupiedLabel = new JLabel("●");
        occupiedLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        occupiedLabel.setForeground(new Color(220, 20, 60));
        legendPanel.add(occupiedLabel);
        legendPanel.add(new JLabel("Occupied"));

        footerPanel.add(legendPanel);

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttonsPanel.setBackground(new Color(240, 240, 240));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 11));
        refreshButton.addActionListener(e -> refreshSlots());
        buttonsPanel.add(refreshButton);

        JButton dashboardButton = new JButton("Dashboard");
        dashboardButton.setFont(new Font("Arial", Font.BOLD, 11));
        dashboardButton.setBackground(new Color(34, 139, 34));
        dashboardButton.setForeground(Color.WHITE);
        dashboardButton.setToolTipText("Go back to your dashboard");
        dashboardButton.addActionListener(e -> openDashboard());
        buttonsPanel.add(dashboardButton);

        JButton backButton = new JButton("Back to Cities");
        backButton.setFont(new Font("Arial", Font.BOLD, 11));
        backButton.setBackground(new Color(220, 20, 60));
        backButton.setForeground(Color.WHITE);
        backButton.addActionListener(e -> goBack());
        buttonsPanel.add(backButton);

        JButton exitButton = new JButton("Exit to Login");
        exitButton.setFont(new Font("Arial", Font.BOLD, 11));
        exitButton.setBackground(new Color(128, 128, 128));
        exitButton.setForeground(Color.WHITE);
        exitButton.setToolTipText("Return to the main login page");
        exitButton.addActionListener(e -> returnToLogin());
        buttonsPanel.add(exitButton);

        footerPanel.add(buttonsPanel);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void displaySlots() {
        slotsPanel.removeAll();
        List<Slot> slots = parkingService.getAllSlots(selectedCity.getCityId());
        slotButtons = new JButton[slots.size()];

        for (int i = 0; i < slots.size(); i++) {
            Slot slot = slots.get(i);
            JButton slotButton = new JButton(slot.getSlotId().split("-")[1]);
            slotButton.setFont(new Font("Arial", Font.BOLD, 14));
            slotButton.setPreferredSize(new Dimension(60, 60));
            slotButton.setFocusPainted(false);

            if (slot.isOccupied()) {
                slotButton.setBackground(new Color(220, 20, 60)); // Red for occupied
                slotButton.setForeground(Color.WHITE);
                slotButton.setText(slot.getSlotId().split("-")[1] + "\n" + slot.getVehicleNumber());
                slotButton.setEnabled(false);
            } else {
                slotButton.setBackground(new Color(34, 139, 34)); // Green for available
                slotButton.setForeground(Color.WHITE);
                slotButton.setEnabled(true);
                slotButton.addActionListener(new SlotBookingAction(slot));
            }

            slotButtons[i] = slotButton;
            slotsPanel.add(slotButton);
        }

        slotsPanel.revalidate();
        slotsPanel.repaint();
    }

    private class SlotBookingAction implements ActionListener {
        private Slot slot;

        public SlotBookingAction(Slot slot) {
            this.slot = slot;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            // Show booking dialog
            showBookingDialog(slot);
        }
    }

    private void showBookingDialog(Slot slot) {
        JDialog bookingDialog = new JDialog(this, "Book Slot " + slot.getSlotId(), true);
        bookingDialog.setSize(400, 300);
        bookingDialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel slotLabel = new JLabel("Slot ID: " + slot.getSlotId());
        slotLabel.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(slotLabel);
        panel.add(Box.createVerticalStrut(15));

        JLabel vehicleLabel = new JLabel("Vehicle Number:");
        vehicleLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        panel.add(vehicleLabel);
        JTextField vehicleField = new JTextField();
        vehicleField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.add(vehicleField);
        panel.add(Box.createVerticalStrut(15));

        JLabel hoursLabel = new JLabel("Parking Hours:");
        hoursLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        panel.add(hoursLabel);
        JSpinner hourSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 24, 1));
        hourSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.add(hourSpinner);
        panel.add(Box.createVerticalStrut(15));

        JLabel feeLabel = new JLabel("Estimated Fee: Rs. 0");
        feeLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        feeLabel.setForeground(new Color(34, 139, 34));
        panel.add(feeLabel);

        // Update fee when hours change
        hourSpinner.addChangeListener(e -> {
            int hours = (Integer) hourSpinner.getValue();
            double fee = parkingService.calculateFee(selectedCity.getCityId(), hours);
            feeLabel.setText("Estimated Fee: Rs. " + String.format("%.2f", fee));
        });

        // Update initial fee
        int initialHours = (Integer) hourSpinner.getValue();
        double initialFee = parkingService.calculateFee(selectedCity.getCityId(), initialHours);
        feeLabel.setText("Estimated Fee: Rs. " + String.format("%.2f", initialFee));

        panel.add(Box.createVerticalStrut(15));

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));

        JButton confirmButton = new JButton("Confirm Booking");
        confirmButton.setFont(new Font("Arial", Font.BOLD, 11));
        confirmButton.setBackground(new Color(70, 130, 180));
        confirmButton.setForeground(Color.WHITE);
        confirmButton.addActionListener(e -> {
            String vehicleNumber = vehicleField.getText().trim();
            int hours = (Integer) hourSpinner.getValue();

            if (vehicleNumber.isEmpty()) {
                JOptionPane.showMessageDialog(bookingDialog,
                        "Please enter vehicle number!",
                        "Input Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Book the slot
            Booking booking = parkingService.bookSlot(currentUser.getId(), slot.getSlotId(), selectedCity.getCityId(), vehicleNumber, hours);

            if (booking != null) {
                JOptionPane.showMessageDialog(bookingDialog,
                        "Booking Confirmed!\n\nBooking ID: " + booking.getBookingId() +
                                "\nVehicle: " + booking.getVehicleNumber() +
                                "\nHours: " + booking.getHours() +
                                "\nTotal Fee: Rs. " + String.format("%.2f", booking.getTotalFee()),
                        "Booking Success",
                        JOptionPane.INFORMATION_MESSAGE);
                bookingDialog.dispose();
                refreshSlots();
            } else {
                JOptionPane.showMessageDialog(bookingDialog,
                        "Booking failed! Slot might be already booked.",
                        "Booking Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonsPanel.add(confirmButton);

        JButton cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font("Arial", Font.BOLD, 11));
        cancelButton.addActionListener(e -> bookingDialog.dispose());
        buttonsPanel.add(cancelButton);

        panel.add(buttonsPanel);

        bookingDialog.add(panel);
        bookingDialog.setVisible(true);
    }

    private void refreshSlots() {
        displaySlots();
        statusLabel.setText("Slots refreshed!");
    }

    private void goBack() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Go back to city selection?",
                "Confirm",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            CitySelectionFrame cityFrame = new CitySelectionFrame(currentUser);
            cityFrame.setVisible(true);
            dispose();
        }
    }

    private void openDashboard() {
        UserDashboardFrame dashboardFrame = new UserDashboardFrame(currentUser);
        dashboardFrame.setVisible(true);
        dispose();
    }

    private void returnToLogin() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Return to the main login page?",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            MainLoginFrame loginFrame = new MainLoginFrame();
            loginFrame.setVisible(true);
            dispose();
        }
    }
}
