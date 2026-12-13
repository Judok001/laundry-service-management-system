package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import laundry.db.LaundryDatabase;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.border.EmptyBorder;

/**
 * This panel displays sample orders and the controls for creating and tracking them.
 */
public class OrderPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final String[] ORDER_STATUSES = {
        "Received", "Washing", "Ready for Pickup", "Released"
    };

    private final JComboBox<String> customerCombo;
    private final JComboBox<String> serviceCombo;
    private final JTextField weightField;
    private final JCheckBox rushCheckBox;
    private final JLabel totalLabel;
    private final JComboBox<String> statusFilter;
    private final JTextField searchField;
    private final DefaultTableModel tableModel;
    private final JTable orderTable;
    private final TableRowSorter<DefaultTableModel> tableSorter;
    private final JButton cancelButton;
    private final JButton advanceButton;
    private final JButton receiptButton;
    private final Map<String, Double> serviceRates;
    private final LaundryDatabase database;
    private final Map<String, Long> customerIds = new HashMap<>();
    private final Map<String, Long> serviceIds = new HashMap<>();
    private final Map<String, BigDecimal> payments = new HashMap<>();
    private int nextOrderNumber;
    private OrderSelectionListener orderSelectionListener;
    private Runnable viewReceiptAction;

    /**
     * This constructor creates the order form, filters, actions, and demo table.
     */
    public OrderPanel() {
        this(null);
    }

    public OrderPanel(LaundryDatabase database) {
        super(new BorderLayout(0, 12));
        this.database = database;
        setBackground(UIStyle.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 22, 28));
        serviceRates = new HashMap<String, Double>();

        customerCombo = new JComboBox<String>();
        customerCombo.setFont(UIStyle.BODY_FONT);
        serviceCombo = new JComboBox<String>();
        serviceCombo.setFont(UIStyle.BODY_FONT);
        weightField = UIStyle.createTextField(8);
        rushCheckBox = new JCheckBox("Rush service (+20%)");
        rushCheckBox.setOpaque(false);
        totalLabel = UIStyle.createLabel("$0.00");
        totalLabel.setFont(UIStyle.BOLD_FONT);
        totalLabel.setForeground(UIStyle.ACCENT_DARK);
        statusFilter = new JComboBox<String>(new String[] {
            "All", "Received", "Washing", "Ready for Pickup", "Released", "Cancelled"
        });
        searchField = UIStyle.createTextField(12);

        tableModel = new DefaultTableModel(new Object[] {
            "Order No.", "Customer", "Service", "Weight", "Total",
            "Status", "Payment", "Date"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        orderTable = new JTable(tableModel);
        UIStyle.styleTable(orderTable);
        orderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableSorter = new TableRowSorter<DefaultTableModel>(tableModel);
        orderTable.setRowSorter(tableSorter);

        cancelButton = UIStyle.createButton("Cancel Order");
        advanceButton = UIStyle.createButton("Advance Status");
        receiptButton = UIStyle.createButton("View Receipt");
        cancelButton.setEnabled(false);
        advanceButton.setEnabled(false);
        receiptButton.setEnabled(false);

        add(createTopArea(), BorderLayout.NORTH);
        add(new JScrollPane(orderTable), BorderLayout.CENTER);
        add(createActionArea(), BorderLayout.SOUTH);
        connectActions();
        if (database == null) {
            loadDummyData();
        }
        updateTotalCharge();
    }

    /**
     * This method creates the title, order form, and table filters.
     *
     * @return the top area
     */
    private JPanel createTopArea() {
        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(UIStyle.createTitleLabel("Orders"), BorderLayout.NORTH);

        JPanel formArea = new JPanel(new BorderLayout(0, 9));
        formArea.setOpaque(false);
        JPanel fields = new JPanel(new GridLayout(2, 3, 10, 8));
        fields.setOpaque(false);
        fields.add(createFieldGroup("Customer", customerCombo));
        fields.add(createFieldGroup("Service", serviceCombo));
        fields.add(createFieldGroup("Weight (kg)", weightField));
        fields.add(createFieldGroup("Rush service", rushCheckBox));
        fields.add(createFieldGroup("Total Charge", totalLabel));
        fields.add(new JPanel());
        fields.getComponent(5).setVisible(false);
        formArea.add(fields, BorderLayout.CENTER);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        filters.add(UIStyle.createLabel("Status"));
        filters.add(statusFilter);
        filters.add(UIStyle.createLabel("Order number"));
        filters.add(searchField);
        JButton searchButton = UIStyle.createButton("Search");
        filters.add(searchButton);
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                applyOrderFilters();
            }
        });
        searchField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                applyOrderFilters();
            }
        });
        formArea.add(filters, BorderLayout.SOUTH);
        top.add(formArea, BorderLayout.CENTER);
        return top;
    }

    /**
     * This method creates a simple label and control group.
     *
     * @param labelText the field label
     * @param control the input control
     * @return the field group
     */
    private JPanel createFieldGroup(String labelText, java.awt.Component control) {
        JPanel group = new JPanel(new BorderLayout(0, 4));
        group.setOpaque(false);
        group.add(UIStyle.createLabel(labelText), BorderLayout.NORTH);
        group.add(control, BorderLayout.CENTER);
        return group;
    }

    /**
     * This method creates the order action buttons.
     *
     * @return the action row
     */
    private JPanel createActionArea() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton createButton = UIStyle.createPrimaryButton("Create Order");
        JButton clearButton = UIStyle.createButton("Clear");
        actions.add(createButton);
        actions.add(cancelButton);
        actions.add(clearButton);
        actions.add(advanceButton);
        actions.add(receiptButton);
        actions.setBorder(new EmptyBorder(4, 0, 0, 0));

        createButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                createOrderFromForm();
            }
        });
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                confirmCancelOrder();
            }
        });
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                clearForm();
            }
        });
        advanceButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                advanceSelectedOrder();
            }
        });
        receiptButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                openSelectedReceipt();
            }
        });
        weightField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                createOrderFromForm();
            }
        });
        return actions;
    }

    /**
     * This method connects input changes and table selection to the order controls.
     */
    private void connectActions() {
        customerCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                updateTotalCharge();
            }
        });
        serviceCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                updateTotalCharge();
            }
        });
        rushCheckBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                updateTotalCharge();
            }
        });
        weightField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                updateTotalCharge();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                updateTotalCharge();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                updateTotalCharge();
            }
        });
        statusFilter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                applyOrderFilters();
            }
        });
        orderTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent event) {
                if (!event.getValueIsAdjusting()) {
                    onOrderSelected();
                }
            }
        });
    }

    /**
     * This method loads the temporary sample order rows.
     */
    private void loadDummyData() {
        serviceRates.clear();
        serviceRates.put("Wash & Fold", Double.valueOf(45.0));
        serviceRates.put("Dry Cleaning", Double.valueOf(90.0));
        serviceRates.put("Bedding", Double.valueOf(65.0));
        customerCombo.addItem("Ava Santos");
        customerCombo.addItem("Noah Reyes");
        customerCombo.addItem("Mia Cruz");
        serviceCombo.addItem("Wash & Fold");
        serviceCombo.addItem("Dry Cleaning");
        serviceCombo.addItem("Bedding");
        tableModel.setRowCount(0);
        tableModel.addRow(new Object[] {
            "O1001", "Ava Santos", "Wash & Fold", "2.0", "90.00",
            "Received", "Unpaid", "2026-12-01"
        });
        tableModel.addRow(new Object[] {
            "O1002", "Noah Reyes", "Dry Cleaning", "1.5", "135.00",
            "Washing", "Unpaid", "2026-12-02"
        });
        tableModel.addRow(new Object[] {
            "O1003", "Mia Cruz", "Bedding", "3.0", "195.00",
            "Ready for Pickup", "Paid", "2026-12-03"
        });
        nextOrderNumber = 1004;
    }

    /**
     * This method updates the displayed charge when form values change.
     */
    private void updateTotalCharge() {
        try {
            BigDecimal weight = new BigDecimal(weightField.getText().trim())
                    .setScale(3, RoundingMode.UNNECESSARY);
            if (weight.signum() < 0 || weight.precision() > 8) {
                totalLabel.setText("Enter valid weight");
                return;
            }
            String service = (String) serviceCombo.getSelectedItem();
            BigDecimal total = weight.multiply(BigDecimal.valueOf(getDisplayRate(service)));
            if (rushCheckBox.isSelected()) {
                total = total.multiply(new BigDecimal("1.20"));
            }
            totalLabel.setText("$" + total.setScale(2, RoundingMode.HALF_UP).toPlainString());
        } catch (NumberFormatException | ArithmeticException exception) {
            totalLabel.setText(weightField.getText().isBlank() ? "$0.00" : "Enter valid weight");
        }
    }

    /**
     * This method returns a temporary display rate for the sample services.
     *
     * @param service the selected service name
     * @return the sample rate per kilogram
     */
    private double getDisplayRate(String service) {
        Double rate = serviceRates.get(service);
        if (rate == null) {
            return 0.0;
        }
        return rate.doubleValue();
    }

    /**
     * This method validates the form and calls the create-order hook.
     */
    private void createOrderFromForm() {
        String customer = (String) customerCombo.getSelectedItem();
        String service = (String) serviceCombo.getSelectedItem();
        String weightText = weightField.getText().trim();
        if (customer == null || service == null || customer.isEmpty() || service.isEmpty()) {
            showMessage("Select a customer and a service. Add them on their screens first if needed.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (weightText.isEmpty()) {
            showMessage("Please enter the order weight in kilograms.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (database != null) {
                BigDecimal weight = new BigDecimal(weightText).setScale(3, RoundingMode.UNNECESSARY);
                if (weight.signum() <= 0 || weight.precision() > 8) {
                    throw new NumberFormatException();
                }
                saveOrder(customer, service, weight, rushCheckBox.isSelected());
                return;
            }
            double weight = Double.parseDouble(weightText);
            if (!Double.isFinite(weight) || weight <= 0) {
                showMessage("Enter a finite weight greater than zero.",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            onCreateOrder(customer, service, weight, rushCheckBox.isSelected());
        } catch (NumberFormatException | ArithmeticException exception) {
            showMessage("Enter a positive weight under 100,000 kg with up to three decimal places.",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * This method creates a temporary order row and marks the logic hook.
     *
     * @param customerName the customer name
     * @param serviceName the service name
     * @param weight the weight in kilograms
     * @param isRush true when rush service is selected
     */
    // TODO: connect to logic
    public void onCreateOrder(String customerName, String serviceName,
            double weight, boolean isRush) {
        if (database != null) {
            saveOrder(customerName, serviceName, BigDecimal.valueOf(weight), isRush);
            return;
        }
        double total = weight * getDisplayRate(serviceName);
        if (isRush) {
            total = total * 1.20;
        }
        String orderNo = String.format("O%d", nextOrderNumber++);
        tableModel.addRow(new Object[] {
            orderNo, customerName, serviceName, String.format("%.2f", weight),
            String.format("%.2f", total), "Received", "Unpaid", LocalDate.now().toString()
        });
        clearForm();
        showMessage("Order " + orderNo + " created successfully.",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * This method asks before cancelling the selected order.
     */
    private void confirmCancelOrder() {
        int row = orderTable.getSelectedRow();
        if (row < 0) {
            showMessage("Select an order before cancelling.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String orderNo = String.valueOf(orderTable.getValueAt(row, 0));
        int answer = JOptionPane.showConfirmDialog(this,
                "Cancel order " + orderNo + "?",
                "Confirm Cancel", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            onCancelOrder(orderNo);
        }
    }

    /**
     * This method removes a temporary order row and marks the logic hook.
     *
     * @param orderNo the order number
     */
    // TODO: connect to logic
    public void onCancelOrder(String orderNo) {
        int row = findOrderModelRow(orderNo);
        if (row < 0) {
            showMessage("Select an order before cancelling.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (database != null) {
            saveStatus(orderNo, String.valueOf(tableModel.getValueAt(row, 5)), "Cancelled");
            return;
        }
        tableModel.removeRow(row);
        showMessage("Order " + orderNo + " cancelled.", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * This method advances the selected order to the next sample status.
     */
    private void advanceSelectedOrder() {
        int selectedViewRow = orderTable.getSelectedRow();
        if (selectedViewRow < 0) {
            showMessage("Select an order before advancing its status.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = orderTable.convertRowIndexToModel(selectedViewRow);
        String orderNo = String.valueOf(tableModel.getValueAt(modelRow, 0));
        onAdvanceStatus(orderNo);
    }

    /**
     * This method advances an order status and marks the logic hook.
     *
     * @param orderNo the order number
     */
    // TODO: connect to logic
    public void onAdvanceStatus(String orderNo) {
        int row = findOrderModelRow(orderNo);
        if (row < 0) {
            showMessage("Select an order before advancing its status.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String currentStatus = String.valueOf(tableModel.getValueAt(row, 5));
        int statusIndex = findStatusIndex(currentStatus);
        if (statusIndex < 0 || statusIndex >= ORDER_STATUSES.length - 1) {
            showMessage("This order is already at its final status.",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (database != null) {
            saveStatus(orderNo, currentStatus, ORDER_STATUSES[statusIndex + 1]);
            return;
        }
        tableModel.setValueAt(ORDER_STATUSES[statusIndex + 1], row, 5);
        showMessage("Order " + orderNo + " is now "
                + ORDER_STATUSES[statusIndex + 1] + ".", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * This method finds the position of a status in the order sequence.
     *
     * @param status the status to find
     * @return the status position, or -1 when it is not known
     */
    private int findStatusIndex(String status) {
        for (int i = 0; i < ORDER_STATUSES.length; i++) {
            if (ORDER_STATUSES[i].equals(status)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * This method sends the selected order to the receipt/payment panel.
     */
    private void openSelectedReceipt() {
        if (orderTable.getSelectedRow() < 0) {
            showMessage("Select an order before viewing its receipt.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        onOrderSelected();
        if (viewReceiptAction != null) {
            viewReceiptAction.run();
        }
    }

    /**
     * This method refreshes the payment panel when an order is selected.
     */
    private void onOrderSelected() {
        int selectedViewRow = orderTable.getSelectedRow();
        boolean hasSelection = selectedViewRow >= 0;
        cancelButton.setEnabled(hasSelection);
        advanceButton.setEnabled(hasSelection);
        receiptButton.setEnabled(hasSelection);
        if (hasSelection && orderSelectionListener != null) {
            int row = orderTable.convertRowIndexToModel(selectedViewRow);
            orderSelectionListener.onOrderSelected(
                    String.valueOf(tableModel.getValueAt(row, 0)),
                    String.valueOf(tableModel.getValueAt(row, 1)),
                    String.valueOf(tableModel.getValueAt(row, 2)),
                    String.valueOf(tableModel.getValueAt(row, 3)),
                    String.valueOf(tableModel.getValueAt(row, 4)),
                    String.valueOf(tableModel.getValueAt(row, 6)),
                    String.valueOf(tableModel.getValueAt(row, 7)));
        }
    }

    /**
     * This method applies the status and order number table filters.
     */
    private void applyOrderFilters() {
        List<RowFilter<Object, Object>> filters = new ArrayList<RowFilter<Object, Object>>();
        String selectedStatus = (String) statusFilter.getSelectedItem();
        if (selectedStatus != null && !"All".equals(selectedStatus)) {
            filters.add(RowFilter.regexFilter("^" + java.util.regex.Pattern.quote(selectedStatus) + "$", 5));
        }
        String query = searchField.getText().trim();
        if (!query.isEmpty()) {
            filters.add(RowFilter.regexFilter(
                    "(?i)" + java.util.regex.Pattern.quote(query), 0));
        }
        if (filters.isEmpty()) {
            tableSorter.setRowFilter(null);
        } else {
            tableSorter.setRowFilter(RowFilter.andFilter(filters));
        }
    }

    /**
     * This method clears the order form fields.
     */
    private void clearForm() {
        weightField.setText("");
        rushCheckBox.setSelected(false);
        orderTable.clearSelection();
        updateTotalCharge();
    }

    /**
     * This method returns the current table row for an order number as a model index.
     *
     * @param orderNo the order number to find
     * @return the row index, or -1 when it is not in the table
     */
    private int findOrderModelRow(String orderNo) {
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            if (orderNo.equals(String.valueOf(tableModel.getValueAt(row, 0)))) {
                return row;
            }
        }
        return -1;
    }

    /**
     * This method changes the sample payment status for the given order.
     *
     * @param orderNo the order number
     */
    public void markOrderPaid(String orderNo) {
        int row = findOrderModelRow(orderNo);
        if (row >= 0) {
            tableModel.setValueAt("Paid", row, 6);
        }
    }

    /**
     * This method replaces all order table rows with supplied data.
     *
     * @param rows rows containing the eight order columns
     */
    public void refreshTable(Object[][] rows) {
        tableModel.setRowCount(0);
        if (rows != null) {
            for (Object[] row : rows) {
                tableModel.addRow(row);
            }
        }
    }

    void loadDatabaseData() throws SQLException {
        var customers = database.customers();
        var services = database.services();
        customerIds.clear();
        serviceIds.clear();
        String[] customerLabels = customers.stream().map(customer -> {
            String label = customer.name() + " (" + customer.code() + ")";
            customerIds.put(label, customer.id());
            return label;
        }).toArray(String[]::new);
        String[] serviceNames = services.stream().map(service -> {
            serviceIds.put(service.name(), service.id());
            return service.name();
        }).toArray(String[]::new);
        double[] rates = services.stream().mapToDouble(service -> service.rate().doubleValue()).toArray();
        var customer = customerCombo.getSelectedItem();
        var service = serviceCombo.getSelectedItem();
        setCustomerList(customerLabels);
        setServiceList(serviceNames, rates);
        if (customerIds.containsKey(customer)) {
            customerCombo.setSelectedItem(customer);
        }
        if (serviceIds.containsKey(service)) {
            serviceCombo.setSelectedItem(service);
        }
        loadOrders(null);
    }

    BigDecimal paymentFor(String orderNo) {
        return payments.get(orderNo);
    }

    void loadOrders(String selectedOrderNo) throws SQLException {
        if (selectedOrderNo == null && orderTable.getSelectedRow() >= 0) {
            selectedOrderNo = String.valueOf(orderTable.getValueAt(orderTable.getSelectedRow(), 0));
        }
        var orders = database.orders();
        payments.clear();
        Object[][] rows = orders.stream().map(order -> {
            if (order.tendered() != null) {
                payments.put(order.number(), order.tendered());
            }
            return new Object[] {order.number(), order.customer(), order.service(), order.weight().toPlainString(),
                order.total().toPlainString(), displayStatus(order.status()),
                "PAID".equals(order.payment()) ? "Paid" : "Unpaid", order.date().toString()};
        }).toArray(Object[][]::new);
        refreshTable(rows);
        if (selectedOrderNo != null) {
            int modelRow = findOrderModelRow(selectedOrderNo);
            if (modelRow >= 0) {
                int viewRow = orderTable.convertRowIndexToView(modelRow);
                if (viewRow >= 0) {
                    orderTable.setRowSelectionInterval(viewRow, viewRow);
                    orderTable.scrollRectToVisible(orderTable.getCellRect(viewRow, 0, true));
                }
            }
        }
    }

    private void saveOrder(String customer, String service, BigDecimal weight, boolean rush) {
        Long customerId = customerIds.get(customer);
        Long serviceId = serviceIds.get(service);
        if (customerId == null || serviceId == null) {
            showMessage("Select a customer and a service. Add them on their screens first if needed.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String orderNo;
        try {
            orderNo = database.createOrder(customerId, serviceId, weight, rush);
        } catch (SQLException exception) {
            showMessage("Could not confirm the order was saved. " + exception.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        clearForm();
        statusFilter.setSelectedItem("All");
        searchField.setText("");
        refreshAfterSave(orderNo, "Order " + orderNo + " saved.");
    }

    private void saveStatus(String orderNo, String current, String next) {
        try {
            database.changeStatus(orderNo, statusCode(current), statusCode(next));
        } catch (SQLException exception) {
            showMessage(exception.getMessage(), JOptionPane.WARNING_MESSAGE);
            return;
        }
        refreshAfterSave(orderNo, "Order " + orderNo + " is now " + next + ".");
    }

    private void refreshAfterSave(String orderNo, String message) {
        try {
            loadOrders(orderNo);
            showMessage(message, JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException exception) {
            showMessage(message + " Reopen Orders to refresh the list.", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static String statusCode(String status) {
        return status.toUpperCase(java.util.Locale.ROOT).replace(' ', '_');
    }

    static String displayStatus(String status) {
        return switch (status) {
            case "RECEIVED" -> "Received";
            case "WASHING" -> "Washing";
            case "READY_FOR_PICKUP" -> "Ready for Pickup";
            case "RELEASED" -> "Released";
            case "CANCELLED" -> "Cancelled";
            default -> status;
        };
    }

    /**
     * This method replaces the customer names in the order form.
     *
     * @param customerNames the available customer names
     */
    public void setCustomerList(String[] customerNames) {
        customerCombo.removeAllItems();
        if (customerNames != null) {
            for (String name : customerNames) {
                customerCombo.addItem(name);
            }
        }
        updateTotalCharge();
    }

    /**
     * This method replaces the service names in the order form.
     *
     * @param serviceNames the available service names
     */
    public void setServiceList(String[] serviceNames) {
        serviceCombo.removeAllItems();
        if (serviceNames != null) {
            for (String name : serviceNames) {
                serviceCombo.addItem(name);
            }
        }
        updateTotalCharge();
    }

    /**
     * This method replaces the service list and its per-kilogram rates.
     *
     * @param serviceNames the available service names
     * @param ratesPerKg the matching service rates
     */
    public void setServiceList(String[] serviceNames, double[] ratesPerKg) {
        if (serviceNames == null || ratesPerKg == null
                || serviceNames.length != ratesPerKg.length) {
            showMessage("Provide one rate for each service name.",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        for (double rate : ratesPerKg) {
            if (!Double.isFinite(rate) || rate < 0) {
                showMessage("Service rates must be finite numbers that are zero or higher.",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        setServiceList(serviceNames);
        serviceRates.clear();
        for (int i = 0; i < serviceNames.length; i++) {
            serviceRates.put(serviceNames[i], Double.valueOf(ratesPerKg[i]));
        }
        updateTotalCharge();
    }

    /**
     * This method connects order selection to another panel.
     *
     * @param listener the listener to call when a row is selected
     */
    public void setOrderSelectionListener(OrderSelectionListener listener) {
        orderSelectionListener = listener;
        onOrderSelected();
    }

    /**
     * This method sets the action used to open the payment and receipt panel.
     *
     * @param action the navigation action
     */
    public void setViewReceiptAction(Runnable action) {
        viewReceiptAction = action;
    }

    /**
     * This method displays an information, warning, or error message.
     *
     * @param message the text to display
     * @param messageType a JOptionPane message type
     */
    public void showMessage(String message, int messageType) {
        JOptionPane.showMessageDialog(this, message, "Orders", messageType);
    }

    /**
     * This interface sends selected order details to the payment panel.
     */
    public interface OrderSelectionListener {

        /**
         * This method receives the details of the selected order.
         *
         * @param orderNo the order number
         * @param customer the customer name
         * @param service the service name
         * @param weight the order weight
         * @param total the order charge
         * @param payment the payment status
         * @param date the order date
         */
        void onOrderSelected(String orderNo, String customer, String service,
                String weight, String total, String payment, String date);
    }
}
