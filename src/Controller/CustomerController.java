package Controller;

import Algorithm.RentalAlgorithms;
import Model.CustomerManager;
import database.DataBaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerController {

    // CREATE
    public boolean addCustomer(String firstName, String lastName, String contactNumber,
                               String email, String address, String licenseNumber) {
        CustomerManager customer = new CustomerManager(
            firstName, lastName, contactNumber, email, address, licenseNumber
        );
        return addCustomer(customer);
    }

    public boolean addCustomer(CustomerManager customer) {
        String sql = "INSERT INTO customers (first_name, last_name, contact_number, email, address, license_number) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, customer.getFirstName());
                pst.setString(2, customer.getLastName());
                pst.setString(3, customer.getContactNumber());
                pst.setString(4, customer.getEmail());
                pst.setString(5, customer.getAddress());
                pst.setString(6, customer.getLicenseNumber());

                return pst.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // READ (Models)
    public List<CustomerManager> getAllCustomerModels() {
        List<CustomerManager> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return customers;

            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    customers.add(new CustomerManager(
                        rs.getInt("customer_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("contact_number"),
                        rs.getString("email"),
                        rs.getString("address"),
                        rs.getString("license_number")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return customers;
    }

    // READ (Table Rows for CustomerView)
    // Each row: {customer_id, first_name, last_name, contact_number, email, address, license_number}
    public List<Object[]> getAllCustomerRows() {
        List<Object[]> rows = new ArrayList<>();

        for (CustomerManager c : getAllCustomerModels()) {
            rows.add(new Object[] {
                c.getCustomerId(),
                c.getFirstName(),
                c.getLastName(),
                c.getContactNumber(),
                c.getEmail(),
                c.getAddress(),
                c.getLicenseNumber()
            });
        }

        // DSA: Sort rows ascending by Customer ID using Bubble Sort
        return RentalAlgorithms.bubbleSortById(rows, 0, true);
    }

    // DSA Search helpers
    public Object[] findCustomerById(int customerId) {
        return RentalAlgorithms.binarySearchById(getAllCustomerRows(), 0, customerId);
    }

    public List<Object[]> searchCustomers(String keyword) {
        return RentalAlgorithms.linearSearch(getAllCustomerRows(), keyword, 1, 2, 3, 6);
    }

    // UPDATE
    public boolean updateCustomer(int customerId, String firstName, String lastName,
                                  String contactNumber, String email,
                                  String address, String licenseNumber) {
        CustomerManager customer = new CustomerManager(
            customerId, firstName, lastName, contactNumber, email, address, licenseNumber
        );
        return updateCustomer(customer);
    }

    public boolean updateCustomer(CustomerManager customer) {
        String sql = "UPDATE customers SET first_name=?, last_name=?, contact_number=?, "
                   + "email=?, address=?, license_number=? WHERE customer_id=?";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, customer.getFirstName());
                pst.setString(2, customer.getLastName());
                pst.setString(3, customer.getContactNumber());
                pst.setString(4, customer.getEmail());
                pst.setString(5, customer.getAddress());
                pst.setString(6, customer.getLicenseNumber());
                pst.setInt(7, customer.getCustomerId());

                return pst.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE
    public boolean deleteCustomer(int customerId) {
        String sql = "DELETE FROM customers WHERE customer_id=?";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setInt(1, customerId);
                return pst.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // COUNT
    public int getTotalCustomers() {
        String sql = "SELECT COUNT(*) FROM customers";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return 0;

            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
}