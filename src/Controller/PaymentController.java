package Controller;

import Algorithm.RentalAlgorithms;
import Model.PaymentManager;
import database.DataBaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PaymentController {

    // CREATE
    public boolean addPayment(int rentalId, double amount,
                              String paymentMethod, String paymentStatus) {
        PaymentManager payment = new PaymentManager(rentalId, amount, paymentMethod, paymentStatus);
        return addPayment(payment);
    }

    public boolean addPayment(PaymentManager payment) {
        String sql = "INSERT INTO payments (rental_id, amount, payment_date, payment_method, payment_status) "
                   + "VALUES (?, ?, NOW(), ?, ?)";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setInt(1, payment.getRentalId());
                pst.setDouble(2, payment.getAmount());
                pst.setString(3, payment.getPaymentMethod());
                pst.setString(4, payment.getPaymentStatus());

                return pst.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // READ (Models)
    public List<PaymentManager> getAllPaymentModels() {
        List<PaymentManager> payments = new ArrayList<>();
        String sql = "SELECT p.payment_id, p.rental_id, "
                   + "CONCAT(c.first_name, ' ', c.last_name) AS full_name, "
                   + "p.amount, p.payment_date, p.payment_method, p.payment_status "
                   + "FROM payments p "
                   + "JOIN rentals r ON p.rental_id = r.rental_id "
                   + "JOIN customers c ON r.customer_id = c.customer_id";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return payments;

            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    payments.add(new PaymentManager(
                        rs.getInt("payment_id"),
                        rs.getInt("rental_id"),
                        rs.getString("full_name"),
                        rs.getDouble("amount"),
                        rs.getTimestamp("payment_date"),
                        rs.getString("payment_method"),
                        rs.getString("payment_status")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return payments;
    }

    // READ (Table Rows for PaymentView)
    public ArrayList<Object[]> getAllPayments() {
        List<Object[]> rows = new ArrayList<>();

        for (PaymentManager p : getAllPaymentModels()) {
            rows.add(new Object[] {
                p.getPaymentId(),
                p.getRentalId(),
                p.getCustomerName(),
                p.getAmount(),
                p.getPaymentDate(),
                p.getPaymentMethod(),
                p.getPaymentStatus()
            });
        }

        // DSA: Sort payments from Latest to Oldest using Bubble Sort
        RentalAlgorithms.bubbleSortByDate(rows, 4, false);
        return new ArrayList<>(rows);
    }

    // DSA Search helpers
    public Object[] findPaymentById(int paymentId) {
        return RentalAlgorithms.binarySearchById(getAllPayments(), 0, paymentId);
    }

    public ArrayList<Object[]> searchPayment(String keyword) {
        List<Object[]> filtered = RentalAlgorithms.linearSearch(getAllPayments(), keyword, 0, 2, 5, 6);
        return new ArrayList<>(filtered);
    }

    public ArrayList<Object[]> getPaymentsByRental(int rentalId) {
        ArrayList<Object[]> result = new ArrayList<>();
        for (Object[] row : getAllPayments()) {
            if (((Integer) row[1]) == rentalId) {
                result.add(row);
            }
        }
        return result;
    }

    // UPDATE
    public boolean updatePayment(int paymentId, double amount,
                                 String paymentMethod, String paymentStatus) {
        String sql = "UPDATE payments SET amount=?, payment_method=?, payment_status=? "
                   + "WHERE payment_id=?";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setDouble(1, amount);
                pst.setString(2, paymentMethod);
                pst.setString(3, paymentStatus);
                pst.setInt(4, paymentId);

                return pst.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePaymentStatus(int paymentId, String status) {
        String sql = "UPDATE payments SET payment_status=? WHERE payment_id=?";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, status);
                pst.setInt(2, paymentId);
                return pst.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE
    public boolean deletePayment(int paymentId) {
        String sql = "DELETE FROM payments WHERE payment_id=?";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setInt(1, paymentId);
                return pst.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // SUMMARY CARDS
    public double getTotalPaidAmount() {
        return sumAmountByStatus("Paid");
    }

    public int getPaidCount() {
        return countByStatus("Paid");
    }

    public int getUnpaidCount() {
        return countByStatus("Unpaid");
    }

    private double sumAmountByStatus(String status) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM payments WHERE payment_status = ?";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return 0.0;

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, status);
                try (ResultSet rs = pst.executeQuery()) {
                    return rs.next() ? rs.getDouble(1) : 0.0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    private int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM payments WHERE payment_status = ?";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return 0;

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, status);
                try (ResultSet rs = pst.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
}