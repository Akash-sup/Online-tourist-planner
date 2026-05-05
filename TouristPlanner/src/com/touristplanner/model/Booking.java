package com.touristplanner.model;

import java.sql.Timestamp;

public class Booking {
    private int id;
    private int userId;
    private int scheduleId;
    private int numPersons;
    private double totalCost;
    private String paymentStatus;
    private String creditCardLast4;
    private Timestamp bookedAt;
    // Joined fields
    private String packageName;
    private String username;
    private String startDate;
    private String endDate;

    public Booking() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int v) {
        this.userId = v;
    }

    public int getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(int v) {
        this.scheduleId = v;
    }

    public int getNumPersons() {
        return numPersons;
    }

    public void setNumPersons(int v) {
        this.numPersons = v;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double v) {
        this.totalCost = v;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String v) {
        this.paymentStatus = v;
    }

    public String getCreditCardLast4() {
        return creditCardLast4;
    }

    public void setCreditCardLast4(String v) {
        this.creditCardLast4 = v;
    }

    public Timestamp getBookedAt() {
        return bookedAt;
    }

    public void setBookedAt(Timestamp v) {
        this.bookedAt = v;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String v) {
        this.packageName = v;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String v) {
        this.username = v;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String v) {
        this.startDate = v;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String v) {
        this.endDate = v;
    }
}
