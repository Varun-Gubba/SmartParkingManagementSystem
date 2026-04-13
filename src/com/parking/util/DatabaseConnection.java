package com.parking.util;

import com.parking.models.City;
import com.parking.models.Notification;
import com.parking.models.Slot;
import com.parking.models.User;
import com.parking.models.Booking;

import java.sql.*;
import java.util.*;

/**
 * MySQL Database Connection for Smart Parking Management System
 * Uses JDBC to connect to MySQL database
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private static final String URL = "jdbc:mysql://localhost:3306/parking_system";
    private static final String USER = System.getenv().getOrDefault("DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "Varun@123");
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    private Connection connection;

    private DatabaseConnection() {
        try {
            Class.forName(DRIVER);
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            connection.setAutoCommit(true);
            System.out.println("Connected to MySQL Database successfully!");
            seedDefaultAdminIfEmpty();
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            System.err.println("Please download mysql-connector-java JAR and add to lib folder");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Failed to connect to MySQL Database!");
            System.err.println("Make sure MySQL is running and database 'parking_system' exists");
            e.printStackTrace();
        }
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public boolean isConnected() {
        return connection != null;
    }

    // User methods
    public User getUserByUsername(String username) {
        String query = "SELECT * FROM users WHERE username = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, username);
            System.out.println("Checking if username exists: " + username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                System.out.println("Username " + username + " already exists");
                return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password"), rs.getString("role"));
            } else {
                System.out.println("Username " + username + " is available");
            }
        } catch (SQLException e) {
            System.err.println("Error checking username: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public User addUser(User user) {
        String query = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole());
            System.out.println("Attempting to insert user: " + user.getUsername());
            int rowsInserted = stmt.executeUpdate();
            System.out.println("Rows inserted: " + rowsInserted);
            if (rowsInserted > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    user.setId(generatedId);
                    System.out.println("User inserted successfully with ID: " + generatedId);
                    return user;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error inserting user: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public User getUserById(int userId) {
        String query = "SELECT * FROM users WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password"), rs.getString("role"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Admin methods
    public User getAdminByUsername(String username) {
        String query = "SELECT * FROM admins WHERE username = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password"), "admin");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public User addAdmin(User admin) {
        String query = "INSERT INTO admins (username, password) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, admin.getUsername());
            stmt.setString(2, admin.getPassword());
            int rowsInserted = stmt.executeUpdate();
            if (rowsInserted > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    admin.setId(generatedKeys.getInt(1));
                }
                return admin;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public int getAdminCount() {
        String query = "SELECT COUNT(*) as count FROM admins";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private void seedDefaultAdminIfEmpty() {
        if (getAdminCount() == 0) {
            User defaultAdmin = new User("admin", "admin123", "admin");
            addAdmin(defaultAdmin);
            System.out.println("Seeded default admin: admin / admin123");
        }
    }

    // City methods
    public Collection<City> getAllCities() {
        List<City> cities = new ArrayList<>();
        String query = "SELECT * FROM cities";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                City city = new City(
                        rs.getString("city_id"),
                        rs.getString("city_name"),
                        rs.getDouble("hourly_rate"),
                        rs.getInt("total_slots")
                );
                cities.add(city);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cities;
    }

    public City getCityById(String cityId) {
        String query = "SELECT * FROM cities WHERE city_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, cityId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new City(
                        rs.getString("city_id"),
                        rs.getString("city_name"),
                        rs.getDouble("hourly_rate"),
                        rs.getInt("total_slots")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Slot methods
    public List<Slot> getSlotsByCity(String cityId) {
        List<Slot> slots = new ArrayList<>();
        String query = "SELECT * FROM parking_slots WHERE city_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, cityId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Slot slot = new Slot(
                        rs.getString("slot_id"),
                        rs.getString("city_id"),
                        rs.getBoolean("is_occupied")
                );
                slot.setVehicleNumber(rs.getString("vehicle_number") != null ? rs.getString("vehicle_number") : "");
                slots.add(slot);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return slots;
    }

    public int getVacantSlotCount(String cityId) {
        String query = "SELECT COUNT(*) as count FROM parking_slots WHERE city_id = ? AND is_occupied = FALSE";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, cityId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public static class CityOccupancy {
        private final String cityId;
        private final String cityName;
        private final int totalSlots;
        private final int occupiedSlots;

        public CityOccupancy(String cityId, String cityName, int totalSlots, int occupiedSlots) {
            this.cityId = cityId;
            this.cityName = cityName;
            this.totalSlots = totalSlots;
            this.occupiedSlots = occupiedSlots;
        }

        public String getCityId() {
            return cityId;
        }

        public String getCityName() {
            return cityName;
        }

        public int getTotalSlots() {
            return totalSlots;
        }

        public int getOccupiedSlots() {
            return occupiedSlots;
        }
    }

    public List<CityOccupancy> getCityOccupancyStats() {
        List<CityOccupancy> stats = new ArrayList<>();
        String query = "SELECT c.city_id, c.city_name, COUNT(ps.slot_id) AS total_slots, " +
                       "SUM(ps.is_occupied) AS occupied_slots " +
                       "FROM cities c " +
                       "LEFT JOIN parking_slots ps ON ps.city_id = c.city_id " +
                       "GROUP BY c.city_id, c.city_name";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                stats.add(new CityOccupancy(
                        rs.getString("city_id"),
                        rs.getString("city_name"),
                        rs.getInt("total_slots"),
                        rs.getInt("occupied_slots")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }

    public int getActiveBookingCountByCity(String cityId) {
        String query = "SELECT COUNT(*) as count FROM bookings b " +
                       "JOIN parking_slots p ON b.slot_id = p.slot_id " +
                       "WHERE b.city_id = ? AND p.is_occupied = TRUE " +
                       "AND TIMESTAMPADD(HOUR, b.hours, b.booking_date) >= NOW()";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, cityId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getTotalSlotCount() {
        String query = "SELECT COUNT(*) as count FROM parking_slots";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getOccupiedSlotCount() {
        String query = "SELECT COUNT(*) as count FROM parking_slots WHERE is_occupied = TRUE";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getOccupiedSlotCountByCity(String cityId) {
        String query = "SELECT COUNT(*) as count FROM parking_slots WHERE city_id = ? AND is_occupied = TRUE";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, cityId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getTotalSlotCountByCity(String cityId) {
        String query = "SELECT COUNT(*) as count FROM parking_slots WHERE city_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, cityId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getTotalBookingCountByCity(String cityId) {
        String query = "SELECT COUNT(*) as count FROM bookings WHERE city_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, cityId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double getTodaysRevenue() {
        String query = "SELECT IFNULL(SUM(total_fee), 0) as revenue FROM bookings WHERE DATE(booking_date) = CURDATE()";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            if (rs.next()) {
                return rs.getDouble("revenue");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double getTodayRevenueByCity(String cityId) {
        String query = "SELECT IFNULL(SUM(total_fee), 0) as revenue FROM bookings WHERE city_id = ? AND DATE(booking_date) = CURDATE()";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, cityId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("revenue");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double getTotalIncomeGenerated() {
        String query = "SELECT IFNULL(SUM(total_fee), 0) as revenue FROM bookings";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            if (rs.next()) {
                return rs.getDouble("revenue");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public Slot getSlotById(String slotId) {
        String query = "SELECT * FROM parking_slots WHERE slot_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, slotId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Slot slot = new Slot(
                        rs.getString("slot_id"),
                        rs.getString("city_id"),
                        rs.getBoolean("is_occupied")
                );
                slot.setVehicleNumber(rs.getString("vehicle_number") != null ? rs.getString("vehicle_number") : "");
                return slot;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean bookSlot(String slotId, String vehicleNumber) {
        String query = "UPDATE parking_slots SET is_occupied = TRUE, vehicle_number = ? WHERE slot_id = ? AND is_occupied = FALSE";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, vehicleNumber);
            stmt.setString(2, slotId);
            int rowsUpdated = stmt.executeUpdate();
            System.out.println("Slot booking update rows=" + rowsUpdated + " for slotId=" + slotId);
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.err.println("Error booking slot " + slotId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean saveBookingTransaction(Booking booking) {
        String updateSlotQuery = "UPDATE parking_slots SET is_occupied = TRUE, vehicle_number = ? WHERE slot_id = ? AND is_occupied = FALSE";
        String insertBookingQuery = "INSERT INTO bookings (booking_id, user_id, slot_id, city_id, vehicle_number, hours, total_fee, booking_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        boolean initialAutoCommit = true;
        try {
            initialAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try (PreparedStatement slotStmt = connection.prepareStatement(updateSlotQuery)) {
                slotStmt.setString(1, booking.getVehicleNumber());
                slotStmt.setString(2, booking.getSlotId());
                int slotRows = slotStmt.executeUpdate();
                if (slotRows == 0) {
                    connection.rollback();
                    System.err.println("Failed to reserve slot in transaction: " + booking.getSlotId());
                    return false;
                }
            }

            try (PreparedStatement bookingStmt = connection.prepareStatement(insertBookingQuery)) {
                bookingStmt.setString(1, booking.getBookingId());
                bookingStmt.setInt(2, booking.getUserId());
                bookingStmt.setString(3, booking.getSlotId());
                bookingStmt.setString(4, booking.getCityId());
                bookingStmt.setString(5, booking.getVehicleNumber());
                bookingStmt.setInt(6, booking.getHours());
                bookingStmt.setDouble(7, booking.getTotalFee());
                bookingStmt.setString(8, booking.getBookingDate());
                int rowsInserted = bookingStmt.executeUpdate();
                if (rowsInserted == 0) {
                    connection.rollback();
                    System.err.println("Failed to insert booking record in transaction: " + booking.getBookingId());
                    return false;
                }
            }

            connection.commit();
            System.out.println("Booking transaction committed for bookingId=" + booking.getBookingId());
            return true;
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            System.err.println("Error saving booking transaction for " + booking.getBookingId() + ": " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                connection.setAutoCommit(initialAutoCommit);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    public void releaseSlot(String slotId) {
        String query = "UPDATE parking_slots SET is_occupied = FALSE, vehicle_number = NULL WHERE slot_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, slotId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error releasing slot " + slotId + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Booking methods
    public boolean addBooking(Booking booking) {
        String query = "INSERT INTO bookings (booking_id, user_id, slot_id, city_id, vehicle_number, hours, total_fee, booking_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, booking.getBookingId());
            stmt.setInt(2, booking.getUserId());
            stmt.setString(3, booking.getSlotId());
            stmt.setString(4, booking.getCityId());
            stmt.setString(5, booking.getVehicleNumber());
            stmt.setInt(6, booking.getHours());
            stmt.setDouble(7, booking.getTotalFee());
            stmt.setString(8, booking.getBookingDate());
            int rowsInserted = stmt.executeUpdate();
            System.out.println("Booking insert rows=" + rowsInserted + " for bookingId=" + booking.getBookingId());
            return rowsInserted > 0;
        } catch (SQLException e) {
            System.err.println("Error inserting booking " + booking.getBookingId() + ": " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        String query = "SELECT * FROM bookings";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                Booking booking = new Booking(
                        rs.getString("booking_id"),
                        rs.getInt("user_id"),
                        rs.getString("slot_id"),
                        rs.getString("city_id"),
                        rs.getString("vehicle_number"),
                        rs.getInt("hours"),
                        rs.getDouble("total_fee"),
                        rs.getString("booking_date")
                );
                bookings.add(booking);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    public boolean addNotification(Notification notification) {
        String query = "INSERT INTO notifications (user_id, booking_id, type, message, created_at, is_read) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, notification.getUserId());
            stmt.setString(2, notification.getBookingId());
            stmt.setString(3, notification.getType());
            stmt.setString(4, notification.getMessage());
            stmt.setString(5, notification.getCreatedAt());
            stmt.setBoolean(6, notification.isRead());
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Notification> getNotificationsByUser(int userId) {
        List<Notification> notifications = new ArrayList<>();
        String query = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                notifications.add(new Notification(
                        rs.getInt("notification_id"),
                        rs.getInt("user_id"),
                        rs.getString("booking_id"),
                        rs.getString("type"),
                        rs.getString("message"),
                        rs.getString("created_at"),
                        rs.getBoolean("is_read")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return notifications;
    }

    public List<Booking> getBookingsByCity(String cityId) {
        List<Booking> bookings = new ArrayList<>();
        String query = "SELECT * FROM bookings WHERE city_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, cityId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Booking booking = new Booking(
                        rs.getString("booking_id"),
                        rs.getInt("user_id"),
                        rs.getString("slot_id"),
                        rs.getString("city_id"),
                        rs.getString("vehicle_number"),
                        rs.getInt("hours"),
                        rs.getDouble("total_fee"),
                        rs.getString("booking_date")
                );
                bookings.add(booking);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    public int getTotalUsersCount() {
        String query = "SELECT COUNT(*) as count FROM users";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double getRevenueForToday() {
        String query = "SELECT SUM(total_fee) as revenue FROM bookings WHERE DATE(booking_date) = CURDATE()";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            if (rs.next()) {
                return rs.getDouble("revenue");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<Booking> getExpiredBookings() {
        List<Booking> expiredBookings = new ArrayList<>();
        String query = "SELECT * FROM bookings WHERE TIMESTAMPADD(HOUR, hours, booking_date) < NOW() AND slot_id IN (SELECT slot_id FROM parking_slots WHERE is_occupied = TRUE)";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                Booking booking = new Booking(
                        rs.getString("booking_id"),
                        rs.getInt("user_id"),
                        rs.getString("slot_id"),
                        rs.getString("city_id"),
                        rs.getString("vehicle_number"),
                        rs.getInt("hours"),
                        rs.getDouble("total_fee"),
                        rs.getString("booking_date")
                );
                expiredBookings.add(booking);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return expiredBookings;
    }

    public List<Booking> getActiveBookings() {
        List<Booking> activeBookings = new ArrayList<>();
        String query = "SELECT * FROM bookings WHERE TIMESTAMPADD(HOUR, hours, booking_date) >= NOW() " +
                       "AND slot_id IN (SELECT slot_id FROM parking_slots WHERE is_occupied = TRUE) " +
                       "ORDER BY booking_date DESC";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                Booking booking = new Booking(
                        rs.getString("booking_id"),
                        rs.getInt("user_id"),
                        rs.getString("slot_id"),
                        rs.getString("city_id"),
                        rs.getString("vehicle_number"),
                        rs.getInt("hours"),
                        rs.getDouble("total_fee"),
                        rs.getString("booking_date")
                );
                activeBookings.add(booking);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return activeBookings;
    }

    public List<Booking> getBookingsByUser(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String query = "SELECT * FROM bookings WHERE user_id = ? ORDER BY booking_date DESC";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Booking booking = new Booking(
                        rs.getString("booking_id"),
                        rs.getInt("user_id"),
                        rs.getString("slot_id"),
                        rs.getString("city_id"),
                        rs.getString("vehicle_number"),
                        rs.getInt("hours"),
                        rs.getDouble("total_fee"),
                        rs.getString("booking_date")
                );
                bookings.add(booking);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    public List<Booking> getActiveBookingsByUser(int userId) {
        List<Booking> activeBookings = new ArrayList<>();
        String query = "SELECT b.* FROM bookings b " +
                       "JOIN parking_slots p ON b.slot_id = p.slot_id " +
                       "WHERE b.user_id = ? " +
                       "AND TIMESTAMPADD(HOUR, b.hours, b.booking_date) >= NOW() " +
                       "AND p.is_occupied = TRUE " +
                       "ORDER BY b.booking_date DESC";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Booking booking = new Booking(
                        rs.getString("booking_id"),
                        rs.getInt("user_id"),
                        rs.getString("slot_id"),
                        rs.getString("city_id"),
                        rs.getString("vehicle_number"),
                        rs.getInt("hours"),
                        rs.getDouble("total_fee"),
                        rs.getString("booking_date")
                );
                activeBookings.add(booking);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return activeBookings;
    }

    public List<Booking> getPastBookingsByUser(int userId) {
        List<Booking> pastBookings = new ArrayList<>();
        String query = "SELECT b.* FROM bookings b " +
                       "LEFT JOIN parking_slots p ON b.slot_id = p.slot_id " +
                       "WHERE b.user_id = ? " +
                       "AND (TIMESTAMPADD(HOUR, b.hours, b.booking_date) < NOW() OR p.is_occupied = FALSE) " +
                       "ORDER BY b.booking_date DESC";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Booking booking = new Booking(
                        rs.getString("booking_id"),
                        rs.getInt("user_id"),
                        rs.getString("slot_id"),
                        rs.getString("city_id"),
                        rs.getString("vehicle_number"),
                        rs.getInt("hours"),
                        rs.getDouble("total_fee"),
                        rs.getString("booking_date")
                );
                pastBookings.add(booking);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return pastBookings;
    }

    public List<Booking> getExpiredBookingsByUser(int userId) {
        List<Booking> expiredBookings = new ArrayList<>();
        String query = "SELECT * FROM bookings WHERE user_id = ? AND TIMESTAMPADD(HOUR, hours, booking_date) < NOW() AND slot_id IN (SELECT slot_id FROM parking_slots WHERE is_occupied = TRUE)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Booking booking = new Booking(
                        rs.getString("booking_id"),
                        rs.getInt("user_id"),
                        rs.getString("slot_id"),
                        rs.getString("city_id"),
                        rs.getString("vehicle_number"),
                        rs.getInt("hours"),
                        rs.getDouble("total_fee"),
                        rs.getString("booking_date")
                );
                expiredBookings.add(booking);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return expiredBookings;
    }
}
