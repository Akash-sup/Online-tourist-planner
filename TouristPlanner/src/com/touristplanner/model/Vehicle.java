package com.touristplanner.model;

public class Vehicle {
    private int id;
    private String vehicleType;
    private int capacity;
    private double mileage;
    private double chargePerKm;
    private double miscCharges;

    public Vehicle() {
    }

    public Vehicle(int id, String vehicleType, int capacity, double mileage, double chargePerKm, double miscCharges) {
        this.id = id;
        this.vehicleType = vehicleType;
        this.capacity = capacity;
        this.mileage = mileage;
        this.chargePerKm = chargePerKm;
        this.miscCharges = miscCharges;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String v) {
        this.vehicleType = v;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int v) {
        this.capacity = v;
    }

    public double getMileage() {
        return mileage;
    }

    public void setMileage(double v) {
        this.mileage = v;
    }

    public double getChargePerKm() {
        return chargePerKm;
    }

    public void setChargePerKm(double v) {
        this.chargePerKm = v;
    }

    public double getMiscCharges() {
        return miscCharges;
    }

    public void setMiscCharges(double v) {
        this.miscCharges = v;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + vehicleType + " | Cap: " + capacity + " | ₹" + chargePerKm + "/km";
    }
}
