package Controller;

import Algorithm.RentalAlgorithms;
import Model.CarManager;
import Model.CustomerManager;
import Model.RentalManager;
import database.DataBaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RentalController {

    // Late penalty rate: 1.5x of the vehicle's daily rate per overdue day
    public static final double LATE_PENALTY_MULTIPLIER = 1.5;

    private String lastError = "";
    private String lastReturnSummary = "";

    public String getLastError() {
        return lastError;
    }

    public String getLastReturnSummary() {
        return lastReturnSummary;
    }

    // CREATE RENTAL (Default Unpaid)
    public boolean createRental(int customerId, int carId, Date rentalDate, Date returnDate) {
        return createRental(customerId, carId, rentalDate, returnDate, "Cash", "Unpaid");
    }

    // CREATE RENTAL WITH PAYMENT STATUS (Paid / Unpaid)
    public boolean createRental(int customerId, int carId, Date rentalDate, Date returnDate,
                                String paymentMethod, String paymentStatus) {
        RentalManager rental = new RentalManager(customerId, carId, rentalDate, returnDate);
        return createRental(rental, paymentMethod, paymentStatus);
    }

    // Transactional: checks 1-car-per-customer limit + inserts rental + inserts payment + marks car 'Rented'
    public boolean createRental(RentalManager rental, String paymentMethod, String paymentStatus) {
        lastError = "";

        String normalizedStatus = "Paid".equalsIgnoreCase(paymentStatus) ? "Paid" : "Unpaid";
        String normalizedMethod = (paymentMethod == null || paymentMethod.trim().isEmpty())
                ? "Cash"
                : paymentMethod.trim();

        String checkCustomerSql = "SELECT COUNT(*) FROM rentals WHERE customer_id = ? AND status = 'Active'";
        String findCarSql = "SELECT daily_rate, status FROM cars WHERE car_id = ?";
        String insertRentalSql = "INSERT INTO rentals "
                + "(customer_id, car_id, rental_date, return_date, total_amount, status) "
                + "VALUES (?, ?, ?, ?, ?, 'Active')";
        String insertPaymentSql = "INSERT INTO payments "
                + "(rental_id, amount, payment_date, payment_method, payment_status) "
                + "VALUES (?, ?, NOW(), ?, ?)";
        String updateCarSql = "UPDATE cars SET status = 'Rented' WHERE car_id = ?";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) {
                lastError = "Database connection failed.";
                return false;
            }

            conn.setAutoCommit(false);

            try {
                // Rule: 1 person can only rent 1 car at a time
                try (PreparedStatement pstCheckCustomer = conn.prepareStatement(checkCustomerSql)) {
                    pstCheckCustomer.setInt(1, rental.getCustomerId());
                    try (ResultSet rsCust = pstCheckCustomer.executeQuery()) {
                        if (rsCust.next() && rsCust.getInt(1) > 0) {
                            conn.rollback();
                            lastError = "This customer already has an active rental.\n"
                                      + "They must return their rented car before renting again.";
                            return false;
                        }
                    }
                }

                double dailyRate;
                try (PreparedStatement pstCar = conn.prepareStatement(findCarSql)) {
                    pstCar.setInt(1, rental.getCarId());
                    try (ResultSet rs = pstCar.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            lastError = "Selected vehicle was not found.";
                            return false;
                        }
                        String status = rs.getString("status");
                        if (!"Available".equalsIgnoreCase(status)) {
                            conn.rollback();
                            lastError = "Selected vehicle is currently " + status + ".";
                            return false;
                        }
                        dailyRate = rs.getDouble("daily_rate");
                    }
                }

                long days = ChronoUnit.DAYS.between(
                    rental.getRentalDate().toLocalDate(),
                    rental.getReturnDate().toLocalDate()
                );
                if (days <= 0) {
                    days = 1;
                }
                double totalAmount = days * dailyRate;
                rental.setTotalAmount(totalAmount);

                int generatedRentalId;
                try (PreparedStatement pstInsert = conn.prepareStatement(
                        insertRentalSql, Statement.RETURN_GENERATED_KEYS)) {
                    pstInsert.setInt(1, rental.getCustomerId());
                    pstInsert.setInt(2, rental.getCarId());
                    pstInsert.setDate(3, rental.getRentalDate());
                    pstInsert.setDate(4, rental.getReturnDate());
                    pstInsert.setDouble(5, rental.getTotalAmount());
                    pstInsert.executeUpdate();

                    try (ResultSet keys = pstInsert.getGeneratedKeys()) {
                        if (!keys.next()) {
                            conn.rollback();
                            lastError = "Could not retrieve the new rental ID.";
                            return false;
                        }
                        generatedRentalId = keys.getInt(1);
                    }
                }

                try (PreparedStatement pstPayment = conn.prepareStatement(insertPaymentSql)) {
                    pstPayment.setInt(1, generatedRentalId);
                    pstPayment.setDouble(2, rental.getTotalAmount());
                    pstPayment.setString(3, normalizedMethod);
                    pstPayment.setString(4, normalizedStatus);
                    pstPayment.executeUpdate();
                }

                try (PreparedStatement pstUpdate = conn.prepareStatement(updateCarSql)) {
                    pstUpdate.setInt(1, rental.getCarId());
                    pstUpdate.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException ex) {
                conn.rollback();
                lastError = ex.getMessage();
                ex.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            lastError = e.getMessage();
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Previews return amounts and unpaid balance before completing a return.
     * Returns double[]:
     * [0] overdueDays
     * [1] penaltyAmount
     * [2] originalTotal
     * [3] updatedTotal
     * [4] existingUnpaidAmount
     * [5] totalUnpaidDue (existingUnpaidAmount + penaltyAmount)
     */
    public double[] getReturnDetails(int rentalId) {
        String sql = "SELECT r.return_date, r.total_amount, c.daily_rate, "
                   + "COALESCE((SELECT SUM(p.amount) FROM payments p "
                   + "WHERE p.rental_id = r.rental_id AND p.payment_status = 'Unpaid'), 0) AS unpaid_amount "
                   + "FROM rentals r JOIN cars c ON r.car_id = c.car_id "
                   + "WHERE r.rental_id = ?";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return new double[] { 0, 0, 0, 0, 0, 0 };

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setInt(1, rentalId);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        Date returnDate = rs.getDate("return_date");
                        double originalTotal = rs.getDouble("total_amount");
                        double dailyRate = rs.getDouble("daily_rate");
                        double existingUnpaid = rs.getDouble("unpaid_amount");

                        long overdueDays = 0;
                        if (returnDate != null && LocalDate.now().isAfter(returnDate.toLocalDate())) {
                            overdueDays = ChronoUnit.DAYS.between(returnDate.toLocalDate(), LocalDate.now());
                        }
                        double penaltyAmount = overdueDays * dailyRate * LATE_PENALTY_MULTIPLIER;
                        double updatedTotal = originalTotal + penaltyAmount;
                        double totalUnpaidDue = existingUnpaid + penaltyAmount;

                        return new double[] {
                            overdueDays,
                            penaltyAmount,
                            originalTotal,
                            updatedTotal,
                            existingUnpaid,
                            totalUnpaidDue
                        };
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new double[] { 0, 0, 0, 0, 0, 0 };
    }

    public boolean returnCar(int rentalId) {
        return returnCar(rentalId, false, "Cash");
    }

    // UPDATE / RETURN CAR (Transactional: applies late penalty + settles unpaid balance if paid now + releases car)
    public boolean returnCar(int rentalId, boolean payUnpaidNow, String paymentMethod) {
        lastError = "";
        lastReturnSummary = "";

        String normalizedMethod = (paymentMethod == null || paymentMethod.trim().isEmpty())
                ? "Cash"
                : paymentMethod.trim();

        String findRentalSql = "SELECT r.car_id, r.return_date, r.total_amount, r.status, c.daily_rate "
                             + "FROM rentals r JOIN cars c ON r.car_id = c.car_id "
                             + "WHERE r.rental_id = ?";
        String completeRentalSql = "UPDATE rentals SET status = 'Completed', total_amount = ? WHERE rental_id = ?";
        String findUnpaidSql = "SELECT payment_id, amount FROM payments "
                             + "WHERE rental_id = ? AND payment_status = 'Unpaid' ORDER BY payment_id ASC";
        String updateSingleUnpaidSql = "UPDATE payments SET amount = ?, payment_status = ?, "
                                     + "payment_method = ?, payment_date = NOW() WHERE payment_id = ?";
        String settleRemainingUnpaidSql = "UPDATE payments SET payment_status = 'Paid', "
                                        + "payment_method = ?, payment_date = NOW() "
                                        + "WHERE rental_id = ? AND payment_status = 'Unpaid'";
        String insertPenaltyPaymentSql = "INSERT INTO payments "
                                       + "(rental_id, amount, payment_date, payment_method, payment_status) "
                                       + "VALUES (?, ?, NOW(), ?, ?)";
        String releaseCarSql = "UPDATE cars SET status = 'Available' WHERE car_id = ?";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) {
                lastError = "Database connection failed.";
                return false;
            }

            conn.setAutoCommit(false);

            try {
                int carId;
                Date returnDate;
                double originalTotal;
                double dailyRate;

                try (PreparedStatement pstFind = conn.prepareStatement(findRentalSql)) {
                    pstFind.setInt(1, rentalId);
                    try (ResultSet rs = pstFind.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            lastError = "Rental record #" + rentalId + " was not found.";
                            return false;
                        }
                        String status = rs.getString("status");
                        if (!"Active".equalsIgnoreCase(status)) {
                            conn.rollback();
                            lastError = "This rental is already completed.";
                            return false;
                        }
                        carId = rs.getInt("car_id");
                        returnDate = rs.getDate("return_date");
                        originalTotal = rs.getDouble("total_amount");
                        dailyRate = rs.getDouble("daily_rate");
                    }
                }

                // Compute late return penalty if returned past return_date
                long overdueDays = 0;
                if (returnDate != null && LocalDate.now().isAfter(returnDate.toLocalDate())) {
                    overdueDays = ChronoUnit.DAYS.between(returnDate.toLocalDate(), LocalDate.now());
                }
                double penaltyAmount = overdueDays * dailyRate * LATE_PENALTY_MULTIPLIER;
                double updatedTotal = originalTotal + penaltyAmount;

                try (PreparedStatement pstRental = conn.prepareStatement(completeRentalSql)) {
                    pstRental.setDouble(1, updatedTotal);
                    pstRental.setInt(2, rentalId);
                    pstRental.executeUpdate();
                }

                // Sync payment status and any overdue penalty with the Payments table
                double existingUnpaidTotal = 0.0;
                Integer firstUnpaidPaymentId = null;
                double firstUnpaidAmount = 0.0;

                try (PreparedStatement pstUnpaid = conn.prepareStatement(findUnpaidSql)) {
                    pstUnpaid.setInt(1, rentalId);
                    try (ResultSet rsPay = pstUnpaid.executeQuery()) {
                        while (rsPay.next()) {
                            double amt = rsPay.getDouble("amount");
                            existingUnpaidTotal += amt;
                            if (firstUnpaidPaymentId == null) {
                                firstUnpaidPaymentId = rsPay.getInt("payment_id");
                                firstUnpaidAmount = amt;
                            }
                        }
                    }
                }

                double totalUnpaidDue = existingUnpaidTotal + penaltyAmount;
                String targetPaymentStatus = payUnpaidNow ? "Paid" : "Unpaid";

                if (firstUnpaidPaymentId != null) {
                    // Add any late penalty into the existing Unpaid record and update its status
                    try (PreparedStatement pstUpdFirst = conn.prepareStatement(updateSingleUnpaidSql)) {
                        pstUpdFirst.setDouble(1, firstUnpaidAmount + penaltyAmount);
                        pstUpdFirst.setString(2, targetPaymentStatus);
                        pstUpdFirst.setString(3, normalizedMethod);
                        pstUpdFirst.setInt(4, firstUnpaidPaymentId);
                        pstUpdFirst.executeUpdate();
                    }

                    if (payUnpaidNow) {
                        try (PreparedStatement pstSettleRest = conn.prepareStatement(settleRemainingUnpaidSql)) {
                            pstSettleRest.setString(1, normalizedMethod);
                            pstSettleRest.setInt(2, rentalId);
                            pstSettleRest.executeUpdate();
                        }
                    }
                } else if (penaltyAmount > 0) {
                    // Base rental was already Paid, so insert a payment record for the overdue penalty
                    try (PreparedStatement pstInsPenalty = conn.prepareStatement(insertPenaltyPaymentSql)) {
                        pstInsPenalty.setInt(1, rentalId);
                        pstInsPenalty.setDouble(2, penaltyAmount);
                        pstInsPenalty.setString(3, normalizedMethod);
                        pstInsPenalty.setString(4, targetPaymentStatus);
                        pstInsPenalty.executeUpdate();
                    }
                }

                try (PreparedStatement pstCar = conn.prepareStatement(releaseCarSql)) {
                    pstCar.setInt(1, carId);
                    pstCar.executeUpdate();
                }

                conn.commit();

                // Build clear confirmation summary
                StringBuilder summary = new StringBuilder();
                if (overdueDays > 0) {
                    summary.append("Car returned with late penalty.\n")
                           .append("Overdue Days: ").append(overdueDays).append(" day(s)\n")
                           .append("Penalty Added: \u20B1").append(String.format("%,.2f", penaltyAmount)).append("\n")
                           .append("Updated Rental Total: \u20B1").append(String.format("%,.2f", updatedTotal)).append("\n");
                } else {
                    summary.append("Car returned on time.\n");
                }

                if (totalUnpaidDue > 0) {
                    if (payUnpaidNow) {
                        summary.append("Payment Settled: \u20B1").append(String.format("%,.2f", totalUnpaidDue))
                               .append(" (").append(normalizedMethod).append(") — Updated to Paid in Payments.");
                    } else {
                        summary.append("Remaining Unpaid Balance: \u20B1").append(String.format("%,.2f", totalUnpaidDue))
                               .append(" (Kept as Unpaid in Payments).");
                    }
                }

                lastReturnSummary = summary.toString().trim();
                return true;

            } catch (SQLException ex) {
                conn.rollback();
                lastError = ex.getMessage();
                ex.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            lastError = e.getMessage();
            e.printStackTrace();
            return false;
        }
    }

    // READ (Models using O(1) HashMap indexing from RentalAlgorithms)
    public List<RentalManager> getAllRentalModels() {
        List<RentalManager> rentals = new ArrayList<>();

        Map<Integer, CarManager> carMap =
            RentalAlgorithms.indexCarsById(new CarController().getAllCarModels());
        Map<Integer, CustomerManager> customerMap =
            RentalAlgorithms.indexCustomersById(new CustomerController().getAllCustomerModels());

        String sql = "SELECT * FROM rentals";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return rentals;

            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    int customerId = rs.getInt("customer_id");
                    int carId = rs.getInt("car_id");

                    CustomerManager customer = customerMap.get(customerId);
                    CarManager car = carMap.get(carId);

                    rentals.add(new RentalManager(
                        rs.getInt("rental_id"),
                        customerId,
                        carId,
                        customer != null ? customer.getFullName() : "Unknown",
                        car != null ? car.getBrand() : "Unknown",
                        car != null ? car.getModel() : "",
                        car != null ? car.getPlateNumber() : "",
                        rs.getDate("rental_date"),
                        rs.getDate("return_date"),
                        rs.getDouble("total_amount"),
                        rs.getString("status")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return rentals;
    }

    // READ (Used by RentalRecordView)
    public List<Object[]> getRentalRows() {
        List<Object[]> rows = new ArrayList<>();

        for (RentalManager r : getAllRentalModels()) {
            rows.add(new Object[] {
                r.getRentalId(),
                r.getCustomerName(),
                (r.getCarBrand() + " " + r.getCarModel()).trim(),
                r.getRentalDate() != null ? r.getRentalDate().toString() : "",
                r.getReturnDate() != null ? r.getReturnDate().toString() : "",
                r.getTotalAmount(),
                r.getStatus()
            });
        }

        return RentalAlgorithms.bubbleSortByDate(rows, 3, false);
    }

    // READ (Used by DashboardView)
    public List<Object[]> getActiveRentalRows() {
        List<Object[]> rows = new ArrayList<>();

        for (RentalManager r : getAllRentalModels()) {
            if ("Active".equalsIgnoreCase(r.getStatus())) {
                rows.add(new Object[] {
                    r.getRentalId(),
                    r.getCarBrand(),
                    r.getCarModel(),
                    r.getPlateNumber(),
                    r.getRentalDate() != null ? r.getRentalDate().toString() : "",
                    r.getReturnDate() != null ? r.getReturnDate().toString() : "",
                    r.getStatus()
                });
            }
        }

        return RentalAlgorithms.bubbleSortClosestToReturn(rows, 5, 6);
    }

    // READ (Used by RentalRecordView dropdown)
    public List<Object[]> getAvailableCarRows() {
        List<Object[]> rows = new ArrayList<>();

        for (CarManager car : new CarController().getAllCarModels()) {
            if ("Available".equalsIgnoreCase(car.getStatus())) {
                rows.add(new Object[] {
                    car.getCarId(),
                    car.getBrand(),
                    car.getModel(),
                    car.getPlateNumber(),
                    car.getDailyRate()
                });
            }
        }

        return RentalAlgorithms.bubbleSortByDouble(rows, 4, true);
    }

    // READ (Used by RentalRecordView dropdown)
    public List<Object[]> getCustomerRows() {
        List<Object[]> rows = new ArrayList<>();

        for (CustomerManager c : new CustomerController().getAllCustomerModels()) {
            rows.add(new Object[] {
                c.getCustomerId(),
                c.getFullName()
            });
        }

        return RentalAlgorithms.bubbleSortById(rows, 0, true);
    }

    // DSA Search helper
    public Object[] findRentalById(int rentalId) {
        return RentalAlgorithms.binarySearchById(getRentalRows(), 0, rentalId);
    }
}