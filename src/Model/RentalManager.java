package Model;

import java.sql.Date;

public class RentalManager {

    private int rentalId;
    private int customerId;
    private int carId;
    private String customerName;
    private String carBrand;
    private String carModel;
    private String plateNumber;
    private Date rentalDate;
    private Date returnDate;
    private double totalAmount;
    private String status;

    public RentalManager() {
    }

    public RentalManager(int customerId, int carId, Date rentalDate, Date returnDate) {
        this.customerId = customerId;
        this.carId = carId;
        this.rentalDate = rentalDate;
        this.returnDate = returnDate;
        this.status = "Active";
    }

    public RentalManager(int rentalId, int customerId, int carId,
                         String customerName, String carBrand, String carModel,
                         String plateNumber, Date rentalDate, Date returnDate,
                         double totalAmount, String status) {
        this.rentalId = rentalId;
        this.customerId = customerId;
        this.carId = carId;
        this.customerName = customerName;
        this.carBrand = carBrand;
        this.carModel = carModel;
        this.plateNumber = plateNumber;
        this.rentalDate = rentalDate;
        this.returnDate = returnDate;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public int getRentalId() {
        return rentalId;
    }

    public void setRentalId(int rentalId) {
        this.rentalId = rentalId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getCarId() {
        return carId;
    }

    public void setCarId(int carId) {
        this.carId = carId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCarBrand() {
        return carBrand;
    }

    public void setCarBrand(String carBrand) {
        this.carBrand = carBrand;
    }

    public String getCarModel() {
        return carModel;
    }

    public void setCarModel(String carModel) {
        this.carModel = carModel;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public void setPlateNumber(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    public Date getRentalDate() {
        return rentalDate;
    }

    public void setRentalDate(Date rentalDate) {
        this.rentalDate = rentalDate;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(Date returnDate) {
        this.returnDate = returnDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}