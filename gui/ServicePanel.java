package laundry.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;

/**
 * This panel lets a user view and edit laundry service rates in the demo table.
 */
public class ServicePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JTextField idField;
    private final JTextField nameField;
    private final JTextField rateField;
    private final JButton updateButton;
    private final JButton deleteButton;
    private final DefaultTableModel tableModel;
    private final JTable serviceTable;
    private int nextServiceNumber;

    /**
     * This constructor creates the service form, actions, and demo table.
     */
    public ServicePanel() {
        super(new BorderLayout(0, 14));
        setBackground(UIStyle.BACKGROUND);
        setBorder(new EmptyBorder(28, 30, 26, 30));

        idField = UIStyle.createTextField(12);
        idField.setEditable(false);
        idField.setBackground(new java.awt.Color(238, 242, 244));
        nameField = UIStyle.createTextField(18);
        rateField = UIStyle.createTextField(12);
        updateButton = UIStyle.createButton("Update");
        deleteButton = UIStyle.createButton("Delete");
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);

        tableModel = new DefaultTableModel(new Object[] {
            "Service ID", "Service Name", "Rate per Kg"
        }, 0);
        serviceTable = new JTable(tableModel);
        UIStyle.styleTable(serviceTable);
        serviceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(createTopArea(), BorderLayout.NORTH);
        add(new JScrollPane(serviceTable), BorderLayout.CENTER);
        add(createActionArea(), BorderLayout.SOUTH);
        connectActions();
        loadDummyData();
    }

    /**
     * This method creates the panel title and service input fields.
     *
     * @return the top area
     */
    private JPanel createTopArea() {
        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(UIStyle.createTitleLabel("Services"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(2, 3, 12, 8));
        fields.setOpaque(false);
        fields.add(UIStyle.createLabel("Service ID"));
        fields.add(UIStyle.createLabel("Service Name"));
        fields.add(UIStyle.createLabel("Rate per Kg"));
        fields.add(idField);
        fields.add(nameField);
        fields.add(rateField);
        fields.setBorder(BorderFactory.createEmptyBorder(0, 0, 2, 0));
        top.add(fields, BorderLayout.CENTER);
        return top;
    }

    /**
     * This method creates the service action row and connects its buttons.
     *
     * @return the action area
     */
    private JPanel createActionArea() {
        JPanel area = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        area.setOpaque(false);
        JButton addButton = UIStyle.createPrimaryButton("Add");
        JButton clearButton = UIStyle.createButton("Clear");
        area.add(addButton);
        area.add(updateButton);
        area.add(deleteButton);
        area.add(clearButton);
        area.setBorder(new EmptyBorder(4, 0, 0, 0));

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                Double rate = readValidRate();
                if (rate != null && validateServiceName()) {
                    onAddService(nameField.getText().trim(), rate.doubleValue());
                }
            }
        });
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                Double rate = readValidRate();
                if (rate != null && validateServiceName()) {
                    onUpdateService(idField.getText(), nameField.getText().trim(),
                            rate.doubleValue());
                }
            }
        });
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                confirmDeleteService();
            }
        });
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                clearForm();
            }
        });
        nameField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                Double rate = readValidRate();
                if (rate != null && validateServiceName()) {
                    onAddService(nameField.getText().trim(), rate.doubleValue());
                }
            }
        });
        return area;
    }

    /**
     * This method connects row selection to the service form.
     */
    private void connectActions() {
        serviceTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent event) {
                if (!event.getValueIsAdjusting()) {
                    onServiceSelected();
                }
            }
        });
    }

    /**
     * This method loads the temporary sample service rows.
     */
    private void loadDummyData() {
        tableModel.setRowCount(0);
        tableModel.addRow(new Object[] {"S001", "Wash & Fold", "45.00"});
        tableModel.addRow(new Object[] {"S002", "Dry Cleaning", "90.00"});
        tableModel.addRow(new Object[] {"S003", "Bedding", "65.00"});
        nextServiceNumber = 4;
    }

    /**
     * This method checks that a service name has been entered.
     *
     * @return true when the service name is present
     */
    private boolean validateServiceName() {
        if (nameField.getText().trim().isEmpty()) {
            showMessage("Please enter a service name.", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    /**
     * This method reads and validates the rate per kilogram.
     *
     * @return the rate, or null when the input is invalid
     */
    private Double readValidRate() {
        String value = rateField.getText().trim();
        if (value.isEmpty()) {
            showMessage("Please enter a rate per kilogram.", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        try {
            double rate = Double.parseDouble(value);
            if (!Double.isFinite(rate) || rate < 0) {
                showMessage("Enter a finite rate that is zero or higher.",
                        JOptionPane.WARNING_MESSAGE);
                return null;
            }
            return Double.valueOf(rate);
        } catch (NumberFormatException exception) {
            showMessage("Enter a valid number for the rate per kilogram.",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    /**
     * This method copies the selected service row into the form.
     */
    private void onServiceSelected() {
        int row = serviceTable.getSelectedRow();
        boolean hasSelection = row >= 0;
        updateButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
        if (hasSelection) {
            idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
            nameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
            rateField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        }
    }

    /**
     * This method asks before deleting the selected service.
     */
    private void confirmDeleteService() {
        if (idField.getText().trim().isEmpty()) {
            showMessage("Select a service before deleting.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete service " + idField.getText() + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            onDeleteService(idField.getText());
        }
    }

    /**
     * This method adds a temporary service row and marks the logic hook.
     *
     * @param name the service name
     * @param rate the rate per kilogram
     */
    // TODO: connect to logic
    public void onAddService(String name, double rate) {
        String serviceId = String.format("S%03d", nextServiceNumber++);
        tableModel.addRow(new Object[] {serviceId, name, String.format("%.2f", rate)});
        clearForm();
        showMessage("Service added successfully.", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * This method updates the selected temporary row and marks the logic hook.
     *
     * @param id the service ID
     * @param name the service name
     * @param rate the rate per kilogram
     */
    // TODO: connect to logic
    public void onUpdateService(String id, String name, double rate) {
        int row = findServiceModelRow(id);
        if (row < 0) {
            showMessage("Select a service before updating.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        tableModel.setValueAt(id, row, 0);
        tableModel.setValueAt(name, row, 1);
        tableModel.setValueAt(String.format("%.2f", rate), row, 2);
        showMessage("Service updated successfully.", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * This method deletes the selected temporary row and marks the logic hook.
     *
     * @param id the service ID
     */
    // TODO: connect to logic
    public void onDeleteService(String id) {
        int row = findServiceModelRow(id);
        if (row < 0) {
            showMessage("Select a service before deleting.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        tableModel.removeRow(row);
        clearForm();
        showMessage("Service deleted successfully.", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * This method finds a service row by its ID.
     *
     * @param id the service ID
     * @return the model row, or -1 when it is not found
     */
    private int findServiceModelRow(String id) {
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            if (id.equals(String.valueOf(tableModel.getValueAt(row, 0)))) {
                return row;
            }
        }
        return -1;
    }

    /**
     * This method clears the service form and selection.
     */
    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        rateField.setText("");
        serviceTable.clearSelection();
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    /**
     * This method replaces all service table rows with supplied data.
     *
     * @param rows rows containing ID, name, and rate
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
        JOptionPane.showMessageDialog(this, message, "Services", messageType);
    }
}
