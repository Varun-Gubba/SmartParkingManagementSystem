package com.parking.ui;

import com.parking.models.Booking;
import com.parking.models.Notification;
import com.parking.models.User;
import com.parking.services.ParkingService;
import com.parking.util.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * User Dashboard Frame - Shows user's booking history and notifications
 */
public class UserDashboardFrame extends JFrame {
    private User currentUser;
    private DatabaseConnection db;
    private ParkingService parkingService;
    private JTable currentTable;
    private JTable pastTable;
    private JTable notificationsTable;
    private DefaultTableModel currentTableModel;
    private DefaultTableModel pastTableModel;
    private DefaultTableModel notificationsTableModel;

    public UserDashboardFrame(User user) {
        this.currentUser = user;
        this.db = DatabaseConnection.getInstance();
        this.parkingService = new ParkingService();
        initializeUI();
        loadData();
    }

    private void initializeUI() {
        setTitle("Smart Parking Management System - User Dashboard");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 240));

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("User Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JLabel userLabel = new JLabel("Welcome, " + currentUser.getUsername());
        userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);
        headerPanel.add(userLabel, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Tabbed Pane for History and Notifications
        JTabbedPane tabbedPane = new JTabbedPane();

        // Current Bookings Tab
        JPanel currentPanel = new JPanel(new BorderLayout());
        currentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel currentLabel = new JLabel("Current Bookings");
        currentLabel.setFont(new Font("Arial", Font.BOLD, 16));
        currentPanel.add(currentLabel, BorderLayout.NORTH);

        String[] currentColumns = {"Booking ID", "Slot ID", "City", "Vehicle Number", "Hours", "Total Fee", "Date", "Status"};
        currentTableModel = new DefaultTableModel(currentColumns, 0);
        currentTable = new JTable(currentTableModel);
        currentTable.setRowHeight(25);
        currentTable.setFont(new Font("Arial", Font.PLAIN, 11));

        JScrollPane currentScrollPane = new JScrollPane(currentTable);
        currentPanel.add(currentScrollPane, BorderLayout.CENTER);

        tabbedPane.addTab("Current Bookings", currentPanel);

        // Past Bookings Tab
        JPanel pastPanel = new JPanel(new BorderLayout());
        pastPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel pastLabel = new JLabel("Past Bookings");
        pastLabel.setFont(new Font("Arial", Font.BOLD, 16));
        pastPanel.add(pastLabel, BorderLayout.NORTH);

        String[] pastColumns = {"Booking ID", "Slot ID", "City", "Vehicle Number", "Hours", "Total Fee", "Date", "Status"};
        pastTableModel = new DefaultTableModel(pastColumns, 0);
        pastTable = new JTable(pastTableModel);
        pastTable.setRowHeight(25);
        pastTable.setFont(new Font("Arial", Font.PLAIN, 11));

        JScrollPane pastScrollPane = new JScrollPane(pastTable);
        pastPanel.add(pastScrollPane, BorderLayout.CENTER);

        tabbedPane.addTab("Past Bookings", pastPanel);

        // Notifications Tab
        JPanel notificationsPanel = new JPanel(new BorderLayout());
        notificationsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel notificationsLabel = new JLabel("Notifications");
        notificationsLabel.setFont(new Font("Arial", Font.BOLD, 16));
        notificationsPanel.add(notificationsLabel, BorderLayout.NORTH);

        String[] notificationsColumns = {"Type", "Message", "Date", "Action Required"};
        notificationsTableModel = new DefaultTableModel(notificationsColumns, 0);
        notificationsTable = new JTable(notificationsTableModel);
        notificationsTable.setRowHeight(25);
        notificationsTable.setFont(new Font("Arial", Font.PLAIN, 11));

        JScrollPane notificationsScrollPane = new JScrollPane(notificationsTable);
        notificationsPanel.add(notificationsScrollPane, BorderLayout.CENTER);

        tabbedPane.addTab("Notifications", notificationsPanel);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Footer Panel
        JPanel footerPanel = new JPanel();
        footerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        footerPanel.setBackground(new Color(240, 240, 240));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshButton.addActionListener(e -> loadData());
        footerPanel.add(refreshButton);

        JButton backButton = new JButton("Back to Cities");
        backButton.setFont(new Font("Arial", Font.BOLD, 12));
        backButton.setBackground(new Color(220, 20, 60));
        backButton.setForeground(Color.WHITE);
        backButton.addActionListener(e -> goBack());
        footerPanel.add(backButton);

        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadData() {
        loadBookings();
        loadNotifications();
    }

    private void loadBookings() {
        currentTableModel.setRowCount(0);
        pastTableModel.setRowCount(0);

        List<Booking> bookings = db.getBookingsByUser(currentUser.getId());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime now = LocalDateTime.now();

        for (Booking booking : bookings) {
            LocalDateTime bookingDate = LocalDateTime.parse(booking.getBookingDate(), formatter);
            LocalDateTime expiryDate = bookingDate.plusHours(booking.getHours());
            boolean isExpired = expiryDate.isBefore(now);
            boolean isActive = !isExpired && db.getSlotById(booking.getSlotId()).isOccupied();
            String status = isExpired ? "Expired" : "Active";

            Object[] row = {
                booking.getBookingId(),
                booking.getSlotId(),
                booking.getCityId(),
                booking.getVehicleNumber(),
                booking.getHours(),
                String.format("Rs. %.2f", booking.getTotalFee()),
                booking.getBookingDate(),
                status
            };

            if (isActive) {
                currentTableModel.addRow(row);
            } else {
                pastTableModel.addRow(row);
            }
        }

        if (currentTableModel.getRowCount() == 0) {
            currentTableModel.addRow(new Object[]{"-", "-", "-", "-", "-", "-", "-", "No active bookings"});
        }

        if (pastTableModel.getRowCount() == 0) {
            pastTableModel.addRow(new Object[]{"-", "-", "-", "-", "-", "-", "-", "No past bookings"});
        }
    }

    private void loadNotifications() {
        notificationsTableModel.setRowCount(0);
        List<Notification> notifications = db.getNotificationsByUser(currentUser.getId());

        for (Notification notification : notifications) {
            Object[] row = {
                notification.getType(),
                notification.getMessage(),
                notification.getCreatedAt(),
                notification.isRead() ? "Read" : "Action Required"
            };
            notificationsTableModel.addRow(row);
        }

        if (notifications.isEmpty()) {
            List<Booking> expiredBookings = db.getExpiredBookingsByUser(currentUser.getId());
            if (!expiredBookings.isEmpty()) {
                for (Booking booking : expiredBookings) {
                    Object[] row = {
                        "Expired Booking",
                        "Your booking for slot " + booking.getSlotId() + " has expired. Please vacate the slot.",
                        booking.getBookingDate(),
                        "Contact Admin"
                    };
                    notificationsTableModel.addRow(row);
                }
                return;
            }

            // Add welcome notification if no bookings or notifications
            Object[] row = {
                "Welcome",
                "Welcome to Smart Parking! Start by selecting a city to book a parking slot.",
                "Now",
                "No Action"
            };
            notificationsTableModel.addRow(row);
        }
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
}