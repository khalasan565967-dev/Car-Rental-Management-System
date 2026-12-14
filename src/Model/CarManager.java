package Model;

public class CarManager {

    private int carId;
    private String brand;
    private String model;
    private String plateNumber;
    private String carType;
    private int year;
    private double dailyRate;
    private String status;

    public CarManager() {
    }

    public CarManager(String brand, String model, String plateNumber,
                      String carType, int year, double dailyRate) {
        this.brand = brand;
        this.model = model;
        this.plateNumber = plateNumber;
        this.carType = carType;
        this.year = year;
        this.dailyRate = dailyRate;
        this.status = "Available";
    }

    public CarManager(int carId, String brand, String model, String plateNumber,
                      String carType, int year, double dailyRate, String status) {
        this.carId = carId;
        this.brand = brand;
        this.model = model;
        this.plateNumber = plateNumber;
        this.carType = carType;
        this.year = year;
        this.dailyRate = dailyRate;
        this.status = status;
    }

    public int getCarId() {
        return carId;
    }

    public void setCarId(int carId) {
        this.carId = carId;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public void setPlateNumber(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    public String getCarType() {
        return carType;
    }

    public void setCarType(String carType) {
        this.carType = carType;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(double dailyRate) {
        this.dailyRate = dailyRate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}