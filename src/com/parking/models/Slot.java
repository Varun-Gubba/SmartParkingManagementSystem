package com.parking.models;

public class Slot {
    private String slotId;
    private String cityId;
    private boolean occupied;
    private String vehicleNumber;

    public Slot(String slotId, String cityId, boolean occupied) {
        this.slotId = slotId;
        this.cityId = cityId;
        this.occupied = occupied;
        this.vehicleNumber = "";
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

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    @Override
    public String toString() {
        return "Slot{" +
                "slotId='" + slotId + '\'' +
                ", occupied=" + occupied +
                ", vehicleNumber='" + vehicleNumber + '\'' +
                '}';
    }
}
