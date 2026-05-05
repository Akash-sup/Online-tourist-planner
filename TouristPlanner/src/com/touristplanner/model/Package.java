package com.touristplanner.model;

import java.util.ArrayList;
import java.util.List;

public class Package {
    private int id;
    private String name;
    private int capacity;
    private String foodDetails;
    private String accommodation;
    private String sightseeing;
    private double pricePerPerson;
    private String status;
    private List<PackageDestination> destinations = new ArrayList<>();

    public Package() {
    }

    public Package(int id, String name, int capacity, String foodDetails,
            String accommodation, String sightseeing, double pricePerPerson, String status) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.foodDetails = foodDetails;
        this.accommodation = accommodation;
        this.sightseeing = sightseeing;
        this.pricePerPerson = pricePerPerson;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String v) {
        this.name = v;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int v) {
        this.capacity = v;
    }

    public String getFoodDetails() {
        return foodDetails;
    }

    public void setFoodDetails(String v) {
        this.foodDetails = v;
    }

    public String getAccommodation() {
        return accommodation;
    }

    public void setAccommodation(String v) {
        this.accommodation = v;
    }

    public String getSightseeing() {
        return sightseeing;
    }

    public void setSightseeing(String v) {
        this.sightseeing = v;
    }

    public double getPricePerPerson() {
        return pricePerPerson;
    }

    public void setPricePerPerson(double v) {
        this.pricePerPerson = v;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String v) {
        this.status = v;
    }

    public List<PackageDestination> getDestinations() {
        return destinations;
    }

    public void setDestinations(List<PackageDestination> destinations) {
        this.destinations = destinations;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + name + " | ₹" + pricePerPerson + "/person";
    }
}
