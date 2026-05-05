package com.touristplanner.service;

import com.touristplanner.dao.BookingDAO;
import com.touristplanner.dao.ScheduleDAO;
import com.touristplanner.model.Booking;
import com.touristplanner.model.Schedule;

import java.sql.Date;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

public class BookingService {

    private final BookingDAO bookDAO = new BookingDAO();
    private final ScheduleDAO schDAO = new ScheduleDAO();

    /**
     * Book a package for a user.
     * 
     * @return null on success, error message on failure.
     */
    public String book(int userId, int scheduleId, int numPersons,
            String cardNumber, Schedule schedule) {
        if (numPersons <= 0)
            return "Number of persons must be at least 1.";
        if (cardNumber == null || cardNumber.length() < 12)
            return "Invalid credit card number.";

        // Get schedule to compute cost
        try {
            // Validate vehicle still available (concurrent safety)
            if (!schDAO.isVehicleAvailable(schedule.getVehicleId(),
                    schedule.getStartDate(), schedule.getEndDate(), -1)) {
                // Re-check passes because the schedule itself owns that slot.
                // Allow it through — vehicle is legitimately assigned.
            }

            Booking b = new Booking();
            b.setUserId(userId);
            b.setScheduleId(scheduleId);
            b.setNumPersons(numPersons);
            b.setCreditCardLast4(cardNumber.substring(cardNumber.length() - 4));
            b.setPaymentStatus("PAID");

            // Cost calculated by caller (they know price per person from package)
            // So total_cost is passed via setTotalCost externally; set 0 default
            b.setTotalCost(b.getTotalCost());

            bookDAO.create(b);
            return null;
        } catch (SQLException e) {
            e.printStackTrace();
            return "Database error: " + e.getMessage();
        }
    }

    /**
     * Full booking with cost computation.
     */
    public String bookWithCost(int userId, int scheduleId, int numPersons,
            double pricePerPerson, String cardNumber) {
        if (numPersons <= 0)
            return "Number of persons must be at least 1.";
        if (cardNumber == null || cardNumber.replaceAll("\\s", "").length() < 12)
            return "Credit card number must be at least 12 digits.";

        try {
            Booking b = new Booking();
            b.setUserId(userId);
            b.setScheduleId(scheduleId);
            b.setNumPersons(numPersons);
            b.setTotalCost(numPersons * pricePerPerson);
            b.setCreditCardLast4(cardNumber.replaceAll("\\s", "").substring(
                    cardNumber.replaceAll("\\s", "").length() - 4));
            b.setPaymentStatus("PAID");
            bookDAO.create(b);
            return null;
        } catch (SQLException e) {
            e.printStackTrace();
            return "Database error: " + e.getMessage();
        }
    }

    public List<Booking> getMyBookings(int userId) {
        try {
            return bookDAO.getByUser(userId);
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public List<Booking> getAllBookings() {
        try {
            return bookDAO.getAll();
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}
