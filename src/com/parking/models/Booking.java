package com.parking.models;

public class Booking {
    private String bookingId;
    private int userId;
    private String slotId;
    private String cityId;
    private String vehicleNumber;
    private int hours;
    private double totalFee;
    private String bookingDate;

    public Booking(String bookingId, int userId, String slotId, String cityId, String vehicleNumber, 
                   int hours, double totalFee, String bookingDate) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.slotId = slotId;
        this.cityId = cityId;
        this.vehicleNumber = vehicleNumber;
        this.hours = hours;
        this.totalFee = totalFee;
        this.bookingDate = bookingDate;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getSlotId() {
        return slotId;
    }

    public void setSlotId(String slotId) {
        this.slotId = slotId;
    }

    public String getCityId() {
        return cityId;
    }

    public void setCityId(String cityId) {
        this.cityId = cityId;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public int getHours() {
        return hours;
    }

    public void setHours(int hours) {
        this.hours = hours;
    }

    public double getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(double totalFee) {
        this.totalFee = totalFee;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(String bookingDate) {
        this.bookingDate = bookingDate;
    }

    @Override
    public String toString() {
        return "Booking{" +
                "bookingId='" + bookingId + '\'' +
                ", vehicleNumber='" + vehicleNumber + '\'' +
                ", hours=" + hours +
                ", totalFee=" + totalFee +
                '}';
    }
}
