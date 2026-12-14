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

/** Laundry service and rate maintenance, held in memory while the application runs. */
public class ServicePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JTextField idField = UIStyle.createTextField(12);
    private final JTextField nameField = UIStyle.createTextField(18);
    private final JTextField rateField = UIStyle.createTextField(12);
    private final DefaultTableModel model;
    private final JTable table;
    private int nextId = 1;
    private Runnable recordsChanged;

    public ServicePanel() {
        super(new BorderLayout(0, 14)); setBackground(UIStyle.BACKGROUND);
        setBorder(new EmptyBorder(28, 30, 26, 30));
        idField.setEditable(false); idField.setBackground(new java.awt.Color(238, 242, 244));
        model = new DefaultTableModel(new Object[] {"Service ID", "Service Name", "Rate per Kg"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model); UIStyle.styleTable(table); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) loadSelection(); });
        add(createTopArea(), BorderLayout.NORTH); add(new JScrollPane(table), BorderLayout.CENTER); add(createActionArea(), BorderLayout.SOUTH);
        addServiceRow("Wash & Fold", 45.00); addServiceRow("Dry Cleaning", 90.00); addServiceRow("Bedding", 65.00);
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

    private void addService() { Double rate = readRate(); if (rate == null) return; String name = nameField.getText().trim(); if (name.isEmpty()) { message("Service name is required.", JOptionPane.WARNING_MESSAGE); return; }
        if (containsName(name, -1)) { message("A service with that name already exists.", JOptionPane.WARNING_MESSAGE); return; }
        addServiceRow(name, rate); clearForm(); notifyRecordsChanged(); }
    private void addServiceRow(String name, double rate) { model.addRow(new Object[] {String.format("S%03d", nextId++), name, String.format("%.2f", rate)}); }
    private void updateService() { int row = table.getSelectedRow(); if (row < 0) { message("Select a service to update.", JOptionPane.WARNING_MESSAGE); return; }
        Double rate = readRate(); if (rate == null) return; String name = nameField.getText().trim(); if (name.isEmpty()) { message("Service name is required.", JOptionPane.WARNING_MESSAGE); return; }
        if (containsName(name, row)) { message("A service with that name already exists.", JOptionPane.WARNING_MESSAGE); return; }
        model.setValueAt(name, row, 1); model.setValueAt(String.format("%.2f", rate), row, 2); clearForm(); notifyRecordsChanged(); }
    private void deleteService() { int row = table.getSelectedRow(); if (row < 0) { message("Select a service to delete.", JOptionPane.WARNING_MESSAGE); return; }
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + model.getValueAt(row, 1) + "?", "Delete Service", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) { model.removeRow(row); clearForm(); notifyRecordsChanged(); } }
    private Double readRate() { try { double value = Double.parseDouble(rateField.getText().trim()); if (!Double.isFinite(value) || value < 0) throw new NumberFormatException(); return value; }
        catch (NumberFormatException e) { message("Enter a valid rate of zero or more.", JOptionPane.WARNING_MESSAGE); return null; } }
    private boolean containsName(String name, int exceptRow) { for (int i=0;i<model.getRowCount();i++) if (i != exceptRow && name.equalsIgnoreCase(String.valueOf(model.getValueAt(i,1)).trim())) return true; return false; }
    private void loadSelection() { int row=table.getSelectedRow(); if(row<0)return; idField.setText(String.valueOf(model.getValueAt(row,0))); nameField.setText(String.valueOf(model.getValueAt(row,1))); rateField.setText(String.valueOf(model.getValueAt(row,2))); }
    private void clearForm() { table.clearSelection(); idField.setText(""); nameField.setText(""); rateField.setText(""); }
    private void message(String text,int type) { JOptionPane.showMessageDialog(this,text,"Services",type); }
    public void setRecordsChangedListener(Runnable listener) { recordsChanged=listener; }
    private void notifyRecordsChanged() { if(recordsChanged!=null)recordsChanged.run(); }
    public String[] getServiceNames() { List<String> names=new ArrayList<>(); for(int i=0;i<model.getRowCount();i++)names.add(String.valueOf(model.getValueAt(i,1))); return names.toArray(new String[0]); }
    public double[] getRates() { double[] rates=new double[model.getRowCount()]; for(int i=0;i<rates.length;i++)rates[i]=Double.parseDouble(String.valueOf(model.getValueAt(i,2))); return rates; }
}
