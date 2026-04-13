package com.parking.services;

import com.parking.models.Booking;
import com.parking.models.City;
import com.parking.models.Slot;
import com.parking.util.DatabaseConnection;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Parking Service for calculating fees and managing bookings
 */
public class ParkingService {
    private DatabaseConnection db;

    public ParkingService() {
        this.db = DatabaseConnection.getInstance();
    }

    /**
     * Calculate parking fee based on hours and hourly rate
     */
    public double calculateFee(String cityId, int hours) {
        City city = db.getCityById(cityId);
        if (city != null) {
            return city.getHourlyRate() * hours;
        }
        return 0;
    }

    /**
     * Get available slots for a city
     */
    public List<Slot> getAvailableSlots(String cityId) {
        List<Slot> allSlots = db.getSlotsByCity(cityId);
        List<Slot> availableSlots = new ArrayList<>();
        
        for (Slot slot : allSlots) {
            if (!slot.isOccupied()) {
                availableSlots.add(slot);
            }
        }
        
        return availableSlots;
    }

    /**
     * Get all cities available for parking
     */
    public List<City> getAllCities() {
        return new ArrayList<>(db.getAllCities());
    }

    /**
     * Get occupied slots for a city
     */
    public List<Slot> getOccupiedSlots(String cityId) {
        List<Slot> allSlots = db.getSlotsByCity(cityId);
        List<Slot> occupiedSlots = new ArrayList<>();
        
        for (Slot slot : allSlots) {
            if (slot.isOccupied()) {
                occupiedSlots.add(slot);
            }
        }
        
        return occupiedSlots;
    }

    /**
     * Get all slots for a city
     */
    public List<Slot> getAllSlots(String cityId) {
        return db.getSlotsByCity(cityId);
    }

    /**
     * Book a parking slot
     */
    public Booking bookSlot(int userId, String slotId, String cityId, String vehicleNumber, int hours) {
        Slot slot = db.getSlotById(slotId);
        
        if (slot == null || slot.isOccupied()) {
            return null; // Slot not available
        }

        // Book the slot and save booking in a single transactional operation
        String bookingId = generateBookingId();
        double totalFee = calculateFee(cityId, hours);
        String bookingDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        Booking booking = new Booking(bookingId, userId, slotId, cityId, vehicleNumber, hours, totalFee, bookingDate);

        boolean bookingSaved = db.saveBookingTransaction(booking);
        if (!bookingSaved) {
            System.err.println("Booking transaction failed for bookingId=" + bookingId);
            return null;
        }

        return booking;
    }

    /**
     * Calculate overdue fees for extra hours past the booking duration.
     */
    public double calculateOverdueFee(String cityId, long overdueHours) {
        City city = db.getCityById(cityId);
        if (city == null || overdueHours <= 0) {
            return 0;
        }

        double rate = city.getHourlyRate();
        double surchargeMultiplier = 1.2; // 20% penalty on overdue hours
        return Math.round(rate * overdueHours * surchargeMultiplier * 100.0) / 100.0;
    }

    /**
     * Release a parking slot
     */
    public void releaseSlot(String slotId) {
        db.releaseSlot(slotId);
    }

    /**
     * Get vacancy count for a city
     */
    public int getVacancyCount(String cityId) {
        return db.getVacantSlotCount(cityId);
    }

    /**
     * Generate unique booking ID
     */
    private String generateBookingId() {
        return "BK" + System.currentTimeMillis();
    }
}
