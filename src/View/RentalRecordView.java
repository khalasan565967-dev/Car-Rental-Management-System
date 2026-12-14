package View;

import Algorithm.AlgorithmTimer;
import Algorithm.RentalAlgorithms;
import Controller.RentalController;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class RentalRecordView extends JFrame {

    private final Color HEADER_COLOR = new Color(88, 112, 148);
    private final Color SIDEBAR_COLOR = new Color(116, 126, 132);
    private final Color CARD_COLOR = new Color(218, 218, 218);

    private final RentalController controller = new RentalController();

    // {rental_id, customer, car, rental date, return date, total, status}
    private List<Object[]> rentalRows = new ArrayList<>();

    private JLabel lblTotalRecords = new JLabel("0");
    private JLabel lblOngoing = new JLabel("0");
    private JLabel lblCompleted = new JLabel("0");

    // TIMER LABEL
    private JLabel lblAlgorithmTimer = new JLabel("Ready  |  0.000000 sec");
    private final AlgorithmTimer timer = new AlgorithmTimer();

    private JTextField txtSearch;
    private JComboBox<String> cbSort;
    private JComboBox<String> cbStatus;
    private JTable rentalTable;
    private DefaultTableModel tableModel;

    public RentalRecordView() {
        setTitle("Car Rental Management System");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        createHeader();
        createSidebar();
        createMainContent();

        refreshData();

        setVisible(true);
    }

    // HEADER

    private void createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_COLOR);
        header.setPreferredSize(new Dimension(1100, 75));

        JPanel titleGroup = new JPanel();
        titleGroup.setBackground(HEADER_COLOR);
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("CAR RENTAL MANAGEMENT SYSTEM");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setBorder(BorderFactory.createEmptyBorder(10, 25, 0, 0));

        JLabel subtitle = new JLabel(
            "Manage vehicles, customer, reservation and payment in one place"
        );
        subtitle.setForeground(Color.WHITE);
        subtitle.setFont(new Font("Arial", Font.ITALIC, 12));
        subtitle.setBorder(BorderFactory.createEmptyBorder(2, 25, 8, 0));

        titleGroup.add(title);
        titleGroup.add(subtitle);

        header.add(titleGroup, BorderLayout.WEST);
        header.add(createTimerBadge(), BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    private JPanel createTimerBadge() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(HEADER_COLOR);
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 25));

        JPanel badge = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        badge.setBackground(new Color(67, 89, 122));
        badge.setBorder(BorderFactory.createLineBorder(new Color(145, 168, 204), 1));

        lblAlgorithmTimer.setForeground(Color.WHITE);
        lblAlgorithmTimer.setFont(new Font("Consolas", Font.BOLD, 12));

        badge.add(lblAlgorithmTimer);
        wrapper.add(badge);
        return wrapper;
    }

    // SIDEBAR

    private void createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR_COLOR);
        sidebar.setPreferredSize(new Dimension(155, 575));

        JPanel menuPanel = new JPanel();
        menuPanel.setBackground(SIDEBAR_COLOR);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));

        JLabel menuTitle = new JLabel("MENU");
        menuTitle.setFont(new Font("Arial", Font.BOLD, 15));
        menuTitle.setBorder(
            BorderFactory.createEmptyBorder(15, 12, 12, 0)
        );

        JButton btnDashboard = createMenuButton("Dashboard");
        JButton btnCars = createMenuButton("Car Management");
        JButton btnCustomers = createMenuButton("Customer Info");
        JButton btnRentals = createMenuButton("Rental Records");
        JButton btnPayments = createMenuButton("Payments");

        menuPanel.add(menuTitle);
        menuPanel.add(btnDashboard);
        menuPanel.add(btnCars);
        menuPanel.add(btnCustomers);
        menuPanel.add(btnRentals);
        menuPanel.add(btnPayments);

        JButton btnExit = createMenuButton("EXIT");

        JPanel exitPanel = new JPanel(new FlowLayout());
        exitPanel.setBackground(SIDEBAR_COLOR);
        exitPanel.add(btnExit);

        sidebar.add(menuPanel, BorderLayout.NORTH);
        sidebar.add(exitPanel, BorderLayout.SOUTH);

        btnDashboard.addActionListener(e -> {
            dispose();
            new DashboardView();
        });

        btnCars.addActionListener(e -> {
            dispose();
            new CarManagementView();
        });

        btnCustomers.addActionListener(e -> {
            dispose();
            new CustomerView();
        });

        btnRentals.addActionListener(e -> {
            dispose();
            new RentalRecordView();
        });

        btnPayments.addActionListener(e -> {
            dispose();
            new PaymentView();
        });

        btnExit.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Exit",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginView();
            }
        });

        add(sidebar, BorderLayout.WEST);
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.PLAIN, 12));
        button.setForeground(Color.BLACK);
        button.setBackground(SIDEBAR_COLOR);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(
            BorderFactory.createEmptyBorder(10, 12, 10, 5)
        );

        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setMaximumSize(new Dimension(155, 40));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        return button;
    }

    // MAIN CONTENT

    private void createMainContent() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 25, 25));

        // TITLE + DESCRIPTION

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(Color.WHITE);

        JLabel heading = new JLabel("Rental Records");
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        heading.setForeground(Color.BLACK);

        JLabel description = new JLabel(
            "View and monitor all current and previous rental transactions"
        );
        description.setFont(new Font("Arial", Font.PLAIN, 12));
        description.setForeground(Color.GRAY);

        titlePanel.add(heading);
        titlePanel.add(Box.createVerticalStrut(3));
        titlePanel.add(description);

        // STATISTICS CARDS

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setBackground(Color.WHITE);

        statsPanel.add(createCard("TOTAL RECORDS", lblTotalRecords));
        statsPanel.add(createCard("ONGOING RENTALS", lblOngoing));
        statsPanel.add(createCard("COMPLETED RENTALS", lblCompleted));

        JPanel topPanel = new JPanel(new BorderLayout(0, 12));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(titlePanel, BorderLayout.NORTH);
        topPanel.add(statsPanel, BorderLayout.CENTER);

        // RENTAL HISTORY

        JPanel historyPanel = new JPanel(new BorderLayout(0, 10));
        historyPanel.setBackground(Color.WHITE);

        JLabel historyTitle = new JLabel("Rental History");
        historyTitle.setFont(new Font("Arial", Font.BOLD, 15));

        JButton btnNew = new JButton("NEW RENTAL");
        JButton btnReturn = new JButton("RETURN CAR");
        styleSmallButton(btnNew);
        styleSmallButton(btnReturn);

        txtSearch = new HintTextField("Search using the ID");
        txtSearch.setFont(new Font("Arial", Font.PLAIN, 12));
        txtSearch.setPreferredSize(new Dimension(250, 23));
        txtSearch.setToolTipText("Search using the rental ID");

        // Sort and status dropdowns

        JLabel lblSort = new JLabel("Sort by:");
        lblSort.setFont(new Font("Arial", Font.PLAIN, 11));

        cbSort = new JComboBox<>(new String[] {
            "Latest to Oldest",
            "Oldest to Latest",
            "Closest to Return"
        });
        cbSort.setFont(new Font("Arial", Font.PLAIN, 11));

        JLabel lblStatus = new JLabel("Status:");
        lblStatus.setFont(new Font("Arial", Font.PLAIN, 11));

        cbStatus = new JComboBox<>(new String[] {
            "All",
            "Active",
            "Completed"
        });
        cbStatus.setFont(new Font("Arial", Font.PLAIN, 11));

        btnNew.addActionListener(e -> newRental());
        btnReturn.addActionListener(e -> returnCar());

        // Row 1: title (left) + dropdowns (right)

        JPanel dropdownPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        dropdownPanel.setBackground(Color.WHITE);
        dropdownPanel.add(lblSort);
        dropdownPanel.add(cbSort);
        dropdownPanel.add(lblStatus);
        dropdownPanel.add(cbStatus);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setBackground(Color.WHITE);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleRow.add(historyTitle, BorderLayout.WEST);
        titleRow.add(dropdownPanel, BorderLayout.EAST);

        // Row 2: buttons (left) + automatic search field (right)

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(btnNew);
        buttonPanel.add(btnReturn);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.add(txtSearch);

        JPanel actionRow = new JPanel(new BorderLayout());
        actionRow.setBackground(Color.WHITE);
        actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionRow.add(buttonPanel, BorderLayout.WEST);
        actionRow.add(searchPanel, BorderLayout.EAST);

        JPanel tableTop = new JPanel();
        tableTop.setLayout(new BoxLayout(tableTop, BoxLayout.Y_AXIS));
        tableTop.setBackground(Color.WHITE);
        tableTop.add(titleRow);
        tableTop.add(Box.createVerticalStrut(8));
        tableTop.add(actionRow);

        String[] columns = {
            "Rental ID",
            "Customer Name",
            "Car Model",
            "Rental Date",
            "Return Date",
            "Total Amount",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Integer.class : String.class;
            }
        };

        rentalTable = new JTable(tableModel);
        rentalTable.setRowHeight(30);
        rentalTable.setFont(new Font("Arial", Font.PLAIN, 12));
        rentalTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );
        rentalTable.getTableHeader().setBackground(
            new Color(230, 230, 230)
        );
        rentalTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );
        rentalTable.setFillsViewportHeight(true);

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { applySearchFilterAndSort("Linear Search"); }
            public void removeUpdate(DocumentEvent e)  { applySearchFilterAndSort("Linear Search"); }
            public void changedUpdate(DocumentEvent e) { applySearchFilterAndSort("Linear Search"); }
        });

        cbSort.addActionListener(e -> applySearchFilterAndSort("Bubble Sort"));
        cbStatus.addActionListener(e -> applySearchFilterAndSort("Status Filter"));

        JScrollPane scrollPane = new JScrollPane(rentalTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        historyPanel.add(tableTop, BorderLayout.NORTH);
        historyPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(historyPanel, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
    }

    // ================= LOAD DATA =================

    private void refreshData() {

        rentalRows = controller.getRentalRows();

        int ongoing = 0;
        int completed = 0;

        for (Object[] r : rentalRows) {
            if ("Active".equalsIgnoreCase(String.valueOf(r[6]))) ongoing++;
            if ("Completed".equalsIgnoreCase(String.valueOf(r[6]))) completed++;
        }

        lblTotalRecords.setText(String.valueOf(rentalRows.size()));
        lblOngoing.setText(String.valueOf(ongoing));
        lblCompleted.setText(String.valueOf(completed));

        applySearchFilterAndSort("Loaded & Sorted");
    }

    // DSA: Search + Filter + Bubble Sort timed via AlgorithmTimer
    private void applySearchFilterAndSort(String actionLabel) {
        String text = txtSearch.getText().trim();
        String status = String.valueOf(cbStatus.getSelectedItem());
        int selectedSort = cbSort.getSelectedIndex();

        timer.start();

        // 1. Linear Search by Rental ID (col 0)
        List<Object[]> result = RentalAlgorithms.linearSearch(rentalRows, text, 0);

        // 2. Status Filter (col 6)
        if (!"All".equalsIgnoreCase(status)) {
            List<Object[]> statusFiltered = new ArrayList<>();
            for (Object[] row : result) {
                if (status.equalsIgnoreCase(String.valueOf(row[6]))) {
                    statusFiltered.add(row);
                }
            }
            result = statusFiltered;
        }

        // 3. Bubble Sort
        if (selectedSort == 0) {
            RentalAlgorithms.bubbleSortByDate(result, 3, false);
        } else if (selectedSort == 1) {
            RentalAlgorithms.bubbleSortByDate(result, 3, true);
        } else {
            RentalAlgorithms.bubbleSortClosestToReturn(result, 4, 6);
        }

        timer.stopAndDisplay(lblAlgorithmTimer, actionLabel, result.size());

        tableModel.setRowCount(0);
        for (Object[] r : result) {
            String rawStatus = String.valueOf(r[6]);
            String returnDateStr = String.valueOf(r[4]);
            String displayStatus = isOverdue(rawStatus, returnDateStr)
                    ? "Active (Overdue)"
                    : rawStatus;

            tableModel.addRow(new Object[] {
                r[0],
                r[1],
                r[2],
                r[3],
                r[4],
                "\u20B1" + String.format("%,.2f", (double) r[5]),
                displayStatus
            });
        }
    }

    private boolean isOverdue(String status, String returnDateStr) {
        if (!"Active".equalsIgnoreCase(status) || returnDateStr == null || returnDateStr.trim().isEmpty()) {
            return false;
        }
        try {
            return LocalDate.now().isAfter(LocalDate.parse(returnDateStr.trim()));
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    // ================= NEW RENTAL =================

    private void newRental() {

        List<Object[]> customers = controller.getCustomerRows();
        List<Object[]> cars = controller.getAvailableCarRows();

        if (customers.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "There are no customers yet.\nPlease add a customer first."
            );
            return;
        }

        if (cars.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "There are no available cars right now."
            );
            return;
        }

        JComboBox<String> cbCustomer = new JComboBox<>();
        for (Object[] c : customers) {
            cbCustomer.addItem(c[0] + " - " + c[1]);
        }

        JComboBox<String> cbCar = new JComboBox<>();
        for (Object[] c : cars) {
            cbCar.addItem(
                c[1] + " " + c[2] + " (" + c[3] + ") - \u20B1"
                + String.format("%,.2f", (double) c[4]) + "/day"
            );
        }

        JTextField txtRentalDate = new JTextField(LocalDate.now().toString());
        JTextField txtReturnDate = new JTextField(LocalDate.now().plusDays(1).toString());

        JRadioButton rbPaid = new JRadioButton("Paid");
        JRadioButton rbUnpaid = new JRadioButton("Unpaid", true);
        ButtonGroup paymentGroup = new ButtonGroup();
        paymentGroup.add(rbPaid);
        paymentGroup.add(rbUnpaid);

        JPanel paymentStatusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        paymentStatusPanel.add(rbPaid);
        paymentStatusPanel.add(rbUnpaid);

        JComboBox<String> cbPaymentMethod = new JComboBox<>(new String[] {
            "Cash", "GCash", "Credit Card", "Bank Transfer"
        });
        cbPaymentMethod.setEnabled(false);

        rbPaid.addActionListener(e -> cbPaymentMethod.setEnabled(true));
        rbUnpaid.addActionListener(e -> cbPaymentMethod.setEnabled(false));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Customer:"));
        form.add(cbCustomer);
        form.add(new JLabel("Car:"));
        form.add(cbCar);
        form.add(new JLabel("Rental Date (yyyy-mm-dd):"));
        form.add(txtRentalDate);
        form.add(new JLabel("Return Date (yyyy-mm-dd):"));
        form.add(txtReturnDate);
        form.add(new JLabel("Payment Status:"));
        form.add(paymentStatusPanel);
        form.add(new JLabel("Payment Method:"));
        form.add(cbPaymentMethod);

        while (true) {

            int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "New Rental",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) return;

            LocalDate rentalDate;
            LocalDate returnDate;

            try {
                rentalDate = LocalDate.parse(txtRentalDate.getText().trim());
                returnDate = LocalDate.parse(txtReturnDate.getText().trim());

            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please enter dates like 2026-11-20 (year-month-day)."
                );
                continue;
            }

            if (returnDate.isBefore(rentalDate)) {
                JOptionPane.showMessageDialog(
                    this,
                    "The return date cannot be before the rental date."
                );
                continue;
            }

            int customerId = (int) customers.get(cbCustomer.getSelectedIndex())[0];
            int carId = (int) cars.get(cbCar.getSelectedIndex())[0];
            String paymentStatus = rbPaid.isSelected() ? "Paid" : "Unpaid";
            String paymentMethod = String.valueOf(cbPaymentMethod.getSelectedItem());

            boolean saved = controller.createRental(
                customerId,
                carId,
                java.sql.Date.valueOf(rentalDate),
                java.sql.Date.valueOf(returnDate),
                paymentMethod,
                paymentStatus
            );

            if (saved) {
                JOptionPane.showMessageDialog(
                    this,
                    "Rental created and added to Payments (" + paymentStatus + ")."
                );
                refreshData();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    errorText("Could not create the rental.", controller.getLastError()),
                    "Rental Restricted",
                    JOptionPane.WARNING_MESSAGE
                );
            }

            return;
        }
    }

    // ================= RETURN CAR (WITH UNPAID SETTLEMENT BUTTON & LATE PENALTY) =================

    private void returnCar() {

        int selectedRow = rentalTable.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a rental to return.");
            return;
        }

        int rentalId = (int) rentalTable.getValueAt(selectedRow, 0);
        String status = String.valueOf(rentalTable.getValueAt(selectedRow, 6));

        if (!status.toLowerCase().startsWith("active")) {
            JOptionPane.showMessageDialog(this, "This rental is already completed.");
            return;
        }

        double[] details = controller.getReturnDetails(rentalId);
        long overdueDays = (long) details[0];
        double penaltyAmount = details[1];
        double originalTotal = details[2];
        double updatedTotal = details[3];
        double existingUnpaid = details[4];
        double totalUnpaidDue = details[5];

        boolean payUnpaidNow = false;
        String chosenMethod = "Cash";

        if (totalUnpaidDue > 0) {
            JPanel panel = new JPanel(new BorderLayout(0, 10));

            JLabel lblBanner = new JLabel(
                overdueDays > 0
                    ? "Rental #" + rentalId + " is OVERDUE and has an unpaid balance:"
                    : "Rental #" + rentalId + " has an unpaid rental balance:"
            );
            lblBanner.setFont(new Font("Arial", Font.BOLD, 12));

            JPanel breakdown = new JPanel(new GridLayout(0, 2, 10, 6));
            breakdown.add(new JLabel("Base Rental Total:"));
            breakdown.add(new JLabel("\u20B1" + String.format("%,.2f", originalTotal)));

            if (overdueDays > 0) {
                breakdown.add(new JLabel("Overdue Duration:"));
                breakdown.add(new JLabel(overdueDays + " day(s)"));

                breakdown.add(new JLabel("Late Penalty (1.5x daily rate/day):"));
                breakdown.add(new JLabel("\u20B1" + String.format("%,.2f", penaltyAmount)));

                breakdown.add(new JLabel("Updated Rental Total:"));
                breakdown.add(new JLabel("\u20B1" + String.format("%,.2f", updatedTotal)));
            }

            if (existingUnpaid > 0 && overdueDays > 0) {
                breakdown.add(new JLabel("Previous Unpaid Balance:"));
                breakdown.add(new JLabel("\u20B1" + String.format("%,.2f", existingUnpaid)));
            }

            JLabel lblDueTitle = new JLabel("Total Amount Due:");
            lblDueTitle.setFont(new Font("Arial", Font.BOLD, 12));
            JLabel lblDueValue = new JLabel("\u20B1" + String.format("%,.2f", totalUnpaidDue));
            lblDueValue.setFont(new Font("Arial", Font.BOLD, 12));
            lblDueValue.setForeground(new Color(180, 30, 30));

            breakdown.add(lblDueTitle);
            breakdown.add(lblDueValue);

            JComboBox<String> cbPaymentMethod = new JComboBox<>(new String[] {
                "Cash", "GCash", "Credit Card", "Bank Transfer"
            });
            breakdown.add(new JLabel("Payment Method:"));
            breakdown.add(cbPaymentMethod);

            panel.add(lblBanner, BorderLayout.NORTH);
            panel.add(breakdown, BorderLayout.CENTER);

            String payButtonText = "Pay \u20B1" + String.format("%,.2f", totalUnpaidDue) + " & Return";
            Object[] options = {
                payButtonText,
                "Return (Keep Unpaid)",
                "Cancel"
            };

            int choice = JOptionPane.showOptionDialog(
                this,
                panel,
                "Return Car & Settle Payment",
                JOptionPane.YES_NO_CANCEL_OPTION,
                overdueDays > 0 ? JOptionPane.WARNING_MESSAGE : JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                payButtonText
            );

            if (choice == 2 || choice == JOptionPane.CLOSED_OPTION) {
                return;
            }

            payUnpaidNow = (choice == 0);
            chosenMethod = String.valueOf(cbPaymentMethod.getSelectedItem());
        } else {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Rental #" + rentalId + " is already paid and on time.\nMark car as returned?",
                "Return Car",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) return;
        }

        if (controller.returnCar(rentalId, payUnpaidNow, chosenMethod)) {
            JOptionPane.showMessageDialog(
                this,
                controller.getLastReturnSummary(),
                "Return Completed",
                JOptionPane.INFORMATION_MESSAGE
            );
            refreshData();
        } else {
            JOptionPane.showMessageDialog(
                this,
                errorText("Could not return the car.", controller.getLastError()),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String errorText(String title, String detail) {

        String safe = (detail == null ? "" : detail)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\n", "<br>");

        return "<html><body style='width:380px'>" + title
                + "<br><br>Reason: " + safe + "</body></html>";
    }

    // ================= CARD DESIGN =================

    private JPanel createCard(String title, JLabel lblValue) {

        JPanel card = new JPanel();
        card.setBackground(CARD_COLOR);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(
            BorderFactory.createEmptyBorder(12, 15, 10, 10)
        );

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 12));

        lblValue.setFont(new Font("Arial", Font.BOLD, 25));

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(3));
        card.add(lblValue);

        return card;
    }

    // ================= SMALL BUTTON =================

    private void styleSmallButton(JButton button) {

        button.setFont(new Font("Arial", Font.BOLD, 9));
        button.setFocusPainted(false);
        button.setBackground(new Color(220, 220, 220));
        button.setForeground(Color.BLACK);
        button.setMargin(new Insets(2, 6, 2, 6));
        button.setPreferredSize(new Dimension(95, 23));
    }
}