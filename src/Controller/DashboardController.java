package Controller;

public class DashboardController {

    private final CarController carController = new CarController();
    private final CustomerController customerController = new CustomerController();

    public void openCarManagement() {
        System.out.println("Opening Car Management...");
    }

    public void openCustomerManagement() {
        System.out.println("Opening Customer Management...");
    }

    public void openRentalRecords() {
        System.out.println("Opening Rental Records...");
    }

    public void openPayments() {
        System.out.println("Opening Payments...");
    }

    public void openDashboard() {
        System.out.println("Opening Dashboard...");
    }

    public void logout() {
        System.out.println("Logging out...");
    }

    // Returns {totalCars, availableCars, rentedCars, totalCustomers}
    public int[] getDashboardStats() {
        return new int[] {
            carController.getTotalCars(),
            carController.countCarsByStatus("Available"),
            carController.countCarsByStatus("Rented"),
            customerController.getTotalCustomers()
        };
    }
}