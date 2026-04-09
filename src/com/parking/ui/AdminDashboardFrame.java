package com.parking.ui;

import com.parking.models.Booking;
import com.parking.models.City;
import com.parking.models.Slot;
import com.parking.models.User;
import com.parking.services.ParkingService;
import com.parking.util.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Admin Dashboard Frame - Shows statistics and bookings
 */
public class AdminDashboardFrame extends JFrame {
    private User admin;
    private DatabaseConnection db;
    private ParkingService parkingService;
    private JLabel totalSlotsLabel;
    private JLabel occupiedSlotsLabel;
    private JLabel vacantSlotsLabel;
    private JLabel revenueTotalLabel;
    private JLabel parkingFeesLabel;
    private JLabel serviceChargesLabel;
    private JLabel gstLabel;
    private JPanel occupancyPanel;
    private JPanel revenuePanel;
    private JPanel bookingsPanelContainer;
    private JTable bookingsTable;
    private JTable alertsTable;
    private DefaultTableModel tableModel;
    private DefaultTableModel alertsTableModel;

    public AdminDashboardFrame(User admin) {
        this.admin = admin;
        this.db = DatabaseConnection.getInstance();
        this.parkingService = new ParkingService();
        initializeUI();
        loadStatistics();
    }

    private void initializeUI() {
        setTitle("Smart Parking Management System - Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 760);
        setLocationRelativeTo(null);
        setResizable(true);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(25, 42, 86));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel("Admin Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JLabel adminLabel = new JLabel("Admin: " + admin.getUsername());
        adminLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        adminLabel.setForeground(Color.WHITE);
        headerPanel.add(adminLabel, BorderLayout.EAST);

        // Summary cards
        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 20, 20));
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        summaryPanel.setBackground(new Color(245, 245, 245));

        JPanel totalSlotsPanel = createStatPanel("Total slots", "0");
        totalSlotsLabel = (JLabel) totalSlotsPanel.getComponent(1);
        summaryPanel.add(totalSlotsPanel);

        JPanel occupiedPanel = createStatPanel("Occupied", "0");
        occupiedSlotsLabel = (JLabel) occupiedPanel.getComponent(1);
        summaryPanel.add(occupiedPanel);

        JPanel vacantPanel = createStatPanel("Vacant", "0");
        vacantSlotsLabel = (JLabel) vacantPanel.getComponent(1);
        summaryPanel.add(vacantPanel);

        // Metrics panel for occupancy and revenue
        JPanel metricsPanel = new JPanel(new GridLayout(1, 2, 20, 20));
        metricsPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        metricsPanel.setBackground(new Color(245, 245, 245));

        occupancyPanel = new JPanel();
        occupancyPanel.setLayout(new BoxLayout(occupancyPanel, BoxLayout.Y_AXIS));
        occupancyPanel.setBackground(Color.WHITE);
        occupancyPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel occupancyTitle = new JLabel("Location occupancy");
        occupancyTitle.setFont(new Font("Arial", Font.BOLD, 18));
        occupancyTitle.setForeground(new Color(40, 40, 40));
        occupancyPanel.add(occupancyTitle);
        occupancyPanel.add(Box.createVerticalStrut(15));

        metricsPanel.add(occupancyPanel);

        revenuePanel = new JPanel();
        revenuePanel.setLayout(new BoxLayout(revenuePanel, BoxLayout.Y_AXIS));
        revenuePanel.setBackground(Color.WHITE);
        revenuePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel revenueTitle = new JLabel("Today's revenue");
        revenueTitle.setFont(new Font("Arial", Font.BOLD, 18));
        revenueTitle.setForeground(new Color(40, 40, 40));
        revenuePanel.add(revenueTitle);
        revenuePanel.add(Box.createVerticalStrut(15));

        revenueTotalLabel = createLargeValueLabel("Rs. 0");
        revenuePanel.add(revenueTotalLabel);
        revenuePanel.add(Box.createVerticalStrut(20));

        revenuePanel.add(createRevenueRow("Parking fees", "Rs. 0"));
        revenuePanel.add(createRevenueRow("Service charges", "Rs. 0"));
        revenuePanel.add(createRevenueRow("GST collected", "Rs. 0"));

        metricsPanel.add(revenuePanel);

        // Tabbed Panel for bookings and alerts
        JTabbedPane tabbedPane = new JTabbedPane();

        JPanel bookingsTabPanel = new JPanel(new BorderLayout());
        bookingsTabPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] columnNames = {"Booking ID", "Slot ID", "Vehicle Number", "Hours", "Total Fee", "Date"};
        tableModel = new DefaultTableModel(columnNames, 0);
        bookingsTable = new JTable(tableModel);
        bookingsTable.setRowHeight(25);
        bookingsTable.setFont(new Font("Arial", Font.PLAIN, 11));
        bookingsTabPanel.add(new JScrollPane(bookingsTable), BorderLayout.CENTER);
        tabbedPane.addTab("Bookings", bookingsTabPanel);

        JPanel alertsPanel = new JPanel(new BorderLayout());
        alertsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] alertColumns = {"Booking ID", "User", "Slot", "City", "Overdue Hours", "Extra Fee", "Status"};
        alertsTableModel = new DefaultTableModel(alertColumns, 0);
        alertsTable = new JTable(alertsTableModel);
        alertsTable.setRowHeight(25);
        alertsTable.setFont(new Font("Arial", Font.PLAIN, 11));
        alertsPanel.add(new JScrollPane(alertsTable), BorderLayout.CENTER);

        JPanel alertButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        alertButtonPanel.setOpaque(false);
        JButton notifyButton = new JButton("Send Notification");
        notifyButton.setFont(new Font("Arial", Font.BOLD, 12));
        notifyButton.addActionListener(e -> sendNotificationForSelectedAlert());
        alertButtonPanel.add(notifyButton);

        JButton billButton = new JButton("Generate Bill");
        billButton.setFont(new Font("Arial", Font.BOLD, 12));
        billButton.addActionListener(e -> showBillForSelectedAlert());
        alertButtonPanel.add(billButton);

        alertsPanel.add(alertButtonPanel, BorderLayout.SOUTH);
        tabbedPane.addTab("Alerts", alertsPanel);

        // Footer Panel
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        footerPanel.setBackground(new Color(245, 245, 245));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshButton.addActionListener(e -> loadStatistics());
        footerPanel.add(refreshButton);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 12));
        logoutButton.setBackground(new Color(220, 20, 60));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.addActionListener(e -> logout());
        footerPanel.add(logoutButton);

        // Main Layout
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(summaryPanel, BorderLayout.NORTH);
        centerPanel.add(metricsPanel, BorderLayout.CENTER);
        centerPanel.add(tabbedPane, BorderLayout.SOUTH);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createStatPanel(String label, String value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(new Font("Arial", Font.BOLD, 14));
        labelComponent.setForeground(new Color(56, 74, 122));
        panel.add(labelComponent, BorderLayout.NORTH);

        JLabel valueComponent = new JLabel(value);
        valueComponent.setFont(new Font("Arial", Font.BOLD, 24));
        valueComponent.setForeground(new Color(34, 139, 34));
        panel.add(valueComponent, BorderLayout.CENTER);

        return panel;
    }

    private JLabel createLargeValueLabel(String value) {
        JLabel label = new JLabel(value);
        label.setFont(new Font("Arial", Font.BOLD, 28));
        label.setForeground(new Color(20, 90, 160));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JPanel createRevenueRow(String title, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        titleLabel.setForeground(new Color(80, 80, 80));
        row.add(titleLabel, BorderLayout.WEST);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 14));
        valueLabel.setForeground(new Color(34, 139, 34));
        row.add(valueLabel, BorderLayout.EAST);

        if (title.equals("Parking fees")) {
            parkingFeesLabel = valueLabel;
        } else if (title.equals("Service charges")) {
            serviceChargesLabel = valueLabel;
        } else if (title.equals("GST collected")) {
            gstLabel = valueLabel;
        }

        return row;
    }

    private void loadStatistics() {
        // Calculate totals
        List<Booking> allBookings = db.getAllBookings();
        double totalIncome = allBookings.stream().mapToDouble(Booking::getTotalFee).sum();

        int totalSlots = 0;
        int occupiedSlots = 0;
        for (City city : parkingService.getAllCities()) {
            List<Slot> allSlots = parkingService.getAllSlots(city.getCityId());
            totalSlots += allSlots.size();
            for (Slot slot : allSlots) {
                if (slot.isOccupied()) {
                    occupiedSlots++;
                }
            }
        }

        int vacantSlots = totalSlots - occupiedSlots;
        totalSlotsLabel.setText(String.valueOf(totalSlots));
        occupiedSlotsLabel.setText(String.valueOf(occupiedSlots));
        vacantSlotsLabel.setText(String.valueOf(vacantSlots));

        loadOccupancyPanel();
        loadTodayRevenue(allBookings);
        loadBookings();
        loadAlerts();
    }

    private void loadOccupancyPanel() {
        occupancyPanel.removeAll();

        JLabel occupancyTitle = new JLabel("Location occupancy");
        occupancyTitle.setFont(new Font("Arial", Font.BOLD, 18));
        occupancyTitle.setForeground(new Color(40, 40, 40));
        occupancyPanel.add(occupancyTitle);
        occupancyPanel.add(Box.createVerticalStrut(15));

        for (City city : parkingService.getAllCities()) {
            List<Slot> allSlots = parkingService.getAllSlots(city.getCityId());
            int occupiedCount = 0;
            for (Slot slot : allSlots) {
                if (slot.isOccupied()) {
                    occupiedCount++;
                }
            }
            occupancyPanel.add(createOccupancyRow(city.getCityName(), occupiedCount, allSlots.size()));
            occupancyPanel.add(Box.createVerticalStrut(10));
        }

        occupancyPanel.revalidate();
        occupancyPanel.repaint();
    }

    private void loadTodayRevenue(List<Booking> bookings) {
        LocalDate today = LocalDate.now();
        double todayRevenue = 0;

        for (Booking booking : bookings) {
            try {
                LocalDate bookingDate = LocalDate.parse(booking.getBookingDate().substring(0, 10));
                if (bookingDate.equals(today)) {
                    todayRevenue += booking.getTotalFee();
                }
            } catch (Exception ignored) {
            }
        }

        double serviceCharges = todayRevenue * 0.06;
        double gst = todayRevenue * 0.05;
        double parkingFees = todayRevenue;
        double totalCollected = parkingFees + serviceCharges + gst;

        revenueTotalLabel.setText("Rs. " + String.format("%.2f", totalCollected));
        if (parkingFeesLabel != null) {
            parkingFeesLabel.setText("Rs. " + String.format("%.2f", parkingFees));
        }
        if (serviceChargesLabel != null) {
            serviceChargesLabel.setText("Rs. " + String.format("%.2f", serviceCharges));
        }
        if (gstLabel != null) {
            gstLabel.setText("Rs. " + String.format("%.2f", gst));
        }
    }

    private JPanel createOccupancyRow(String cityName, int occupied, int total) {
        JPanel rowPanel = new JPanel(new BorderLayout(10, 5));
        rowPanel.setOpaque(false);

        JLabel label = new JLabel(cityName);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(new Color(40, 40, 40));
        rowPanel.add(label, BorderLayout.NORTH);

        JProgressBar progressBar = new JProgressBar(0, Math.max(total, 1));
        progressBar.setValue(occupied);
        progressBar.setStringPainted(true);
        progressBar.setString(occupied + " / " + total);
        progressBar.setForeground(new Color(34, 139, 34));
        progressBar.setBackground(new Color(230, 230, 230));
        rowPanel.add(progressBar, BorderLayout.SOUTH);

        return rowPanel;
    }

    private void loadBookings() {
        tableModel.setRowCount(0);
        List<Booking> bookings = db.getAllBookings();

        for (Booking booking : bookings) {
            Object[] row = {
                booking.getBookingId(),
                booking.getSlotId(),
                booking.getVehicleNumber(),
                booking.getHours(),
                String.format("Rs. %.2f", booking.getTotalFee()),
                booking.getBookingDate()
            };
            tableModel.addRow(row);
        }
    }

    private void loadAlerts() {
        alertsTableModel.setRowCount(0);
        List<Booking> overdueBookings = db.getExpiredBookings();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime now = LocalDateTime.now();

        for (Booking booking : overdueBookings) {
            User user = db.getUserById(booking.getUserId());
            String username = user != null ? user.getUsername() : "Unknown";
            long overdueHours = calculateOverdueHours(booking, formatter, now);
            double extraFee = parkingService.calculateOverdueFee(booking.getCityId(), overdueHours);

            Object[] row = {
                booking.getBookingId(),
                username,
                booking.getSlotId(),
                booking.getCityId(),
                overdueHours,
                String.format("Rs. %.2f", extraFee),
                "Overdue"
            };
            alertsTableModel.addRow(row);
        }
    }

    private long calculateOverdueHours(Booking booking, DateTimeFormatter formatter, LocalDateTime now) {
        try {
            LocalDateTime bookingTime = LocalDateTime.parse(booking.getBookingDate(), formatter);
            LocalDateTime dueTime = bookingTime.plusHours(booking.getHours());
            if (now.isAfter(dueTime)) {
                long overdueHours = ChronoUnit.HOURS.between(dueTime, now);
                return overdueHours > 0 ? overdueHours : 0;
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    private void sendNotificationForSelectedAlert() {
        int selectedRow = alertsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an alert to notify the user.", "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String bookingId = (String) alertsTableModel.getValueAt(selectedRow, 0);
        String username = (String) alertsTableModel.getValueAt(selectedRow, 1);
        long overdueHours = (long) alertsTableModel.getValueAt(selectedRow, 4);
        String message = "Your booking " + bookingId + " is overdue by " + overdueHours + " hour(s). Please vacate the slot and pay extra fees.";

        Booking booking = db.getAllBookings().stream().filter(b -> b.getBookingId().equals(bookingId)).findFirst().orElse(null);
        if (booking == null) {
            JOptionPane.showMessageDialog(this, "Unable to find booking data.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        boolean success = db.addNotification(new com.parking.models.Notification(booking.getUserId(), bookingId, "Overdue", message, createdAt));
        if (success) {
            JOptionPane.showMessageDialog(this, "Notification sent to " + username + ".", "Notification Sent", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to send notification.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showBillForSelectedAlert() {
        int selectedRow = alertsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select an overdue alert to generate a bill.", "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String bookingId = (String) alertsTableModel.getValueAt(selectedRow, 0);
        long overdueHours = (long) alertsTableModel.getValueAt(selectedRow, 4);
        String extraFeeText = (String) alertsTableModel.getValueAt(selectedRow, 5);
        double extraFee = Double.parseDouble(extraFeeText.replace("Rs. ", ""));

        Booking booking = db.getAllBookings().stream().filter(b -> b.getBookingId().equals(bookingId)).findFirst().orElse(null);
        if (booking == null) {
            JOptionPane.showMessageDialog(this, "Unable to find booking data.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double totalDue = booking.getTotalFee() + extraFee;
        String bill = "Booking ID: " + booking.getBookingId() + "\n"
                + "Slot: " + booking.getSlotId() + "\n"
                + "Original Fee: Rs. " + String.format("%.2f", booking.getTotalFee()) + "\n"
                + "Overdue Hours: " + overdueHours + "\n"
                + "Extra Fee: " + String.format("Rs. %.2f", extraFee) + "\n"
                + "Total Amount Due: " + String.format("Rs. %.2f", totalDue);

        JOptionPane.showMessageDialog(this, bill, "Overdue Bill", JOptionPane.INFORMATION_MESSAGE);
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

    private JLabel createHeaderBanner() {
        int width = 860;
        int height = 140;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();

        GradientPaint gradient = new GradientPaint(0, 0, new Color(25, 42, 86), width, height, new Color(56, 100, 164));
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, width, height);

        g2d.setColor(new Color(255, 255, 255, 200));
        g2d.fillRoundRect(20, 20, width - 40, height - 40, 30, 30);

        g2d.setColor(new Color(34, 139, 34));
        g2d.fillOval(40, 40, 60, 60);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 26));
        g2d.drawString("Smart Parking Admin", 120, 75);

        g2d.setFont(new Font("Arial", Font.PLAIN, 16));
        g2d.drawString("Monitor bookings, revenue, and overdue alerts in one place.", 120, 100);

        g2d.dispose();
        return new JLabel(new ImageIcon(image));
    }
}
