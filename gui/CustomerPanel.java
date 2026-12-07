package laundry.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.border.EmptyBorder;

/**
 * This panel lets a user view and edit customer details in the demo table.
 */
public class CustomerPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JTextField idField;
    private final JTextField nameField;
    private final JTextField contactField;
    private final JTextField addressField;
    private final JTextField searchField;
    private final JButton updateButton;
    private final JButton deleteButton;
    private final DefaultTableModel tableModel;
    private final JTable customerTable;
    private final TableRowSorter<DefaultTableModel> tableSorter;
    private int nextCustomerNumber;

    /**
     * This constructor creates the customer form, actions, and demo table.
     */
    public CustomerPanel() {
        super(new BorderLayout(0, 14));
        setBackground(UIStyle.BACKGROUND);
        setBorder(new EmptyBorder(28, 30, 26, 30));

        idField = UIStyle.createTextField(12);
        idField.setEditable(false);
        idField.setBackground(new java.awt.Color(238, 242, 244));
        nameField = UIStyle.createTextField(18);
        contactField = UIStyle.createTextField(18);
        addressField = UIStyle.createTextField(18);
        searchField = UIStyle.createTextField(16);
        updateButton = UIStyle.createButton("Update");
        deleteButton = UIStyle.createButton("Delete");
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);

        tableModel = new DefaultTableModel(new Object[] {
            "Customer ID", "Name", "Contact Number", "Address"
        }, 0);
        customerTable = new JTable(tableModel);
        UIStyle.styleTable(customerTable);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableSorter = new TableRowSorter<DefaultTableModel>(tableModel);
        customerTable.setRowSorter(tableSorter);

        add(createTopArea(), BorderLayout.NORTH);
        add(new JScrollPane(customerTable), BorderLayout.CENTER);
        add(createActionArea(), BorderLayout.SOUTH);
        connectActions();
        loadDummyData();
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
     * This method creates the customer action and search rows.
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
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        search.setOpaque(false);
        search.add(UIStyle.createLabel("Search"));
        search.add(searchField);
        JButton searchButton = UIStyle.createButton("Search");
        search.add(searchButton);

        area.add(buttons, BorderLayout.WEST);
        area.add(search, BorderLayout.EAST);
        area.setBorder(new EmptyBorder(4, 0, 0, 0));

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (validateCustomerFields()) {
                    onAddCustomer(nameField.getText().trim(),
                            contactField.getText().trim(), addressField.getText().trim());
                }
            }
        });
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (validateCustomerFields()) {
                    onUpdateCustomer(idField.getText(), nameField.getText().trim(),
                            contactField.getText().trim(), addressField.getText().trim());
                }
            }
        });
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                confirmDeleteCustomer();
            }
        });
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                clearForm();
            }
        });
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                onSearchCustomers(searchField.getText().trim());
            }
        });
        searchField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                onSearchCustomers(searchField.getText().trim());
            }
        });
        nameField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (validateCustomerFields()) {
                    onAddCustomer(nameField.getText().trim(),
                            contactField.getText().trim(), addressField.getText().trim());
                }
            }
        });
        return area;
    }

    /**
     * This method connects row selection to the customer form.
     */
    private void connectActions() {
        customerTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent event) {
                if (!event.getValueIsAdjusting()) {
                    onCustomerSelected();
                }
            }
        });
    }

    /**
     * This method loads the temporary sample customer rows.
     */
    private void loadDummyData() {
        tableModel.setRowCount(0);
        tableModel.addRow(new Object[] {"C001", "Ava Santos", "0917-555-0101", "Cebu City"});
        tableModel.addRow(new Object[] {"C002", "Noah Reyes", "0917-555-0102", "Mandaue"});
        tableModel.addRow(new Object[] {"C003", "Mia Cruz", "0917-555-0103", "Lapu-Lapu"});
        nextCustomerNumber = 4;
    }

    /**
     * This method checks that all customer text fields have values.
     *
     * @return true when the form is complete
     */
    private boolean validateCustomerFields() {
        if (nameField.getText().trim().isEmpty()
                || contactField.getText().trim().isEmpty()
                || addressField.getText().trim().isEmpty()) {
            showMessage("Please enter a name, contact number, and address.",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    /**
     * This method copies the selected table row into the form.
     */
    private void onCustomerSelected() {
        int selectedViewRow = customerTable.getSelectedRow();
        boolean hasSelection = selectedViewRow >= 0;
        updateButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
        if (hasSelection) {
            int row = customerTable.convertRowIndexToModel(selectedViewRow);
            idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
            nameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
            contactField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
            addressField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        }
    }

    /**
     * This method checks before deleting the selected customer.
     */
    private void confirmDeleteCustomer() {
        if (idField.getText().trim().isEmpty()) {
            showMessage("Select a customer before deleting.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete customer " + idField.getText() + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            onDeleteCustomer(idField.getText());
        }
    }

    /**
     * This method adds a temporary customer row and marks the logic hook.
     *
     * @param name the customer name
     * @param contact the customer contact number
     * @param address the customer address
     */
    // TODO: connect to logic
    public void onAddCustomer(String name, String contact, String address) {
        String customerId = String.format("C%03d", nextCustomerNumber++);
        tableModel.addRow(new Object[] {customerId, name, contact, address});
        clearForm();
        showMessage("Customer added successfully.", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * This method updates the selected temporary row and marks the logic hook.
     *
     * @param id the customer ID
     * @param name the customer name
     * @param contact the customer contact number
     * @param address the customer address
     */
    // TODO: connect to logic
    public void onUpdateCustomer(String id, String name, String contact, String address) {
        int row = findCustomerModelRow(id);
        if (row < 0) {
            showMessage("Select a customer before updating.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        tableModel.setValueAt(id, row, 0);
        tableModel.setValueAt(name, row, 1);
        tableModel.setValueAt(contact, row, 2);
        tableModel.setValueAt(address, row, 3);
        showMessage("Customer updated successfully.", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * This method deletes the selected temporary row and marks the logic hook.
     *
     * @param id the customer ID
     */
    // TODO: connect to logic
    public void onDeleteCustomer(String id) {
        int row = findCustomerModelRow(id);
        if (row < 0) {
            showMessage("Select a customer before deleting.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        tableModel.removeRow(row);
        clearForm();
        showMessage("Customer deleted successfully.", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * This method filters customer rows by the entered name or contact.
     *
     * @param query the text to find
     */
    private void onSearchCustomers(String query) {
        if (query.isEmpty()) {
            tableSorter.setRowFilter(null);
        } else {
            tableSorter.setRowFilter(RowFilter.regexFilter(
                    "(?i)" + java.util.regex.Pattern.quote(query), 1, 2));
        }
    }

    /**
     * This method finds a customer row by its ID.
     *
     * @param id the customer ID
     * @return the model row, or -1 when it is not found
     */
    private int findCustomerModelRow(String id) {
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            if (id.equals(String.valueOf(tableModel.getValueAt(row, 0)))) {
                return row;
            }
        }
        return -1;
    }

    /**
     * This method clears the customer form and selection.
     */
    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        contactField.setText("");
        addressField.setText("");
        customerTable.clearSelection();
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    /**
     * This method replaces all customer table rows with supplied data.
     *
     * @param rows rows containing ID, name, contact, and address
     */
    public void refreshTable(Object[][] rows) {
        tableModel.setRowCount(0);
        if (rows != null) {
            for (Object[] row : rows) {
                tableModel.addRow(row);
            }
        }
    }

    /**
     * This method displays an information, warning, or error message.
     *
     * @param message the text to display
     * @param messageType a JOptionPane message type
     */
    public void showMessage(String message, int messageType) {
        JOptionPane.showMessageDialog(this, message, "Customers", messageType);
    }
}
