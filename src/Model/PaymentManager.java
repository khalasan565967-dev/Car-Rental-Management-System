package Model;

import java.sql.Timestamp;

public class PaymentManager {

    private int paymentId;
    private int rentalId;
    private String customerName;
    private double amount;
    private Timestamp paymentDate;
    private String paymentMethod;
    private String paymentStatus;

    public PaymentManager() {
    }

    public PaymentManager(int rentalId, double amount,
                          String paymentMethod, String paymentStatus) {
        this.rentalId = rentalId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
    }

    public PaymentManager(int paymentId, int rentalId, String customerName,
                          double amount, Timestamp paymentDate,
                          String paymentMethod, String paymentStatus) {
        this.paymentId = paymentId;
        this.rentalId = rentalId;
        this.customerName = customerName;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getRentalId() {
        return rentalId;
    }

    public void setRentalId(int rentalId) {
        this.rentalId = rentalId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Timestamp getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(Timestamp paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}