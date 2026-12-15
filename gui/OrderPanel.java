package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import database.LaundryRepository;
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
 * This panel displays persisted orders and controls for creating and tracking them.
 */
public class OrderPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final String[] ORDER_STATUSES = {
        "Received", "Washing", "Ready for Pickup", "Released"
    };

    private final JComboBox<SelectionOption> customerCombo;
    private final JComboBox<SelectionOption> serviceCombo;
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
    private final LaundryRepository repository;
    private OrderSelectionListener orderSelectionListener;
    private Runnable viewReceiptAction;
    private Runnable dataChangedListener;

    private static final class SelectionOption {
        private final String code;
        private final String name;

        private SelectionOption(String code, String name) {
            this.code = code;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /**
     * This constructor creates the order form, filters, actions, and database table.
     */
    public OrderPanel(LaundryRepository repository) throws SQLException {
        super(new BorderLayout(0, 12));
        this.repository = repository;
        setBackground(UIStyle.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 22, 28));
        serviceRates = new HashMap<String, Double>();

        customerCombo = new JComboBox<SelectionOption>();
        customerCombo.setFont(UIStyle.BODY_FONT);
        serviceCombo = new JComboBox<SelectionOption>();
        serviceCombo.setFont(UIStyle.BODY_FONT);
        weightField = UIStyle.createTextField(8);
        rushCheckBox = new JCheckBox("Rush service (+20%)");
        rushCheckBox.setOpaque(false);
        totalLabel = UIStyle.createLabel(formatCurrency(0));
        totalLabel.setFont(UIStyle.BOLD_FONT);
        totalLabel.setForeground(UIStyle.ACCENT_DARK);
        statusFilter = new JComboBox<String>(new String[] {
            "All", "Received", "Washing", "Ready for Pickup", "Released", "Cancelled"
        });
        searchField = UIStyle.createTextField(12);

        tableModel = new DefaultTableModel(new Object[] {
            "Order No.", "Customer", "Service", "Weight", "Total",
            "Status", "Payment", "Date"
        }, 0);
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
        reloadOrders();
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
     * This method updates the displayed charge when form values change.
     */
    private void updateTotalCharge() {
        try {
            double weight = Double.parseDouble(weightField.getText().trim());
            if (!Double.isFinite(weight) || weight < 0) {
                totalLabel.setText("Enter valid weight");
                return;
            }
            SelectionOption selectedService = (SelectionOption) serviceCombo.getSelectedItem();
            String service = selectedService == null ? null : selectedService.name;
            double rate = getDisplayRate(service);
            double total = weight * rate;
            if (rushCheckBox.isSelected()) {
                total = total * 1.20;
            }
            totalLabel.setText(formatCurrency(total));
        } catch (NumberFormatException exception) {
            totalLabel.setText(formatCurrency(0));
        }
    }

    private String formatCurrency(double amount) {
        return String.format(java.util.Locale.US, "\u20B1%,.2f", amount);
    }

    /**
     * This method returns the rate for a loaded service.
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
        SelectionOption customer = (SelectionOption) customerCombo.getSelectedItem();
        SelectionOption service = (SelectionOption) serviceCombo.getSelectedItem();
        String weightText = weightField.getText().trim();
        if (customer == null || service == null) {
            showMessage("Please select a customer and a service.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (weightText.isEmpty()) {
            showMessage("Please enter the order weight in kilograms.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            BigDecimal enteredWeight = new BigDecimal(weightText);
            double weight = enteredWeight.doubleValue();
            if (!Double.isFinite(weight) || weight <= 0) {
                showMessage("Enter a finite weight greater than zero.",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (enteredWeight.stripTrailingZeros().scale() > 3) {
                showMessage("Weight can have at most three decimal places.",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            onCreateOrder(customer.code, service.code, weight, rushCheckBox.isSelected());
        } catch (NumberFormatException exception) {
            showMessage("Enter a valid number for the order weight.",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * This method saves an order and refreshes the table from the database.
     *
     * @param customerName the customer name
     * @param serviceName the service name
     * @param weight the weight in kilograms
     * @param isRush true when rush service is selected
     */
    public void onCreateOrder(String customerCode, String serviceCode,
            double weight, boolean isRush) {
        try {
            String orderNo = repository.createOrder(
                    customerCode, serviceCode, weight, isRush);
            reloadOrders();
            clearForm();
            showMessage("Order " + orderNo + " created successfully.",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException exception) {
            showDatabaseError("Could not save order", exception);
        }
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
    public void onCancelOrder(String orderNo) {
        int row = findOrderModelRow(orderNo);
        if (row < 0) {
            showMessage("Select an order before cancelling.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!"Received".equals(String.valueOf(tableModel.getValueAt(row, 5)))) {
            showMessage("Only orders in Received status can be cancelled.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("Paid".equalsIgnoreCase(String.valueOf(tableModel.getValueAt(row, 6)))) {
            showMessage("A paid order cannot be cancelled.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            repository.updateOrderStatus(orderNo, "Cancelled");
            reloadOrders();
            showMessage("Order " + orderNo + " cancelled.", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException exception) {
            showDatabaseError("Could not cancel order", exception);
        }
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
        if ("Ready for Pickup".equals(currentStatus)
                && !"Paid".equalsIgnoreCase(String.valueOf(tableModel.getValueAt(row, 6)))) {
            showMessage("The order must be fully paid before it can be released.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nextStatus = ORDER_STATUSES[statusIndex + 1];
        try {
            repository.updateOrderStatus(orderNo, nextStatus);
            reloadOrders();
            showMessage("Order " + orderNo + " is now "
                    + nextStatus + ".", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException exception) {
            showDatabaseError("Could not update order status", exception);
        }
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
            String orderNo = String.valueOf(tableModel.getValueAt(row, 0));
            try {
                Double amountPaid = repository.loadPaymentAmount(orderNo);
                orderSelectionListener.onOrderSelected(
                        orderNo,
                        String.valueOf(tableModel.getValueAt(row, 1)),
                        String.valueOf(tableModel.getValueAt(row, 2)),
                        String.valueOf(tableModel.getValueAt(row, 3)),
                        String.valueOf(tableModel.getValueAt(row, 4)),
                        String.valueOf(tableModel.getValueAt(row, 6)),
                        String.valueOf(tableModel.getValueAt(row, 7)),
                        amountPaid == null ? "" : amountPaid.toString());
            } catch (SQLException exception) {
                showDatabaseError("Could not load payment details", exception);
            }
        } else if (orderSelectionListener != null) {
            orderSelectionListener.onOrderSelected("", "", "", "", "", "", "", "");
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
     * This method updates the displayed payment status after a payment is saved.
     *
     * @param orderNo the order number
     */
    public void markOrderPaid(String orderNo) {
        int row = findOrderModelRow(orderNo);
        if (row >= 0) {
            tableModel.setValueAt("PAID", row, 6);
            notifyDataChanged();
        }
    }

    /** Supplies order rows to the report screen. */
    public Object[][] getReportRows() {
        Object[][] rows = new Object[tableModel.getRowCount()][8];
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            for (int column = 0; column < 8; column++) {
                rows[row][column] = tableModel.getValueAt(row, column);
            }
        }
        return rows;
    }

    public void setDataChangedListener(Runnable listener) {
        dataChangedListener = listener;
    }

    private void notifyDataChanged() {
        if (dataChangedListener != null) dataChangedListener.run();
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

    public void reloadOrders() throws SQLException {
        List<Object[]> rows = repository.loadOrders();
        tableModel.setRowCount(0);
        for (Object[] row : rows) {
            tableModel.addRow(row);
        }
        notifyDataChanged();
        onOrderSelected();
    }

    private void showDatabaseError(String action, SQLException exception) {
        showMessage(action + ": " + exception.getMessage(), JOptionPane.ERROR_MESSAGE);
    }

    /**
     * This method replaces the customer names in the order form.
     *
     * @param customerNames the available customer names
     */
    public void setCustomerList(String[][] customerOptions) {
        customerCombo.removeAllItems();
        if (customerOptions != null) {
            for (String[] option : customerOptions) {
                if (option != null && option.length >= 2) {
                    customerCombo.addItem(new SelectionOption(option[0], option[1]));
                }
            }
        }
        updateTotalCharge();
    }

    public void setServiceList(String[][] serviceOptions) {
        serviceRates.clear();
        serviceCombo.removeAllItems();
        if (serviceOptions != null) {
            for (String[] option : serviceOptions) {
                if (option == null || option.length < 3) {
                    showMessage("Each service needs an ID, name, and rate.",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                try {
                    double rate = Double.parseDouble(option[2]);
                    if (!Double.isFinite(rate) || rate <= 0) {
                        throw new NumberFormatException();
                    }
                    serviceRates.put(option[1], Double.valueOf(rate));
                    serviceCombo.addItem(new SelectionOption(option[0], option[1]));
                } catch (NumberFormatException exception) {
                    showMessage("A service has an invalid rate in the database.",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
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
                String weight, String total, String payment, String date,
                String amountPaid);
    }
}
