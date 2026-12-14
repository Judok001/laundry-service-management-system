package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;

/** Customer records maintained in memory for the lifetime of the application. */
public class CustomerPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JTextField idField = UIStyle.createTextField(12);
    private final JTextField nameField = UIStyle.createTextField(18);
    private final JTextField contactField = UIStyle.createTextField(18);
    private final JTextField addressField = UIStyle.createTextField(18);
    private final JTextField searchField = UIStyle.createTextField(16);
    private final DefaultTableModel model;
    private final JTable table;
    private int nextId = 1;
    private Runnable recordsChanged;

    public CustomerPanel() {
        super(new BorderLayout(0, 14));
        setBackground(UIStyle.BACKGROUND);
        setBorder(new EmptyBorder(28, 30, 26, 30));
        idField.setEditable(false);
        idField.setBackground(new java.awt.Color(238, 242, 244));
        model = new DefaultTableModel(new Object[] {"Customer ID", "Name", "Contact Number", "Address"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        UIStyle.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) loadSelection(); });
        add(createTopArea(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createActionArea(), BorderLayout.SOUTH);
        addCustomerRow("Ava Santos", "0917-555-0101", "Cebu City");
        addCustomerRow("Noah Reyes", "0917-555-0102", "Mandaue");
        addCustomerRow("Mia Cruz", "0917-555-0103", "Lapu-Lapu");
    }

    private JPanel createTopArea() {
        JPanel top = new JPanel(new BorderLayout(0, 16)); top.setOpaque(false);
        top.add(UIStyle.createTitleLabel("Customers"), BorderLayout.NORTH);
        JPanel fields = new JPanel(new GridLayout(2, 4, 12, 8)); fields.setOpaque(false);
        fields.add(UIStyle.createLabel("Customer ID")); fields.add(UIStyle.createLabel("Name"));
        fields.add(UIStyle.createLabel("Contact Number")); fields.add(UIStyle.createLabel("Address"));
        fields.add(idField); fields.add(nameField); fields.add(contactField); fields.add(addressField);
        fields.setBorder(BorderFactory.createEmptyBorder(0, 0, 2, 0)); top.add(fields, BorderLayout.CENTER); return top;
    }

    private JPanel createActionArea() {
        JPanel area = new JPanel(new BorderLayout(0, 8)); area.setOpaque(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); buttons.setOpaque(false);
        JButton add = UIStyle.createPrimaryButton("Add"), update = UIStyle.createButton("Update");
        JButton delete = UIStyle.createButton("Delete"), clear = UIStyle.createButton("Clear");
        buttons.add(add); buttons.add(update); buttons.add(delete); buttons.add(clear);
        add.addActionListener(e -> addCustomer()); update.addActionListener(e -> updateCustomer());
        delete.addActionListener(e -> deleteCustomer()); clear.addActionListener(e -> clearForm());
        JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); search.setOpaque(false);
        search.add(UIStyle.createLabel("Search")); search.add(searchField);
        JButton find = UIStyle.createButton("Search"); search.add(find);
        find.addActionListener(e -> searchCustomers()); searchField.addActionListener(e -> searchCustomers());
        area.add(buttons, BorderLayout.WEST); area.add(search, BorderLayout.EAST);
        area.setBorder(new EmptyBorder(4, 0, 0, 0)); return area;
    }

    private void addCustomer() {
        if (!validFields()) return;
        addCustomerRow(nameField.getText().trim(), contactField.getText().trim(), addressField.getText().trim());
        clearForm(); notifyRecordsChanged();
    }

    private void addCustomerRow(String name, String contact, String address) {
        model.addRow(new Object[] {String.format("C%03d", nextId++), name, contact, address});
    }

    private void updateCustomer() {
        int row = table.getSelectedRow();
        if (row < 0) { message("Select a customer to update.", JOptionPane.WARNING_MESSAGE); return; }
        if (!validFields()) return;
        model.setValueAt(nameField.getText().trim(), row, 1); model.setValueAt(contactField.getText().trim(), row, 2);
        model.setValueAt(addressField.getText().trim(), row, 3); clearForm(); notifyRecordsChanged();
    }

    private void deleteCustomer() {
        int row = table.getSelectedRow();
        if (row < 0) { message("Select a customer to delete.", JOptionPane.WARNING_MESSAGE); return; }
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + model.getValueAt(row, 1) + "?", "Delete Customer", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) { model.removeRow(row); clearForm(); notifyRecordsChanged(); }
    }

    private boolean validFields() {
        String name = nameField.getText().trim(), contact = contactField.getText().trim(), address = addressField.getText().trim();
        if (name.isEmpty() || contact.isEmpty() || address.isEmpty()) { message("Name, contact number, and address are required.", JOptionPane.WARNING_MESSAGE); return false; }
        if (!contact.matches("\\+?[0-9\\s-]{7,15}")) { message("Enter a valid contact number (7–15 digits).", JOptionPane.WARNING_MESSAGE); return false; }
        return true;
    }

    private void searchCustomers() {
        String query = searchField.getText().trim().toLowerCase();
        table.clearSelection();
        if (query.isEmpty()) { message("Enter a name or contact number to search.", JOptionPane.INFORMATION_MESSAGE); return; }
        for (int i = 0; i < model.getRowCount(); i++) {
            if (String.valueOf(model.getValueAt(i, 1)).toLowerCase().contains(query)
                    || String.valueOf(model.getValueAt(i, 2)).toLowerCase().contains(query)) {
                table.setRowSelectionInterval(i, i); table.scrollRectToVisible(table.getCellRect(i, 0, true)); return;
            }
        }
        message("No matching customer found.", JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadSelection() {
        int row = table.getSelectedRow(); if (row < 0) return;
        idField.setText(String.valueOf(model.getValueAt(row, 0))); nameField.setText(String.valueOf(model.getValueAt(row, 1)));
        contactField.setText(String.valueOf(model.getValueAt(row, 2))); addressField.setText(String.valueOf(model.getValueAt(row, 3)));
    }

    private void clearForm() { table.clearSelection(); idField.setText(""); nameField.setText(""); contactField.setText(""); addressField.setText(""); }
    private void message(String text, int type) { JOptionPane.showMessageDialog(this, text, "Customers", type); }
    public void setRecordsChangedListener(Runnable listener) { recordsChanged = listener; }
    private void notifyRecordsChanged() { if (recordsChanged != null) recordsChanged.run(); }
    public String[] getCustomerNames() {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < model.getRowCount(); i++) names.add(String.valueOf(model.getValueAt(i, 1)));
        return names.toArray(new String[0]);
    }
}
