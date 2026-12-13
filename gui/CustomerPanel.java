package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import laundry.db.LaundryDatabase;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;

/**
 * Displays and manages customer records.
 */
public class CustomerPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JTextField idField;
    private final JTextField nameField;
    private final JTextField contactField;
    private final JTextField addressField;
    private final JTextField searchField;
    private final DefaultTableModel tableModel;
    private final JTable customerTable;
    private final LaundryDatabase database;
    private final JButton updateButton;
    private final JButton deleteButton;

    /**
     * Creates the customer screen in demo mode.
     */
    public CustomerPanel() {
        this(null);
    }

    public CustomerPanel(LaundryDatabase database) {
        super(new BorderLayout(0, 14));
        this.database = database;
        setBackground(UIStyle.BACKGROUND);
        setBorder(new EmptyBorder(28, 30, 26, 30));

        idField = UIStyle.createTextField(12);
        idField.setEditable(false);
        idField.setBackground(new java.awt.Color(238, 242, 244));
        nameField = UIStyle.createTextField(18);
        contactField = UIStyle.createTextField(18);
        addressField = UIStyle.createTextField(18);
        searchField = UIStyle.createTextField(16);

        tableModel = new DefaultTableModel(new Object[] {
            "Customer ID", "Name", "Contact Number", "Address"
        }, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        customerTable = new JTable(tableModel);
        UIStyle.styleTable(customerTable);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        updateButton = UIStyle.createButton("Update");
        deleteButton = UIStyle.createButton("Delete");

        add(createTopArea(), BorderLayout.NORTH);
        add(new JScrollPane(customerTable), BorderLayout.CENTER);
        add(createActionArea(), BorderLayout.SOUTH);
        if (database == null) {
            loadDummyData();
        } else {
            customerTable.getSelectionModel().addListSelectionListener(event -> {
                if (!event.getValueIsAdjusting()) {
                    fillSelectedCustomer();
                }
            });
        }
    }

    /**
     * This method creates the panel title and customer input fields.
     *
     * @return the top area
     */
    private JPanel createTopArea() {
        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(UIStyle.createTitleLabel("Customers"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(2, 4, 12, 8));
        fields.setOpaque(false);
        fields.add(UIStyle.createLabel("Customer ID"));
        fields.add(UIStyle.createLabel("Name"));
        fields.add(UIStyle.createLabel("Contact Number"));
        fields.add(UIStyle.createLabel("Address"));
        fields.add(idField);
        fields.add(nameField);
        fields.add(contactField);
        fields.add(addressField);
        fields.setBorder(BorderFactory.createEmptyBorder(0, 0, 2, 0));
        top.add(fields, BorderLayout.CENTER);
        return top;
    }

    /**
     * This method creates the customer action and search controls.
     *
     * @return the action area
     */
    private JPanel createActionArea() {
        JPanel area = new JPanel(new BorderLayout(0, 8));
        area.setOpaque(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        JButton addButton = UIStyle.createPrimaryButton("Add");
        JButton clearButton = UIStyle.createButton("Clear");
        addButton.setEnabled(database != null);
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        clearButton.setEnabled(database != null);
        addButton.addActionListener(event -> save("Add"));
        updateButton.addActionListener(event -> save("Update"));
        deleteButton.addActionListener(event -> save("Delete"));
        clearButton.addActionListener(event -> {
            clearForm();
            searchField.setText("");
            searchCustomers();
        });
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        search.setOpaque(false);
        search.add(UIStyle.createLabel("Search"));
        search.add(searchField);
        JButton searchButton = UIStyle.createButton("Search");
        searchField.setEnabled(database != null);
        searchButton.setEnabled(database != null);
        searchButton.addActionListener(event -> searchCustomers());
        searchField.addActionListener(event -> searchCustomers());
        search.add(searchButton);

        area.add(buttons, BorderLayout.WEST);
        area.add(search, BorderLayout.EAST);
        area.setBorder(new EmptyBorder(4, 0, 0, 0));
        return area;
    }

    /**
     * This method loads the temporary sample customer rows.
     */
    private void loadDummyData() {
        tableModel.setRowCount(0);
        tableModel.addRow(new Object[] {"C001", "Ava Santos", "0917-555-0101", "Cebu City"});
        tableModel.addRow(new Object[] {"C002", "Noah Reyes", "0917-555-0102", "Mandaue"});
        tableModel.addRow(new Object[] {"C003", "Mia Cruz", "0917-555-0103", "Lapu-Lapu"});
    }

    void loadCustomers() throws SQLException {
        var customers = database.customers();
        String query = searchField.getText().trim().toLowerCase(java.util.Locale.ROOT);
        String digits = query.replace(" ", "").replace("-", "");
        clearForm();
        tableModel.setRowCount(0);
        for (var customer : customers) {
            if (customer.name().toLowerCase(java.util.Locale.ROOT).contains(query)
                    || (!digits.isEmpty() && customer.contact().replace(" ", "").replace("-", "").contains(digits))) {
                tableModel.addRow(new Object[] {customer.code(), customer.name(), customer.contact(), customer.address()});
            }
        }
    }

    private void searchCustomers() {
        try {
            loadCustomers();
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Customers", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void save(String action) {
        boolean adding = "Add".equals(action);
        boolean deleting = "Delete".equals(action);
        String code = idField.getText();
        if (!adding && customerTable.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Select a customer first.");
            return;
        }
        if (deleting && JOptionPane.showConfirmDialog(this, "Delete customer " + code + "?",
                "Customers", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        String name = nameField.getText().strip();
        String contact = contactField.getText().strip();
        String address = addressField.getText().strip();
        if (!deleting && (name.isEmpty() || name.length() > 150
                || address.isEmpty() || address.length() > 255 || contact.length() > 30
                || !contact.matches("\\+?[0-9 -]{7,30}")
                || !contact.replace(" ", "").replace("-", "").replace("+", "").matches("[0-9]{7,15}"))) {
            JOptionPane.showMessageDialog(this,
                    "Enter a name up to 150 characters, an address up to 255 characters, "
                    + "and a phone number with 7 to 15 digits.");
            return;
        }
        try {
            if (adding) {
                database.addCustomer(name, contact, address);
            } else if (deleting) {
                database.deleteCustomer(Long.parseLong(code.substring(1)));
            } else {
                database.updateCustomer(Long.parseLong(code.substring(1)), name, contact, address);
            }
        } catch (SQLException exception) {
            String message = deleting && exception.getErrorCode() == 1451
                    ? "This customer has order history. You can update their details."
                    : exception.getMessage();
            JOptionPane.showMessageDialog(this, message, "Customers", JOptionPane.ERROR_MESSAGE);
            return;
        }
        clearForm();
        searchField.setText("");
        try {
            loadCustomers();
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(this, "Change saved. Reopen Customers to reload the list.",
                    "Customers", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void fillSelectedCustomer() {
        int row = customerTable.getSelectedRow();
        updateButton.setEnabled(row >= 0);
        deleteButton.setEnabled(row >= 0);
        if (row >= 0) {
            idField.setText(String.valueOf(customerTable.getValueAt(row, 0)));
            nameField.setText(String.valueOf(customerTable.getValueAt(row, 1)));
            contactField.setText(String.valueOf(customerTable.getValueAt(row, 2)));
            addressField.setText(String.valueOf(customerTable.getValueAt(row, 3)));
        } else {
            idField.setText("");
        }
    }

    private void clearForm() {
        customerTable.clearSelection();
        idField.setText("");
        nameField.setText("");
        contactField.setText("");
        addressField.setText("");
    }
}
