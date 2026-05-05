package com.touristplanner.model;

import java.sql.Date;

public class Schedule {
    private int id;
    private int packageId;
    private int vehicleId;
    private Date startDate;
    private Date endDate;
    private String status;
    // Joined fields for display
    private String packageName;
    private String vehicleType;

    public Schedule() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPackageId() {
        return packageId;
    }

    public void setPackageId(int v) {
        this.packageId = v;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int v) {
        this.vehicleId = v;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date v) {
        this.startDate = v;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date v) {
        this.endDate = v;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String v) {
        this.status = v;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String v) {
        this.packageName = v;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String v) {
        this.vehicleType = v;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + packageName + " | " + vehicleType + " | " + startDate + " → " + endDate;
    }
}
