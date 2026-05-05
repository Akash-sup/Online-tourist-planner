package com.touristplanner.service;

import com.touristplanner.dao.BookingDAO;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

public class ReportService {

    private final BookingDAO dao = new BookingDAO();

    public List<Object[]> getRevenueByPackage() {
        try {
            return dao.getRevenueByPackage();
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public List<Object[]> getVehicleEngagement() {
        try {
            return dao.getVehicleEngagement();
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public double getTotalRevenue() {
        try {
            return dao.getTotalRevenue();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
}
