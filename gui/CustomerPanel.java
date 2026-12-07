package laundry.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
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
 * This panel displays the customer form and sample table layout.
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

    /**
     * This constructor creates the customer form, placeholder controls, and sample table.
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

        add(createTopArea(), BorderLayout.NORTH);
        add(new JScrollPane(customerTable), BorderLayout.CENTER);
        add(createActionArea(), BorderLayout.SOUTH);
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
        JButton updateButton = UIStyle.createButton("Update");
        JButton deleteButton = UIStyle.createButton("Delete");
        JButton clearButton = UIStyle.createButton("Clear");
        addButton.setEnabled(false);
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        clearButton.setEnabled(false);
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        search.setOpaque(false);
        search.add(UIStyle.createLabel("Search"));
        search.add(searchField);
        JButton searchButton = UIStyle.createButton("Search");
        searchField.setEnabled(false);
        searchButton.setEnabled(false);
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
}
