# Car Rental Management System

## Description

The Car Rental Management System is a Java desktop application that helps a car rental business manage vehicles, customers, rentals, and payments in one place. It is built with Java Swing, backed by a MariaDB database, and organized using the **MVC (Model-View-Controller)** architectural pattern alongside custom **Data Structures and Algorithms (DSA)** with live execution-time benchmarking.

### Key Features

- **Dashboard:** Displays live statistics for total cars, available cars, rented cars, and total customers, along with an Active Rentals table that flags overdue rentals (`Active (Overdue)`), supports instant search, and sorts by closest return date or rental date.
- **Car Management:** Add, edit, delete, filter by status (`Available` / `Rented`), sort by daily rate, and live-search vehicles by brand or model.
- **Customer Info:** Manage customer records with separate **First Name** and **Last Name** fields, contact details, email, address, and unique driver's license validation, plus a **Show Details** view to inspect full customer profiles and live ID search.
- **Rental Records & Business Rules:**
  - **1-Car-Per-Customer Rule:** A customer can only rent one vehicle at a time and must return their active rental before creating a new one.
  - **Automatic Vehicle Status Sync:** Creating a rental automatically marks the vehicle as `Rented`, and returning it releases the vehicle back to `Available`.
  - **Overdue Return Penalty:** Automatically detects rentals returned past their return date (`Active (Overdue)`) and calculates a **1.5x daily rate penalty per overdue day**.
  - **Return Payment Settlement:** When returning a car with an unpaid balance or overdue penalty, users can settle the total due directly during the return workflow with a chosen payment method (`Cash`, `GCash`, `Credit Card`, or `Bank Transfer`), automatically updating the record to `Paid` in Payments.
  - **Instant Search & Sorting:** Live search by Rental ID, status filtering, and sorting (`Latest to Oldest`, `Oldest to Latest`, `Closest to Return`).
- **Payments:** Automatically linked to rentals, allowing staff to view details, edit payment status (`Paid` / `Unpaid`) and methods, delete records, filter by status, live-search by Payment ID, and monitor total paid revenue alongside paid/unpaid transaction counts.
- **Data Structures & Algorithms (DSA) Integration:** Includes custom implementations of Linear Search, Binary Search, Bubble Sort, and HashMap $O(1)$ entity indexing, paired with a real-time execution timer badge in the header.
- **Authentication:** User login and registration screens to control system access.

## Team Members

| Name | Role |
|------|------|
| Kevin John Halasan | _e.g. Developer_ |
| Jon Marl Kane Sartiga | _e.g. UI Designer_ |
| Shougo Gabriel Aray | _e.g. Database Developer / Tester_ |
| Christian Kobe Bayana | _e.g Assistant / Tester |

## Technologies Used

- Java (JDK 21)
- Java Swing (User Interface)
- JDBC with MariaDB (Database)
- Eclipse IDE

## Project Structure

```
Car_Rental_Management_System/
├── src/
│   ├── App/
│   │   └── Main.java                    Starts the application
│   │
│   ├── Algorithm/                       Custom DSA & benchmarking utilities
│   │   ├── RentalAlgorithms.java        Linear Search, Binary Search, Bubble Sort, HashMap indexing
│   │   └── AlgorithmTimer.java          Measures and formats algorithm execution time
│   │
│   ├── View/                            Screens & UI components (Java Swing)
│   │   ├── LoginView.java
│   │   ├── RegisterView.java
│   │   ├── DashboardView.java
│   │   ├── CarManagementView.java
│   │   ├── CustomerView.java
│   │   ├── RentalRecordView.java
│   │   ├── PaymentView.java
│   │   └── HintTextField.java           Custom placeholder text field component
│   │
│   ├── Controller/                      Business logic & database transactions
│   │   ├── LoginController.java
│   │   ├── DashboardController.java
│   │   ├── CarController.java
│   │   ├── CustomerController.java
│   │   ├── RentalController.java
│   │   └── PaymentController.java
│   │
│   ├── Model/                           Data models / POJOs
│   │   ├── UserManager.java
│   │   ├── CarManager.java
│   │   ├── CustomerManager.java
│   │   ├── RentalManager.java
│   │   └── PaymentManager.java
│   │
│   └── database/                        Database connection
│       ├── DataBaseConnection.java
│       └── TestConnection.java
│
├── screenshots/                         Screenshots of every screen
│   ├── 01_Login_Page.png
│   ├── 02_Register_Page.png
│   ├── 03_Dashboard.png
│   ├── 04_Car_Management.png
│   ├── 05_Add_Vehicle_Form.png
│   ├── 06_Customer_Info.png
│   ├── 07_Add_Customer_Form.png
│   ├── 08_Rental_Records.png
│   ├── 09_New_Rental_Form.png
│   ├── 10_Payment_Management.png
│   ├── 11_Record_Payment_Form.png
│   └── 12_Payment_Details.png
│
├── uml/                                 UML diagram
│   ├── class_diagram.png
│   └── class_diagram.pdf
│
├── car_rental_db.sql                    Database file to import
└── README.md
```

## How to Run the Project

### 1. Requirements

- Java JDK 21 or newer
- Eclipse IDE (or any Java IDE)
- MariaDB Server (for example through XAMPP or the MariaDB installer)
- MariaDB JDBC driver (`mariadb-java-client-x.x.x.jar`)

### 2. Download the Project

```bash
git clone <your-repository-link>
```

Or click **Code > Download ZIP** on GitHub and extract it.

### 3. Set Up the Database

1. Start MariaDB.
2. Create the database:
   ```sql
   CREATE DATABASE car_rental_db;
   ```
3. Import the database file included in this repository:
   ```bash
   mysql -u root -p car_rental_db < car_rental_db.sql
   ```
   *(Or import `car_rental_db.sql` using HeidiSQL or phpMyAdmin.)*
4. Ensure the `customers` table uses separate `first_name` and `last_name` columns:
   ```sql
   CREATE TABLE IF NOT EXISTS customers (
       customer_id INT AUTO_INCREMENT PRIMARY KEY,
       first_name VARCHAR(100) NOT NULL,
       last_name VARCHAR(100) NOT NULL,
       contact_number VARCHAR(20) NOT NULL,
       email VARCHAR(100),
       address TEXT,
       license_number VARCHAR(50) NOT NULL UNIQUE
   );
   ```

### 4. Open the Project in Eclipse

1. Go to **File > Import > Existing Projects into Workspace** and select the project folder.
2. Add the MariaDB driver: right-click the project, then **Build Path > Add External Archives**, and choose the `mariadb-java-client` `.jar` file.

### 5. Configure the Database Connection

Open `src/database/DataBaseConnection.java` and set your own database user and password:

```java
private static final String URL = "jdbc:mariadb://localhost:3306/car_rental_db";
private static final String USER = "your_username";
private static final String PASSWORD = "your_password";
```

### 6. Run

Open `src/App/Main.java`, right-click it, and choose **Run As > Java Application**. The Login screen will appear.

## Screenshots

| Screen | Image |
|--------|-------|
| Login Page | ![Login Page](screenshots/01_Login_Page.png) |
| Register Page | ![Register Page](screenshots/02_Register_Page.png) |
| Dashboard | ![Dashboard](screenshots/03_Dashboard.png) |
| Car Management | ![Car Management](screenshots/04_Car_Management.png) |
| Add Vehicle Form | ![Add Vehicle Form](screenshots/05_Add_Vehicle_Form.png) |
| Customer Info | ![Customer Info](screenshots/06_Customer_Info.png) |
| Add Customer Form | ![Add Customer Form](screenshots/07_Add_Customer_Form.png) |
| Rental Records | ![Rental Records](screenshots/08_Rental_Records.png) |
| New Rental Form | ![New Rental Form](screenshots/09_New_Rental_Form.png) |
| Payment Management | ![Payment Management](screenshots/10_Payment_Management.png) |
| Record Payment Form | ![Record Payment Form](screenshots/11_Record_Payment_Form.png) |
| Payment Details | ![Payment Details](screenshots/12_Payment_Details.png) |

## UML Diagram

![UML Class Diagram](uml/class_diagram.png)

A PDF version is available at [`uml/class_diagram.pdf`](uml/class_diagram.pdf).
