package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import laundry.db.LaundryDatabase;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;

/**
 * Displays and manages service names and rates.
 */
public class ServicePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JTextField idField;
    private final JTextField nameField;
    private final JTextField rateField;
    private final LaundryDatabase database;
    private final DefaultTableModel tableModel;
    private final JTable serviceTable;
    private final JButton updateButton;
    private final JButton deleteButton;

    /**
     * Creates the service screen in demo mode.
     */
    public ServicePanel() {
        this(null);
    }

    public ServicePanel(LaundryDatabase database) {
        super(new BorderLayout(0, 14));
        this.database = database;
        setBackground(UIStyle.BACKGROUND);
        setBorder(new EmptyBorder(28, 30, 26, 30));

        idField = UIStyle.createTextField(12);
        idField.setEditable(false);
        idField.setBackground(new java.awt.Color(238, 242, 244));
        nameField = UIStyle.createTextField(18);
        rateField = UIStyle.createTextField(12);

        tableModel = new DefaultTableModel(new Object[] {
            "Service ID", "Service Name", "Rate per Kg"
        }, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        serviceTable = new JTable(tableModel);
        UIStyle.styleTable(serviceTable);
        serviceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        updateButton = UIStyle.createButton("Update");
        deleteButton = UIStyle.createButton("Delete");

        add(createTopArea(), BorderLayout.NORTH);
        add(new JScrollPane(serviceTable), BorderLayout.CENTER);
        add(createActionArea(), BorderLayout.SOUTH);
        if (database == null) {
            loadSampleData(tableModel);
        } else {
            serviceTable.getSelectionModel().addListSelectionListener(event -> {
                if (!event.getValueIsAdjusting()) {
                    fillSelectedService();
                }
            });
        }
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
     * Creates the service action buttons.
     *
     * @return the action area
     */
    private JPanel createActionArea() {
        JPanel area = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        area.setOpaque(false);
        JButton addButton = UIStyle.createPrimaryButton("Add");
        JButton clearButton = UIStyle.createButton("Clear");
        addButton.setEnabled(database != null);
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        clearButton.setEnabled(database != null);
        addButton.addActionListener(event -> save("Add"));
        updateButton.addActionListener(event -> save("Update"));
        deleteButton.addActionListener(event -> save("Delete"));
        clearButton.addActionListener(event -> clearForm());
        area.add(addButton);
        area.add(updateButton);
        area.add(deleteButton);
        area.add(clearButton);
        area.setBorder(new EmptyBorder(4, 0, 0, 0));
        return area;
    }

    /**
     * This method loads the temporary sample service rows.
     *
     * @param tableModel the table model to populate
     */
    private void loadSampleData(DefaultTableModel tableModel) {
        tableModel.addRow(new Object[] {"S001", "Wash & Fold", "45.00"});
        tableModel.addRow(new Object[] {"S002", "Dry Cleaning", "90.00"});
        tableModel.addRow(new Object[] {"S003", "Bedding", "65.00"});
    }

    void loadServices() throws SQLException {
        var services = database.services();
        clearForm();
        tableModel.setRowCount(0);
        for (var service : services) {
            tableModel.addRow(new Object[] {service.code(), service.name(), service.rate().toPlainString()});
        }
    }

    private void save(String action) {
        boolean adding = "Add".equals(action);
        boolean deleting = "Delete".equals(action);
        String code = idField.getText();
        if (!adding && serviceTable.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Select a service first.");
            return;
        }
        if (deleting && JOptionPane.showConfirmDialog(this, "Delete service " + code + "?",
                "Services", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (deleting) {
                database.deleteService(Long.parseLong(code.substring(1)));
            } else {
                String name = nameField.getText().strip();
                BigDecimal rate = new BigDecimal(rateField.getText().strip()).setScale(2, RoundingMode.UNNECESSARY);
                if (name.isEmpty() || name.length() > 100 || rate.signum() <= 0 || rate.precision() > 10) {
                    throw new NumberFormatException();
                }
                if (adding) {
                    database.addService(name, rate);
                } else {
                    database.updateService(Long.parseLong(code.substring(1)), name, rate);
                }
            }
        } catch (NumberFormatException | ArithmeticException exception) {
            JOptionPane.showMessageDialog(this,
                    "Enter a name up to 100 characters and a positive rate with up to two decimal places.");
            return;
        } catch (SQLException exception) {
            String message = switch (exception.getErrorCode()) {
                case 1451 -> "This service has order history. You can update it for future orders.";
                case 1062 -> "A service with this name already exists.";
                default -> exception.getMessage();
            };
            JOptionPane.showMessageDialog(this, message, "Services", JOptionPane.ERROR_MESSAGE);
            return;
        }
        clearForm();
        try {
            loadServices();
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(this, "Change saved. Reopen Services to reload the list.",
                    "Services", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void fillSelectedService() {
        int row = serviceTable.getSelectedRow();
        updateButton.setEnabled(row >= 0);
        deleteButton.setEnabled(row >= 0);
        if (row >= 0) {
            idField.setText(String.valueOf(serviceTable.getValueAt(row, 0)));
            nameField.setText(String.valueOf(serviceTable.getValueAt(row, 1)));
            rateField.setText(String.valueOf(serviceTable.getValueAt(row, 2)));
        } else {
            idField.setText("");
        }
    }

    private void clearForm() {
        serviceTable.clearSelection();
        idField.setText("");
        nameField.setText("");
        rateField.setText("");
    }
}
