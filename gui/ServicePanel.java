package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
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
 * This panel displays the service form and sample table layout.
 */
public class ServicePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JTextField idField;
    private final JTextField nameField;
    private final JTextField rateField;

    /**
     * This constructor creates the service form, placeholder controls, and sample table.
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

        DefaultTableModel tableModel = new DefaultTableModel(new Object[] {
            "Service ID", "Service Name", "Rate per Kg"
        }, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable serviceTable = new JTable(tableModel);
        UIStyle.styleTable(serviceTable);
        serviceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(createTopArea(), BorderLayout.NORTH);
        add(new JScrollPane(serviceTable), BorderLayout.CENTER);
        add(createActionArea(), BorderLayout.SOUTH);
        loadSampleData(tableModel);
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
     * This method creates the service action placeholders.
     *
     * @return the action area
     */
    private JPanel createActionArea() {
        JPanel area = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        area.setOpaque(false);
        JButton addButton = UIStyle.createPrimaryButton("Add");
        JButton updateButton = UIStyle.createButton("Update");
        JButton deleteButton = UIStyle.createButton("Delete");
        JButton clearButton = UIStyle.createButton("Clear");
        addButton.setEnabled(false);
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        clearButton.setEnabled(false);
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
}
