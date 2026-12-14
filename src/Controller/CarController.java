package Controller;

import Algorithm.RentalAlgorithms;
import Model.CarManager;
import database.DataBaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CarController {

    // CREATE
    public boolean addCar(String brand, String model, String plateNumber,
                          String carType, int year, double dailyRate) {
        CarManager car = new CarManager(brand, model, plateNumber, carType, year, dailyRate);
        return addCar(car);
    }

    public boolean addCar(CarManager car) {
        String sql = "INSERT INTO cars (brand, model, plate_number, car_type, year, daily_rate) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, car.getBrand());
                pst.setString(2, car.getModel());
                pst.setString(3, car.getPlateNumber());
                pst.setString(4, car.getCarType());
                pst.setInt(5, car.getYear());
                pst.setDouble(6, car.getDailyRate());

                return pst.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // READ (Models)
    public List<CarManager> getAllCarModels() {
        List<CarManager> cars = new ArrayList<>();
        String sql = "SELECT * FROM cars";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return cars;

            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    cars.add(new CarManager(
                        rs.getInt("car_id"),
                        rs.getString("brand"),
                        rs.getString("model"),
                        rs.getString("plate_number"),
                        rs.getString("car_type"),
                        rs.getInt("year"),
                        rs.getDouble("daily_rate"),
                        rs.getString("status")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return cars;
    }

    // READ (Table Rows for CarManagementView)
    // Each row: {car_id, brand, model, plate_number, car_type, year, daily_rate, status}
    public List<Object[]> getAllCarRows() {
        List<Object[]> rows = new ArrayList<>();

        for (CarManager car : getAllCarModels()) {
            rows.add(new Object[] {
                car.getCarId(),
                car.getBrand(),
                car.getModel(),
                car.getPlateNumber(),
                car.getCarType(),
                car.getYear(),
                car.getDailyRate(),
                car.getStatus()
            });
        }

        // DSA: Sort rows ascending by Car ID using Bubble Sort
        return RentalAlgorithms.bubbleSortById(rows, 0, true);
    }

    // DSA Search helpers
    public Object[] findCarById(int carId) {
        return RentalAlgorithms.binarySearchById(getAllCarRows(), 0, carId);
    }

    public List<Object[]> searchCars(String keyword) {
        return RentalAlgorithms.linearSearch(getAllCarRows(), keyword, 1, 2, 3);
    }

    // UPDATE
    public boolean updateCar(int carId, String brand, String model,
                             String plateNumber, String carType, int year, double dailyRate) {
        CarManager car = new CarManager(carId, brand, model, plateNumber, carType, year, dailyRate, null);
        return updateCar(car);
    }

    public boolean updateCar(CarManager car) {
        String sql = "UPDATE cars SET brand=?, model=?, plate_number=?, "
                   + "car_type=?, year=?, daily_rate=? WHERE car_id=?";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, car.getBrand());
                pst.setString(2, car.getModel());
                pst.setString(3, car.getPlateNumber());
                pst.setString(4, car.getCarType());
                pst.setInt(5, car.getYear());
                pst.setDouble(6, car.getDailyRate());
                pst.setInt(7, car.getCarId());

                return pst.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateCarStatus(int carId, String status) {
        String sql = "UPDATE cars SET status=? WHERE car_id=?";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, status);
                pst.setInt(2, carId);
                return pst.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE
    public boolean deleteCar(int carId) {
        String sql = "DELETE FROM cars WHERE car_id=?";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setInt(1, carId);
                return pst.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // COUNTS
    public int getTotalCars() {
        String sql = "SELECT COUNT(*) FROM cars";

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

    public int getAvailableCars() {
        return countCarsByStatus("Available");
    }

    public int countCarsByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM cars WHERE status = ?";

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