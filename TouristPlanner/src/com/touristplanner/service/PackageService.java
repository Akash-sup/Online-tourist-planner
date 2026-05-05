package com.touristplanner.service;

import com.touristplanner.dao.PackageDAO;
import com.touristplanner.dao.ScheduleDAO;
import com.touristplanner.model.Package;
import com.touristplanner.model.PackageDestination;
import com.touristplanner.model.Schedule;

import java.sql.Date;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

public class PackageService {

    private final PackageDAO pkgDAO = new PackageDAO();
    private final ScheduleDAO schDAO = new ScheduleDAO();

    // ---- Packages ----
    public List<Package> getAllPackages() {
        try {
            return pkgDAO.getAll();
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public Package getPackageWithDestinations(int id) {
        try {
            return pkgDAO.getWithDestinations(id);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean addPackage(Package pkg) {
        try {
            return pkgDAO.add(pkg);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePackage(Package pkg) {
        try {
            return pkgDAO.update(pkg);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deletePackage(int id) {
        try {
            return pkgDAO.delete(id);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ---- Destinations ----
    public List<PackageDestination> getDestinations(int pkgId) {
        try {
            return pkgDAO.getDestinations(pkgId);
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public boolean addDestination(PackageDestination d) {
        try {
            return pkgDAO.addDestination(d);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteDestination(int destId) {
        try {
            return pkgDAO.deleteDestination(destId);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteAllDestinations(int pkgId) {
        try {
            return pkgDAO.deleteAllDestinations(pkgId);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ---- Schedules ----
    public List<Schedule> getAllSchedules() {
        try {
            return schDAO.getAll();
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public List<Schedule> getAvailableSchedules() {
        try {
            return schDAO.getAvailableForBooking();
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    /**
     * Schedule a package to a vehicle.
     * 
     * @return null on success, error message string on failure.
     */
    public String schedulePackage(int packageId, int vehicleId, Date start, Date end) {
        if (start.after(end))
            return "Start date must be before end date.";
        try {
            if (!schDAO.isVehicleAvailable(vehicleId, start, end, 0)) {
                return "Vehicle is already booked for the selected period!";
            }
            Schedule s = new Schedule();
            s.setPackageId(packageId);
            s.setVehicleId(vehicleId);
            s.setStartDate(start);
            s.setEndDate(end);
            s.setStatus("SCHEDULED");
            schDAO.add(s);
            return null; // success
        } catch (SQLException e) {
            e.printStackTrace();
            return "Database error: " + e.getMessage();
        }
    }
}
