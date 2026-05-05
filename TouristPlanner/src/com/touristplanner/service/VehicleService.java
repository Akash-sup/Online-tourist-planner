package com.touristplanner.service;

import com.touristplanner.dao.VehicleDAO;
import com.touristplanner.model.Vehicle;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

public class VehicleService {

    private final VehicleDAO dao = new VehicleDAO();

    public List<Vehicle> getAllVehicles() {
        try {
            return dao.getAll();
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public boolean addVehicle(Vehicle v) {
        try {
            return dao.add(v);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateVehicle(Vehicle v) {
        try {
            return dao.update(v);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteVehicle(int id) {
        try {
            return dao.delete(id);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
