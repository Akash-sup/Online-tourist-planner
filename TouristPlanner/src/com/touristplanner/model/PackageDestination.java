package com.touristplanner.model;

public class PackageDestination {
    private int id;
    private int packageId;
    private String destinationName;
    private String noOfDaysNights;

    public PackageDestination() {
    }

    public PackageDestination(int id, int packageId, String destinationName, String noOfDaysNights) {
        this.id = id;
        this.packageId = packageId;
        this.destinationName = destinationName;
        this.noOfDaysNights = noOfDaysNights;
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

    public String getDestinationName() {
        return destinationName;
    }

    public void setDestinationName(String v) {
        this.destinationName = v;
    }

    public String getNoOfDaysNights() {
        return noOfDaysNights;
    }

    public void setNoOfDaysNights(String v) {
        this.noOfDaysNights = v;
    }

    @Override
    public String toString() {
        return destinationName + " (" + noOfDaysNights + ")";
    }
}
