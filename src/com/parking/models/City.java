package com.parking.models;

public class City {
    private String cityId;
    private String cityName;
    private double hourlyRate;
    private int totalSlots;

    public City(String cityId, String cityName, double hourlyRate, int totalSlots) {
        this.cityId = cityId;
        this.cityName = cityName;
        this.hourlyRate = hourlyRate;
        this.totalSlots = totalSlots;
    }

    public String getCityId() {
        return cityId;
    }

    public void setCityId(String cityId) {
        this.cityId = cityId;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public int getTotalSlots() {
        return totalSlots;
    }

    public void setTotalSlots(int totalSlots) {
        this.totalSlots = totalSlots;
    }

    @Override
    public String toString() {
        return cityName;
    }
}
