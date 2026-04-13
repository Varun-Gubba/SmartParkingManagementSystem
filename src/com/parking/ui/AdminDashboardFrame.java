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
    private JLabel totalIncomeLabel;
    private JLabel parkingFeesLabel;
    private JLabel serviceChargesLabel;
    private JLabel gstLabel;
    private JPanel occupancyPanel;
    private JPanel revenuePanel;
    private JPanel cityRevenueContainer;
    private JTable overviewBookingsTable;
    private DefaultTableModel overviewTableModel;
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
        setSize(1080, 760);
        setLocationRelativeTo(null);
        setResizable(true);

        // Top navigation bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(18, 24, 34));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel brandLabel = new JLabel("SmartPark Admin");
        brandLabel.setFont(new Font("Arial", Font.BOLD, 22));
        brandLabel.setForeground(new Color(129, 188, 255));
        topBar.add(brandLabel, BorderLayout.WEST);

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBar.setOpaque(false);
        JLabel adminBadge = new JLabel("Admin");
        adminBadge.setFont(new Font("Arial", Font.BOLD, 12));
        adminBadge.setForeground(new Color(255, 255, 255));
        adminBadge.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 120), 1));
        adminBadge.setOpaque(true);
        adminBadge.setBackground(new Color(34, 48, 79));
        adminBadge.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        rightBar.add(adminBadge);

        JButton signOutButton = new JButton("Sign out");
        signOutButton.setFont(new Font("Arial", Font.BOLD, 12));
        signOutButton.setForeground(Color.WHITE);
        signOutButton.setBackground(new Color(70, 130, 180));
        signOutButton.setFocusPainted(false);
        signOutButton.addActionListener(e -> logout());
        rightBar.add(signOutButton);

        topBar.add(rightBar, BorderLayout.EAST);

        // Overview tab content
        JPanel overviewPanel = new JPanel(new BorderLayout());
        overviewPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        overviewPanel.setBackground(new Color(28, 34, 44));

        JPanel overviewHeader = new JPanel();
        overviewHeader.setLayout(new BoxLayout(overviewHeader, BoxLayout.Y_AXIS));
        overviewHeader.setOpaque(false);

        JLabel overviewTitle = new JLabel("Overview");
        overviewTitle.setFont(new Font("Arial", Font.BOLD, 26));
        overviewTitle.setForeground(Color.WHITE);
        overviewHeader.add(overviewTitle);
        overviewHeader.add(Box.createVerticalStrut(15));

        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 20, 20));
        summaryPanel.setOpaque(false);

        JPanel totalSlotsPanel = createStatPanel("Total slots", "0");
        totalSlotsLabel = (JLabel) totalSlotsPanel.getComponent(1);
        summaryPanel.add(totalSlotsPanel);

        JPanel occupiedPanel = createStatPanel("Occupied", "0");
        occupiedSlotsLabel = (JLabel) occupiedPanel.getComponent(1);
        summaryPanel.add(occupiedPanel);

        JPanel vacantPanel = createStatPanel("Vacant", "0");
        vacantSlotsLabel = (JLabel) vacantPanel.getComponent(1);
        summaryPanel.add(vacantPanel);

        overviewHeader.add(summaryPanel);
        overviewPanel.add(overviewHeader, BorderLayout.NORTH);

        JPanel metricsPanel = new JPanel(new GridLayout(1, 2, 20, 20));
        metricsPanel.setOpaque(false);
        metricsPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        occupancyPanel = new JPanel();
        occupancyPanel.setLayout(new BoxLayout(occupancyPanel, BoxLayout.Y_AXIS));
        occupancyPanel.setBackground(new Color(38, 48, 66));
        occupancyPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 90, 120), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel occupancyTitle = new JLabel("Location occupancy");
        occupancyTitle.setFont(new Font("Arial", Font.BOLD, 18));
        occupancyTitle.setForeground(Color.WHITE);
        occupancyPanel.add(occupancyTitle);
        occupancyPanel.add(Box.createVerticalStrut(15));
        metricsPanel.add(occupancyPanel);

        revenuePanel = new JPanel();
        revenuePanel.setLayout(new BoxLayout(revenuePanel, BoxLayout.Y_AXIS));
        revenuePanel.setBackground(new Color(38, 48, 66));
        revenuePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 90, 120), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel revenueTitle = new JLabel("Today's revenue");
        revenueTitle.setFont(new Font("Arial", Font.BOLD, 18));
        revenueTitle.setForeground(Color.WHITE);
        revenuePanel.add(revenueTitle);
        revenuePanel.add(Box.createVerticalStrut(15));

        revenueTotalLabel = createLargeValueLabel("Rs. 0");
        revenueTotalLabel.setForeground(new Color(129, 188, 255));
        revenuePanel.add(revenueTotalLabel);
        revenuePanel.add(Box.createVerticalStrut(20));

        revenuePanel.add(createRevenueRow("Total income generated", "Rs. 0"));
        revenuePanel.add(Box.createVerticalStrut(20));

        revenuePanel.add(createRevenueRow("Parking fees", "Rs. 0"));
        revenuePanel.add(createRevenueRow("Service charges", "Rs. 0"));
        revenuePanel.add(createRevenueRow("GST collected", "Rs. 0"));
        revenuePanel.add(Box.createVerticalStrut(20));

        JLabel cityRevenueHeader = new JLabel("City revenue");
        cityRevenueHeader.setFont(new Font("Arial", Font.BOLD, 16));
        cityRevenueHeader.setForeground(Color.WHITE);
        revenuePanel.add(cityRevenueHeader);
        revenuePanel.add(Box.createVerticalStrut(12));

        cityRevenueContainer = new JPanel();
        cityRevenueContainer.setLayout(new BoxLayout(cityRevenueContainer, BoxLayout.Y_AXIS));
        cityRevenueContainer.setOpaque(false);
        revenuePanel.add(cityRevenueContainer);

        metricsPanel.add(revenuePanel);

        JPanel overviewContent = new JPanel();
        overviewContent.setLayout(new BoxLayout(overviewContent, BoxLayout.Y_AXIS));
        overviewContent.setOpaque(false);
        overviewContent.add(metricsPanel);
        overviewContent.add(Box.createVerticalStrut(20));

        JPanel activePanel = new JPanel(new BorderLayout());
        activePanel.setOpaque(false);
        activePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 90, 120), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel activeLabel = new JLabel("Active bookings");
        activeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        activeLabel.setForeground(Color.WHITE);
        activePanel.add(activeLabel, BorderLayout.NORTH);

        String[] overviewColumns = {"Booking ID", "User", "Slot", "Location", "Vehicle", "Duration", "Status"};
        overviewTableModel = new DefaultTableModel(overviewColumns, 0);
        overviewBookingsTable = new JTable(overviewTableModel);
        overviewBookingsTable.setRowHeight(28);
        overviewBookingsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        overviewBookingsTable.setBackground(new Color(46, 56, 76));
        overviewBookingsTable.setForeground(Color.WHITE);
        overviewBookingsTable.setGridColor(new Color(70, 90, 120));
        activePanel.add(new JScrollPane(overviewBookingsTable), BorderLayout.CENTER);

        overviewContent.add(activePanel);
        overviewPanel.add(overviewContent, BorderLayout.CENTER);

        // All bookings tab
        JPanel bookingsTabPanel = new JPanel(new BorderLayout());
        bookingsTabPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        bookingsTabPanel.setBackground(new Color(38, 48, 66));

        String[] bookingColumns = {"Booking ID", "Slot ID", "Vehicle Number", "Hours", "Total Fee", "Date"};
        tableModel = new DefaultTableModel(bookingColumns, 0);
        bookingsTable = new JTable(tableModel);
        bookingsTable.setRowHeight(25);
        bookingsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        bookingsTable.setBackground(new Color(46, 56, 76));
        bookingsTable.setForeground(Color.WHITE);
        bookingsTable.setGridColor(new Color(70, 90, 120));
        bookingsTable.setSelectionBackground(new Color(60, 80, 120));
        bookingsTable.setSelectionForeground(Color.WHITE);
        bookingsTable.getTableHeader().setBackground(new Color(38, 48, 66));
        bookingsTable.getTableHeader().setForeground(Color.WHITE);
        bookingsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        JScrollPane bookingsScrollPane = new JScrollPane(bookingsTable);
        bookingsScrollPane.getViewport().setBackground(new Color(38, 48, 66));
        bookingsTabPanel.add(bookingsScrollPane, BorderLayout.CENTER);

        // Alerts tab
        JPanel alertsPanel = new JPanel(new BorderLayout());
        alertsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        alertsPanel.setBackground(new Color(28, 34, 44));

        String[] alertColumns = {"Booking ID", "User", "Slot", "City", "Overdue Hours", "Extra Fee", "Status"};
        alertsTableModel = new DefaultTableModel(alertColumns, 0);
        alertsTable = new JTable(alertsTableModel);
        alertsTable.setRowHeight(25);
        alertsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        alertsTable.setBackground(new Color(46, 56, 76));
        alertsTable.setForeground(Color.WHITE);
        alertsTable.setGridColor(new Color(70, 90, 120));
        alertsTable.setSelectionBackground(new Color(60, 80, 120));
        alertsTable.setSelectionForeground(Color.WHITE);
        alertsTable.getTableHeader().setBackground(new Color(38, 48, 66));
        alertsTable.getTableHeader().setForeground(Color.WHITE);
        alertsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        JScrollPane alertsScrollPane = new JScrollPane(alertsTable);
        alertsScrollPane.getViewport().setBackground(new Color(38, 48, 66));
        alertsPanel.add(alertsScrollPane, BorderLayout.CENTER);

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

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
        tabbedPane.addTab("Overview", overviewPanel);
        tabbedPane.addTab("Bookings", bookingsTabPanel);
        tabbedPane.addTab("Alerts", alertsPanel);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(28, 34, 44));
        mainPanel.add(topBar, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        footerPanel.setBackground(new Color(28, 34, 44));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshButton.addActionListener(e -> loadStatistics());
        footerPanel.add(refreshButton);

        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    private JPanel createStatPanel(String label, String value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(38, 48, 66));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 90, 120), 1),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));

        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(new Font("Arial", Font.BOLD, 14));
        labelComponent.setForeground(Color.WHITE);
        panel.add(labelComponent, BorderLayout.NORTH);

        JLabel valueComponent = new JLabel(value);
        valueComponent.setFont(new Font("Arial", Font.BOLD, 28));
        valueComponent.setForeground(new Color(129, 188, 255));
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
        } else if (title.equals("Total income generated")) {
            totalIncomeLabel = valueLabel;
        }

        return row;
    }

    private void loadStatistics() {
        int totalSlots = db.getTotalSlotCount();
        int occupiedSlots = db.getOccupiedSlotCount();
        int vacantSlots = totalSlots - occupiedSlots;

        totalSlotsLabel.setText(String.valueOf(totalSlots));
        occupiedSlotsLabel.setText(String.valueOf(occupiedSlots));
        vacantSlotsLabel.setText(String.valueOf(vacantSlots));

        loadOccupancyPanel();
        loadTodayRevenue();
        loadOverviewBookings();
        loadBookings();
        loadAlerts();
    }

    private void loadOccupancyPanel() {
        occupancyPanel.removeAll();

        JLabel occupancyTitle = new JLabel("Location occupancy");
        occupancyTitle.setFont(new Font("Arial", Font.BOLD, 18));
        occupancyTitle.setForeground(Color.WHITE);
        occupancyPanel.add(occupancyTitle);
        occupancyPanel.add(Box.createVerticalStrut(15));

        List<DatabaseConnection.CityOccupancy> stats = db.getCityOccupancyStats();
        if (stats.isEmpty()) {
            JLabel emptyLabel = new JLabel("No city occupancy data available.");
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            emptyLabel.setForeground(new Color(180, 180, 180));
            occupancyPanel.add(emptyLabel);
        } else {
            for (DatabaseConnection.CityOccupancy stat : stats) {
                int totalSlots = stat.getTotalSlots();
                int occupiedSlots = stat.getOccupiedSlots();
                int vacantSlots = totalSlots - occupiedSlots;
                occupancyPanel.add(createOccupancyRow(stat.getCityName(), occupiedSlots, totalSlots, vacantSlots));
                occupancyPanel.add(Box.createVerticalStrut(15));
            }
        }

        occupancyPanel.revalidate();
        occupancyPanel.repaint();
    }

    private void loadTodayRevenue() {
        double todayRevenue = db.getTodaysRevenue();
        double serviceCharges = todayRevenue * 0.06;
        double gst = todayRevenue * 0.05;
        double totalCollected = todayRevenue + serviceCharges + gst;

        revenueTotalLabel.setText("Rs. " + String.format("%.2f", totalCollected));
        if (parkingFeesLabel != null) {
            parkingFeesLabel.setText("Rs. " + String.format("%.2f", todayRevenue));
        }
        if (serviceChargesLabel != null) {
            serviceChargesLabel.setText("Rs. " + String.format("%.2f", serviceCharges));
        }
        if (gstLabel != null) {
            gstLabel.setText("Rs. " + String.format("%.2f", gst));
        }
        if (totalIncomeLabel != null) {
            double totalIncome = db.getTotalIncomeGenerated();
            totalIncomeLabel.setText("Rs. " + String.format("%.2f", totalIncome));
        }

        if (cityRevenueContainer != null) {
            cityRevenueContainer.removeAll();
            for (City city : parkingService.getAllCities()) {
                int occupiedSlots = db.getOccupiedSlotCountByCity(city.getCityId());
                int totalSlots = db.getTotalSlotCountByCity(city.getCityId());
                int vacantSlots = totalSlots - occupiedSlots;
                int totalBookings = db.getTotalBookingCountByCity(city.getCityId());
                double cityRevenue = db.getTodayRevenueByCity(city.getCityId());
                cityRevenueContainer.add(createCityDetailRow(city.getCityName(), occupiedSlots, totalSlots, vacantSlots, totalBookings, cityRevenue));
                cityRevenueContainer.add(Box.createVerticalStrut(10));
            }
            cityRevenueContainer.revalidate();
            cityRevenueContainer.repaint();
        }
    }

    private JPanel createCityDetailRow(String cityName, int occupiedSlots, int totalSlots, int vacantSlots, int bookingCount, double revenue) {
        JPanel row = new JPanel(new BorderLayout(8, 8));
        row.setOpaque(false);

        JLabel nameLabel = new JLabel(cityName);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 13));
        nameLabel.setForeground(Color.WHITE);
        row.add(nameLabel, BorderLayout.WEST);

        JLabel statsLabel = new JLabel(String.format("Booked: %d    Vacant: %d", occupiedSlots, vacantSlots));
        statsLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statsLabel.setForeground(new Color(180, 180, 180));
        row.add(statsLabel, BorderLayout.CENTER);

        JLabel revenueLabel = new JLabel("Rs. " + String.format("%.2f", revenue));
        revenueLabel.setFont(new Font("Arial", Font.BOLD, 13));
        revenueLabel.setForeground(new Color(129, 188, 255));
        row.add(revenueLabel, BorderLayout.EAST);

        row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(70, 90, 120)));
        return row;
    }

    private JPanel createOccupancyRow(String cityName, int occupied, int total, int vacant) {
        JPanel rowPanel = new JPanel();
        rowPanel.setLayout(new BoxLayout(rowPanel, BoxLayout.Y_AXIS));
        rowPanel.setOpaque(false);
        rowPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(70, 90, 120)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel label = new JLabel(cityName);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(Color.WHITE);
        rowPanel.add(label);

        JPanel statsRow = new JPanel(new GridLayout(1, 3, 10, 0));
        statsRow.setOpaque(false);
        statsRow.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        JLabel bookedLabel = new JLabel("Booked: " + occupied);
        bookedLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        bookedLabel.setForeground(new Color(180, 180, 180));
        statsRow.add(bookedLabel);

        JLabel vacantLabel = new JLabel("Vacant: " + vacant);
        vacantLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        vacantLabel.setForeground(new Color(180, 180, 180));
        statsRow.add(vacantLabel);

        JLabel totalLabel = new JLabel("Total: " + total);
        totalLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        totalLabel.setForeground(new Color(180, 180, 180));
        statsRow.add(totalLabel);

        rowPanel.add(statsRow);

        JProgressBar progressBar = new JProgressBar(0, Math.max(total, 1));
        progressBar.setValue(occupied);
        progressBar.setStringPainted(false);
        progressBar.setForeground(occupied * 1.0 / Math.max(total, 1) > 0.7 ? new Color(255, 165, 0) : new Color(34, 139, 34));
        progressBar.setBackground(new Color(60, 70, 90));
        progressBar.setPreferredSize(new Dimension(0, 14));
        rowPanel.add(progressBar);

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

    private void loadOverviewBookings() {
        overviewTableModel.setRowCount(0);
        List<Booking> bookings = db.getActiveBookings();

        for (Booking booking : bookings) {
            User user = db.getUserById(booking.getUserId());
            City city = db.getCityById(booking.getCityId());
            String username = user != null ? user.getUsername() : "Unknown";
            String cityName = city != null ? city.getCityName() : booking.getCityId();
            Object[] row = {
                booking.getBookingId(),
                username,
                booking.getSlotId(),
                cityName,
                booking.getVehicleNumber(),
                booking.getHours() + " hrs",
                "Active"
            };
            overviewTableModel.addRow(row);
        }

        if (overviewTableModel.getRowCount() == 0) {
            overviewTableModel.addRow(new Object[]{"-", "-", "-", "-", "-", "-", "No active bookings"});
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
