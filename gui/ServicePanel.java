package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import database.LaundryRepository;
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

/** Laundry service and rate maintenance backed by the database. */
public class ServicePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JTextField idField = UIStyle.createTextField(12);
    private final JTextField nameField = UIStyle.createTextField(18);
    private final JTextField rateField = UIStyle.createTextField(12);
    private final DefaultTableModel model;
    private final JTable table;
    private final LaundryRepository repository;
    private Runnable recordsChanged;

    public ServicePanel(LaundryRepository repository) throws SQLException {
        super(new BorderLayout(0, 14)); setBackground(UIStyle.BACKGROUND);
        this.repository = repository;
        setBorder(new EmptyBorder(28, 30, 26, 30));
        idField.setEditable(false); idField.setBackground(new java.awt.Color(238, 242, 244));
        model = new DefaultTableModel(new Object[] {"Service ID", "Service Name", "Rate per Kg"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model); UIStyle.styleTable(table); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) loadSelection(); });
        add(createTopArea(), BorderLayout.NORTH); add(new JScrollPane(table), BorderLayout.CENTER); add(createActionArea(), BorderLayout.SOUTH);
        reloadServices();
    }

    private JPanel createTopArea() {
        JPanel top = new JPanel(new BorderLayout(0, 16)); top.setOpaque(false); top.add(UIStyle.createTitleLabel("Services"), BorderLayout.NORTH);
        JPanel fields = new JPanel(new GridLayout(2, 3, 12, 8)); fields.setOpaque(false);
        fields.add(UIStyle.createLabel("Service ID")); fields.add(UIStyle.createLabel("Service Name")); fields.add(UIStyle.createLabel("Rate per Kg"));
        fields.add(idField); fields.add(nameField); fields.add(rateField); fields.setBorder(BorderFactory.createEmptyBorder(0, 0, 2, 0));
        top.add(fields, BorderLayout.CENTER); return top;
    }

    private JPanel createActionArea() {
        JPanel area = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); area.setOpaque(false);
        JButton add = UIStyle.createPrimaryButton("Add"), update = UIStyle.createButton("Update");
        JButton delete = UIStyle.createButton("Delete"), clear = UIStyle.createButton("Clear");
        area.add(add); area.add(update); area.add(delete); area.add(clear); area.setBorder(new EmptyBorder(4, 0, 0, 0));
        add.addActionListener(e -> addService()); update.addActionListener(e -> updateService());
        delete.addActionListener(e -> deleteService()); clear.addActionListener(e -> clearForm()); return area;
    }

    private void addService() {
        Double rate = readRate();
        if (rate == null) return;
        String name = nameField.getText().trim();
        if (name.isEmpty()) { message("Service name is required.", JOptionPane.WARNING_MESSAGE); return; }
        try {
            repository.createService(name, rate.doubleValue());
            reloadServices();
            clearForm();
            notifyRecordsChanged();
        } catch (SQLException exception) {
            showDatabaseError("Could not save service", exception);
        }
    }

    private void updateService() {
        int row = table.getSelectedRow();
        if (row < 0) { message("Select a service to update.", JOptionPane.WARNING_MESSAGE); return; }
        Double rate = readRate();
        if (rate == null) return;
        String name = nameField.getText().trim();
        if (name.isEmpty()) { message("Service name is required.", JOptionPane.WARNING_MESSAGE); return; }
        try {
            repository.updateService(String.valueOf(model.getValueAt(row, 0)),
                    name, rate.doubleValue());
            reloadServices();
            clearForm();
            notifyRecordsChanged();
        } catch (SQLException exception) {
            showDatabaseError("Could not update service", exception);
        }
    }

    private void deleteService() {
        int row = table.getSelectedRow();
        if (row < 0) { message("Select a service to delete.", JOptionPane.WARNING_MESSAGE); return; }
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + model.getValueAt(row, 1) + "?", "Delete Service", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                repository.deleteService(String.valueOf(model.getValueAt(row, 0)));
                reloadServices();
                clearForm();
                notifyRecordsChanged();
            } catch (SQLException exception) {
                showDatabaseError("Could not delete service", exception);
            }
        }
    }

    private Double readRate() {
        try {
            double value = Double.parseDouble(rateField.getText().trim());
            if (!Double.isFinite(value) || value <= 0) throw new NumberFormatException();
            return Double.valueOf(value);
        } catch (NumberFormatException exception) {
            message("Enter a valid rate greater than zero.", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private void reloadServices() throws SQLException {
        model.setRowCount(0);
        for (Object[] row : repository.loadServices()) {
            model.addRow(row);
        }
    }

    private void showDatabaseError(String action, SQLException exception) {
        message(action + ": " + exception.getMessage(), JOptionPane.ERROR_MESSAGE);
    }
    private void loadSelection() { int row=table.getSelectedRow(); if(row<0)return; idField.setText(String.valueOf(model.getValueAt(row,0))); nameField.setText(String.valueOf(model.getValueAt(row,1))); rateField.setText(String.valueOf(model.getValueAt(row,2))); }
    private void clearForm() { table.clearSelection(); idField.setText(""); nameField.setText(""); rateField.setText(""); }
    private void message(String text,int type) { JOptionPane.showMessageDialog(this,text,"Services",type); }
    public void setRecordsChangedListener(Runnable listener) { recordsChanged=listener; }
    private void notifyRecordsChanged() { if(recordsChanged!=null)recordsChanged.run(); }
    public String[][] getServiceOptions() {
        String[][] options = new String[model.getRowCount()][3];
        for (int i = 0; i < model.getRowCount(); i++) {
            for (int column = 0; column < 3; column++) {
                options[i][column] = String.valueOf(model.getValueAt(i, column));
            }
        }
        return options;
    }
}
