package View;

import Algorithm.AlgorithmTimer;
import Algorithm.RentalAlgorithms;
import Controller.CustomerController;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerView extends JFrame {

    private final Color HEADER_COLOR = new Color(88, 112, 148);
    private final Color SIDEBAR_COLOR = new Color(116, 126, 132);
    private final Color CONTENT_COLOR = Color.WHITE;
    private final Color CARD_COLOR = new Color(218, 218, 218);

    private final CustomerController controller = new CustomerController();

    // {id, first_name, last_name, contact_number, email, address, license_number}
    private List<Object[]> customerRows = new ArrayList<>();
    private List<Object[]> displayedCustomerRows = new ArrayList<>();

    private JLabel lblTotalCustomers = new JLabel("0");

    // TIMER LABEL
    private JLabel lblAlgorithmTimer = new JLabel("Ready  |  0.000000 sec");
    private final AlgorithmTimer timer = new AlgorithmTimer();

    private JTable customerTable;
    private DefaultTableModel model;
    private JTextField searchField;

    public CustomerView() {

        setTitle("Car Rental Management System");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // HEADER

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

        // SIDEBAR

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

        // MAIN CONTENT

        JPanel content = new JPanel(new BorderLayout(0, 15));
        content.setBackground(CONTENT_COLOR);
        content.setBorder(
            BorderFactory.createEmptyBorder(15, 25, 25, 25)
        );

        JLabel sectionTitle = new JLabel("Customer Management");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
        sectionTitle.setForeground(Color.BLACK);

        // STATISTICS CARDS

        JPanel statsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        statsPanel.setBackground(CONTENT_COLOR);

        JPanel emptySpace = new JPanel();
        emptySpace.setBackground(CONTENT_COLOR);

        statsPanel.add(createCard("TOTAL CUSTOMERS", lblTotalCustomers));
        statsPanel.add(emptySpace);

        // CUSTOMER RECORDS

        JPanel recordsPanel = new JPanel(new BorderLayout(0, 10));
        recordsPanel.setBackground(CONTENT_COLOR);

        JPanel recordsHeader = new JPanel(new BorderLayout());
        recordsHeader.setBackground(CONTENT_COLOR);

        JLabel recordsTitle = new JLabel("Customer Records");
        recordsTitle.setForeground(Color.BLACK);
        recordsTitle.setFont(new Font("Arial", Font.BOLD, 15));

        JPanel toolsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolsPanel.setBackground(CONTENT_COLOR);

        JButton btnAdd = new JButton("ADD");
        JButton btnEdit = new JButton("EDIT");
        JButton btnDelete = new JButton("DELETE");
        JButton btnShowDetails = new JButton("SHOW DETAILS");

        styleSmallButton(btnAdd, 78);
        styleSmallButton(btnEdit, 78);
        styleSmallButton(btnDelete, 78);
        styleSmallButton(btnShowDetails, 112);

        searchField = new HintTextField("Search by typing the ID");
        searchField.setPreferredSize(new Dimension(250, 23));
        searchField.setToolTipText("Search by typing the customer ID");

        toolsPanel.add(btnAdd);
        toolsPanel.add(btnEdit);
        toolsPanel.add(btnDelete);
        toolsPanel.add(btnShowDetails);
        toolsPanel.add(searchField);

        recordsHeader.add(recordsTitle, BorderLayout.NORTH);
        recordsHeader.add(toolsPanel, BorderLayout.CENTER);

        // TABLE

        String[] columns = {
            "Customer ID",
            "First Name",
            "Last Name",
            "Contact Number",
            "Email",
            "License Number"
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

        customerTable = new JTable(model);
        customerTable.setRowHeight(30);
        customerTable.setFont(new Font("Arial", Font.PLAIN, 12));
        customerTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        customerTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );
        customerTable.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(customerTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        recordsPanel.add(recordsHeader, BorderLayout.NORTH);
        recordsPanel.add(scrollPane, BorderLayout.CENTER);

        // LAYOUT

        JPanel topPanel = new JPanel(new BorderLayout(0, 12));
        topPanel.setBackground(CONTENT_COLOR);

        topPanel.add(sectionTitle, BorderLayout.NORTH);
        topPanel.add(statsPanel, BorderLayout.CENTER);

        content.add(topPanel, BorderLayout.NORTH);
        content.add(recordsPanel, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout());
        body.add(sidebar, BorderLayout.WEST);
        body.add(content, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        // SEARCH FILTER

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { applySearch("Linear Search"); }
            public void removeUpdate(DocumentEvent e)  { applySearch("Linear Search"); }
            public void changedUpdate(DocumentEvent e) { applySearch("Linear Search"); }
        });

        // ADD / EDIT / DELETE / SHOW DETAILS

        btnAdd.addActionListener(e -> addCustomer());
        btnEdit.addActionListener(e -> editCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnShowDetails.addActionListener(e -> showCustomerDetails());

        // NAVIGATION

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

        // LOAD DATA FROM THE DATABASE
        refreshData();

        setVisible(true);
    }

    // ================= LOAD DATA =================

    private void refreshData() {
        customerRows = controller.getAllCustomerRows();
        applySearch("Loaded & Sorted");
        lblTotalCustomers.setText(String.valueOf(controller.getTotalCustomers()));
    }

    // DSA: Search + Bubble Sort timed via AlgorithmTimer
    private void applySearch(String actionLabel) {
        String text = searchField.getText().trim();

        timer.start();

        List<Object[]> result = RentalAlgorithms.linearSearch(customerRows, text, 0);
        RentalAlgorithms.bubbleSortById(result, 0, true);

        timer.stopAndDisplay(lblAlgorithmTimer, actionLabel, result.size());

        displayedCustomerRows = result;
        model.setRowCount(0);

        for (Object[] c : displayedCustomerRows) {
            model.addRow(new Object[] {
                c[0],   // Customer ID
                c[1],   // First Name
                c[2],   // Last Name
                c[3],   // Contact Number
                c[4],   // Email
                c[6]    // License Number
            });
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

    // ================= SHOW DETAILS =================

    private void showCustomerDetails() {

        int selectedRow = customerTable.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a customer to view details.");
            return;
        }

        Object[] c = displayedCustomerRows.get(selectedRow);

        String email = valueOrEmpty(c[4]).isEmpty() ? "N/A" : valueOrEmpty(c[4]);
        String address = valueOrEmpty(c[5]).isEmpty() ? "N/A" : valueOrEmpty(c[5]);
        String license = valueOrEmpty(c[6]).isEmpty() ? "N/A" : valueOrEmpty(c[6]);

        JPanel detailsPanel = new JPanel(new GridLayout(0, 2, 14, 8));
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        addDetailRow(detailsPanel, "Customer ID:", String.valueOf(c[0]));
        addDetailRow(detailsPanel, "First Name:", valueOrEmpty(c[1]));
        addDetailRow(detailsPanel, "Last Name:", valueOrEmpty(c[2]));
        addDetailRow(detailsPanel, "Contact Number:", valueOrEmpty(c[3]));
        addDetailRow(detailsPanel, "Email:", email);
        addDetailRow(detailsPanel, "Address:", address);
        addDetailRow(detailsPanel, "License Number:", license);

        JOptionPane.showMessageDialog(
            this,
            detailsPanel,
            "Customer Details",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void addDetailRow(JPanel panel, String labelText, String valueText) {
        JLabel lblKey = new JLabel(labelText);
        lblKey.setFont(new Font("Arial", Font.BOLD, 12));

        JLabel lblVal = new JLabel(valueText);
        lblVal.setFont(new Font("Arial", Font.PLAIN, 12));

        panel.add(lblKey);
        panel.add(lblVal);
    }

    // ================= ADD =================

    private void addCustomer() {

        String[] v = showCustomerDialog("Add New Customer", null);

        if (v == null) return;

        boolean saved = controller.addCustomer(v[0], v[1], v[2], v[3], v[4], v[5]);

        if (saved) {
            JOptionPane.showMessageDialog(this, "Customer added successfully.");
            refreshData();
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Could not add the customer.",
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= EDIT =================

    private void editCustomer() {

        int selectedRow = customerTable.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a customer to edit.");
            return;
        }

        Object[] customer = displayedCustomerRows.get(selectedRow);

        String[] v = showCustomerDialog("Edit Customer", customer);

        if (v == null) return;

        boolean saved = controller.updateCustomer(
            (int) customer[0], v[0], v[1], v[2], v[3], v[4], v[5]
        );

        if (saved) {
            JOptionPane.showMessageDialog(this, "Customer updated successfully.");
            refreshData();
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Could not update the customer.",
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= DELETE =================

    private void deleteCustomer() {

        int selectedRow = customerTable.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a customer to delete.");
            return;
        }

        Object[] customer = displayedCustomerRows.get(selectedRow);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete customer " + customer[1] + " " + customer[2] + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        if (controller.deleteCustomer((int) customer[0])) {
            JOptionPane.showMessageDialog(this, "Customer deleted successfully.");
            refreshData();
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Could not delete the customer.\nThey may have rental records.",
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= ADD / EDIT FORM =================

    private String[] showCustomerDialog(String dialogTitle, Object[] customer) {

        JTextField txtFirstName = new JTextField(customer == null ? "" : String.valueOf(customer[1]));
        JTextField txtLastName = new JTextField(customer == null ? "" : String.valueOf(customer[2]));
        JTextField txtContact = new JTextField(customer == null ? "" : String.valueOf(customer[3]));
        JTextField txtEmail = new JTextField(customer == null ? "" : valueOrEmpty(customer[4]));
        JTextField txtAddress = new JTextField(customer == null ? "" : valueOrEmpty(customer[5]));
        JTextField txtLicense = new JTextField(customer == null ? "" : valueOrEmpty(customer[6]));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("First Name:"));
        form.add(txtFirstName);
        form.add(new JLabel("Last Name:"));
        form.add(txtLastName);
        form.add(new JLabel("Contact Number:"));
        form.add(txtContact);
        form.add(new JLabel("Email (optional):"));
        form.add(txtEmail);
        form.add(new JLabel("Address (optional):"));
        form.add(txtAddress);
        form.add(new JLabel("License Number:"));
        form.add(txtLicense);

        while (true) {

            int result = JOptionPane.showConfirmDialog(
                this,
                form,
                dialogTitle,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) return null;

            String firstName = txtFirstName.getText().trim();
            String lastName = txtLastName.getText().trim();
            String contact = txtContact.getText().trim();
            String email = txtEmail.getText().trim();
            String address = txtAddress.getText().trim();
            String license = txtLicense.getText().trim();

            if (firstName.isEmpty() || lastName.isEmpty() || contact.isEmpty() || license.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "First Name, Last Name, Contact Number, and License Number are required."
                );
                continue;
            }

            if (!contact.matches("[0-9+\\-()\\s]{7,20}")) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid contact number."
                );
                continue;
            }

            if (!email.isEmpty() && !email.contains("@")) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid email address."
                );
                continue;
            }

            if (licenseAlreadyUsed(license, customer)) {
                JOptionPane.showMessageDialog(
                    this,
                    "This license number is already registered to another customer."
                );
                continue;
            }

            return new String[] { firstName, lastName, contact, email, address, license };
        }
    }

    private boolean licenseAlreadyUsed(String license, Object[] editing) {

        for (Object[] c : customerRows) {

            if (editing != null && c[0].equals(editing[0])) continue;

            if (c[6] != null && license.equalsIgnoreCase(String.valueOf(c[6]))) {
                return true;
            }
        }

        return false;
    }

    private String valueOrEmpty(Object value) {
        return value == null ? "" : String.valueOf(value);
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

    // ================= SIDEBAR BUTTON =================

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

    // ================= SMALL BUTTON =================

    private void styleSmallButton(JButton button, int width) {

        button.setFont(new Font("Arial", Font.BOLD, 9));
        button.setFocusPainted(false);
        button.setBackground(new Color(220, 220, 220));
        button.setForeground(Color.BLACK);
        button.setMargin(new Insets(2, 6, 2, 6));
        button.setPreferredSize(new Dimension(width, 23));
    }
}