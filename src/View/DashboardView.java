package View;

import Algorithm.AlgorithmTimer;
import Algorithm.RentalAlgorithms;
import Controller.DashboardController;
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

public class DashboardView extends JFrame {

    // COLORS
    private final Color HEADER_COLOR = new Color(88, 112, 148);
    private final Color SIDEBAR_COLOR = new Color(116, 126, 132);
    private final Color CARD_COLOR = new Color(218, 218, 218);
    private final Color TEXT_COLOR = Color.BLACK;

    // STAT LABELS
    private JLabel lblTotalCars = new JLabel("0");
    private JLabel lblAvailableCars = new JLabel("0");
    private JLabel lblRentedCars = new JLabel("0");
    private JLabel lblTotalCustomers = new JLabel("0");

    // TIMER LABEL
    private JLabel lblAlgorithmTimer = new JLabel("Ready  |  0.000000 sec");
    private final AlgorithmTimer timer = new AlgorithmTimer();

    // ACTIVE RENTALS TABLE MODEL
    private DefaultTableModel model;
    private List<Object[]> activeRentalRows = new ArrayList<>();
    private JComboBox<String> cbSort;
    private JTextField searchField;

    public DashboardView() {

        setTitle("Car Rental Management System");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ================= HEADER =================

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
        subtitle.setForeground(new Color(225, 225, 225));
        subtitle.setFont(new Font("Arial", Font.ITALIC, 12));
        subtitle.setBorder(BorderFactory.createEmptyBorder(2, 25, 8, 0));

        titleGroup.add(title);
        titleGroup.add(subtitle);

        header.add(titleGroup, BorderLayout.WEST);
        header.add(createTimerBadge(), BorderLayout.EAST);

        // ================= SIDEBAR =================

        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR_COLOR);
        sidebar.setPreferredSize(new Dimension(155, 575));
        sidebar.setLayout(new BorderLayout());

        JPanel menuPanel = new JPanel();
        menuPanel.setBackground(SIDEBAR_COLOR);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));

        JLabel menuTitle = new JLabel("MENU");
        menuTitle.setFont(new Font("Arial", Font.BOLD, 15));
        menuTitle.setForeground(Color.BLACK);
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
        btnExit.setFont(new Font("Arial", Font.BOLD, 12));

        JPanel exitPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        exitPanel.setBackground(SIDEBAR_COLOR);
        exitPanel.add(btnExit);

        sidebar.add(menuPanel, BorderLayout.NORTH);
        sidebar.add(exitPanel, BorderLayout.SOUTH);

        // ================= MAIN CONTENT =================

        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBackground(Color.WHITE);
        content.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 15, 20)
        );

        // TOP SECTION: CARDS + ACTION BUTTONS

        JPanel topSection = new JPanel(new BorderLayout(20, 0));
        topSection.setBackground(Color.WHITE);
        topSection.setPreferredSize(new Dimension(900, 230));

        // STATISTICS CARDS

        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        cardsPanel.setBackground(Color.WHITE);

        cardsPanel.add(createCard("TOTAL CARS", lblTotalCars));
        cardsPanel.add(createCard("AVAILABLE CARS", lblAvailableCars));
        cardsPanel.add(createCard("CARS RENTED", lblRentedCars));
        cardsPanel.add(createCard("TOTAL CUSTOMER", lblTotalCustomers));

        topSection.add(cardsPanel, BorderLayout.CENTER);

        // QUICK ACTION BUTTONS

        JPanel actionsPanel = new JPanel();
        actionsPanel.setBackground(Color.WHITE);
        actionsPanel.setPreferredSize(new Dimension(240, 220));
        actionsPanel.setLayout(
            new BoxLayout(actionsPanel, BoxLayout.Y_AXIS)
        );

        JButton btnAddVehicle = createActionButton(
            "Add New Vehicle",
            "Register a new vehicle"
        );

        JButton btnRegisterCustomer = createActionButton(
            "Register a Customer",
            "Create a new customer account"
        );

        JButton btnCreateRental = createActionButton(
            "Create new Rental",
            "Create a new rental transaction"
        );

        actionsPanel.add(btnAddVehicle);
        actionsPanel.add(Box.createVerticalStrut(15));
        actionsPanel.add(btnRegisterCustomer);
        actionsPanel.add(Box.createVerticalStrut(15));
        actionsPanel.add(btnCreateRental);

        topSection.add(actionsPanel, BorderLayout.EAST);

        // ================= ACTIVE RENTALS TABLE =================

        JPanel rentalPanel = new JPanel(new BorderLayout(5, 8));
        rentalPanel.setBackground(Color.WHITE);

        JPanel rentalHeading = new JPanel(new BorderLayout());
        rentalHeading.setBackground(Color.WHITE);

        JLabel rentalTitle = new JLabel("Active Rentals");
        rentalTitle.setFont(new Font("Arial", Font.BOLD, 13));

        searchField = new HintTextField("Search using the ID");
        searchField.setPreferredSize(new Dimension(250, 25));
        searchField.setToolTipText("Search using the rental ID");

        JLabel lblSort = new JLabel("Filter / Sort by:");
        lblSort.setFont(new Font("Arial", Font.PLAIN, 11));

        cbSort = new JComboBox<>(new String[] {
            "Closest to Return",
            "Latest to Oldest",
            "Oldest to Latest"
        });
        cbSort.setFont(new Font("Arial", Font.PLAIN, 11));

        JPanel searchSortPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchSortPanel.setBackground(Color.WHITE);
        searchSortPanel.add(lblSort);
        searchSortPanel.add(cbSort);
        searchSortPanel.add(searchField);

        rentalHeading.add(rentalTitle, BorderLayout.WEST);
        rentalHeading.add(searchSortPanel, BorderLayout.EAST);

        String[] columns = {
            "Rental ID",
            "Brand",
            "Model",
            "Plate Number",
            "Date Taken",
            "Return Date",
            "Status"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Integer.class : String.class;
            }
        };

        JTable rentalTable = new JTable(model);
        rentalTable.setFont(new Font("Arial", Font.PLAIN, 11));
        rentalTable.setRowHeight(25);
        rentalTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 11)
        );

        rentalTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        rentalTable.setFillsViewportHeight(true);

        cbSort.addActionListener(e -> applySearchAndSort("Bubble Sort"));

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { applySearchAndSort("Linear Search"); }
            public void removeUpdate(DocumentEvent e)  { applySearchAndSort("Linear Search"); }
            public void changedUpdate(DocumentEvent e) { applySearchAndSort("Linear Search"); }
        });

        JScrollPane scrollPane = new JScrollPane(rentalTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(
            new Color(190, 190, 190)
        ));

        rentalPanel.add(rentalHeading, BorderLayout.NORTH);
        rentalPanel.add(scrollPane, BorderLayout.CENTER);

        // ADD SECTIONS TO CONTENT

        content.add(topSection, BorderLayout.NORTH);
        content.add(rentalPanel, BorderLayout.CENTER);

        // ================= MAIN LAYOUT =================

        JPanel body = new JPanel(new BorderLayout());
        body.add(sidebar, BorderLayout.WEST);
        body.add(content, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        // ================= NAVIGATION =================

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

        btnAddVehicle.addActionListener(e -> {
            dispose();
            new CarManagementView();
        });

        btnRegisterCustomer.addActionListener(e -> {
            dispose();
            new CustomerView();
        });

        btnCreateRental.addActionListener(e -> {
            dispose();
            new RentalRecordView();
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

        // LOAD DATA FROM THE DATABASE
        refreshStats();
        loadActiveRentals();

        setVisible(true);
    }

    // ================= LOAD STATISTICS =================

    public void refreshStats() {
        int[] stats = new DashboardController().getDashboardStats();

        lblTotalCars.setText(String.valueOf(stats[0]));
        lblAvailableCars.setText(String.valueOf(stats[1]));
        lblRentedCars.setText(String.valueOf(stats[2]));
        lblTotalCustomers.setText(String.valueOf(stats[3]));
    }

    // ================= LOAD ACTIVE RENTALS =================

    public void loadActiveRentals() {
        activeRentalRows = new RentalController().getActiveRentalRows();
        applySearchAndSort("Loaded & Sorted");
    }

    // DSA: Search + Bubble Sort timed via AlgorithmTimer
    private void applySearchAndSort(String actionLabel) {
        String text = searchField.getText().trim();
        int selectedSort = cbSort.getSelectedIndex();

        timer.start();

        List<Object[]> result = RentalAlgorithms.linearSearch(activeRentalRows, text, 0);

        if (selectedSort == 0) {
            RentalAlgorithms.bubbleSortClosestToReturn(result, 5, 6);
        } else if (selectedSort == 1) {
            RentalAlgorithms.bubbleSortByDate(result, 4, false);
        } else {
            RentalAlgorithms.bubbleSortByDate(result, 4, true);
        }

        timer.stopAndDisplay(lblAlgorithmTimer, actionLabel, result.size());

        model.setRowCount(0);
        for (Object[] row : result) {
            String rawStatus = String.valueOf(row[6]);
            String returnDateStr = String.valueOf(row[5]);
            String displayStatus = isOverdue(rawStatus, returnDateStr)
                    ? "Active (Overdue)"
                    : rawStatus;

            model.addRow(new Object[] {
                row[0],
                row[1],
                row[2],
                row[3],
                row[4],
                row[5],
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

    // ================= TIMER BADGE =================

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

    // ================= CARD DESIGN =================

    private JPanel createCard(String title, JLabel lblValue) {

        JPanel card = new JPanel();
        card.setBackground(CARD_COLOR);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 10, 10)
        );

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 12));
        lblTitle.setForeground(TEXT_COLOR);

        lblValue.setFont(new Font("Arial", Font.BOLD, 25));
        lblValue.setForeground(Color.BLACK);

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(3));
        card.add(lblValue);

        return card;
    }

    // ================= SIDEBAR BUTTON DESIGN =================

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

    // ================= QUICK ACTION BUTTON DESIGN =================

    private JButton createActionButton(String title, String description) {

        JButton button = new JButton(
            "<html><b>" + title + "</b><br>" +
            "<font size='2'>" + description + "</font></html>"
        );

        button.setFont(new Font("Arial", Font.PLAIN, 11));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(65, 65, 65));
        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.setBorder(
            BorderFactory.createEmptyBorder(7, 10, 7, 5)
        );

        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(230, 45));
        button.setMaximumSize(new Dimension(230, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        return button;
    }
}