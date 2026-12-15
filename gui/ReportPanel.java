package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;

/**
 * This panel displays a daily summary and the pending orders demo table.
 */
public class ReportPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JTextField dateField;
    private final JTextArea summaryArea;
    private final DefaultTableModel tableModel;
    private Object[][] orderRows = new Object[0][0];

    /**
     * This constructor creates the report date, summary, and pending order table.
     */
    public ReportPanel() {
        super(new BorderLayout(0, 14));
        setBackground(UIStyle.BACKGROUND);
        setBorder(new EmptyBorder(28, 30, 26, 30));

        dateField = UIStyle.createTextField(12);
        dateField.setText(LocalDate.now().toString());
        summaryArea = new JTextArea(5, 30);
        summaryArea.setEditable(false);
        summaryArea.setFont(UIStyle.BODY_FONT);
        summaryArea.setForeground(UIStyle.TEXT);
        summaryArea.setBackground(new java.awt.Color(250, 252, 253));
        summaryArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        tableModel = new DefaultTableModel(new Object[] {
            "Order No.", "Customer", "Service", "Status"
        }, 0);
        JTable pendingTable = new JTable(tableModel);
        UIStyle.styleTable(pendingTable);

        add(createTopArea(), BorderLayout.NORTH);
        add(createReportContent(pendingTable), BorderLayout.CENTER);
        refreshTable(new Object[0][0]);
    }

    /**
     * This method creates the report title, date field, and generate button.
     *
     * @return the top area
     */
    private JPanel createTopArea() {
        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(UIStyle.createTitleLabel("Reports"), BorderLayout.NORTH);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setOpaque(false);
        controls.add(UIStyle.createLabel("Date (yyyy-MM-dd)"));
        controls.add(dateField);
        JButton generateButton = UIStyle.createPrimaryButton("Generate Daily Summary");
        controls.add(generateButton);
        top.add(controls, BorderLayout.CENTER);
        generateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                generateSummaryFromForm();
            }
        });
        dateField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                generateSummaryFromForm();
            }
        });
        return top;
    }

    /**
     * This method creates the summary and pending orders sections.
     *
     * @param pendingTable the table to display pending rows
     * @return the report content area
     */
    private JPanel createReportContent(JTable pendingTable) {
        JPanel content = new JPanel(new GridLayout(2, 1, 0, 12));
        content.setOpaque(false);
        JPanel summaryPanel = new JPanel(new BorderLayout(0, 6));
        summaryPanel.setOpaque(false);
        summaryPanel.add(UIStyle.createLabel("Daily Summary"), BorderLayout.NORTH);
        summaryPanel.add(new JScrollPane(summaryArea), BorderLayout.CENTER);
        JPanel pendingPanel = new JPanel(new BorderLayout(0, 6));
        pendingPanel.setOpaque(false);
        pendingPanel.add(UIStyle.createLabel("Pending Orders"), BorderLayout.NORTH);
        pendingPanel.add(new JScrollPane(pendingTable), BorderLayout.CENTER);
        content.add(summaryPanel);
        content.add(pendingPanel);
        return content;
    }

    /**
     * This method loads the temporary report and pending order sample data.
     */
    /**
     * This method checks the date format and calls the summary hook.
     */
    private void generateSummaryFromForm() {
        String date = dateField.getText().trim();
        if (date.isEmpty()) {
            showMessage("Please enter a date in yyyy-MM-dd format.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            LocalDate.parse(date);
            onGenerateDailySummary(date);
        } catch (DateTimeParseException exception) {
            showMessage("Enter a valid date in yyyy-MM-dd format.",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * This method displays a temporary daily summary and marks the logic hook.
     *
     * @param date the date in yyyy-MM-dd format
     */
    public void onGenerateDailySummary(String date) {
        int count = 0, completed = 0, pending = 0;
        double sales = 0, collected = 0;
        for (Object[] row : orderRows) {
            if (row.length < 8 || !date.equals(String.valueOf(row[7]))) continue;
            if ("Cancelled".equals(String.valueOf(row[5]))) continue;
            count++;
            String status = String.valueOf(row[5]);
            double total = parseAmount(row[4]);
            sales += total;
            if ("Released".equals(status)) completed++;
            else pending++;
            if ("Paid".equalsIgnoreCase(String.valueOf(row[6]))) collected += total;
        }
        summaryArea.setText("Daily Summary for " + date + "\n"
                + "-----------------------------------\n"
                + "Orders received: " + count + "\n"
                + "Orders completed: " + completed + "\n"
                + "Orders pending: " + pending + "\n"
                + String.format(java.util.Locale.US,
                        "Total sales: \u20B1%,.2f\nPayments collected: \u20B1%,.2f",
                        sales, collected));
    }

    /**
     * This method replaces all pending order table rows with supplied data.
     *
     * @param rows rows containing order number, customer, service, and status
     */
    public void refreshTable(Object[][] rows) {
        tableModel.setRowCount(0);
        if (rows != null) {
            for (Object[] row : rows) {
                tableModel.addRow(row);
            }
        }
    }

    /** Rebuilds the pending list from the current order data. */
    public void setOrderRows(Object[][] rows) {
        orderRows = rows == null ? new Object[0][0] : rows;
        Object[][] pending = new Object[orderRows.length][4];
        int count = 0;
        for (Object[] row : orderRows) {
            if (row.length >= 6 && !"Released".equals(String.valueOf(row[5]))
                    && !"Cancelled".equals(String.valueOf(row[5]))) {
                pending[count++] = new Object[] {row[0], row[1], row[2], row[5]};
            }
        }
        Object[][] trimmed = new Object[count][4];
        System.arraycopy(pending, 0, trimmed, 0, count);
        refreshTable(trimmed);
        try {
            onGenerateDailySummary(LocalDate.parse(dateField.getText().trim()).toString());
        } catch (DateTimeParseException exception) {
            summaryArea.setText("Enter a valid date in yyyy-MM-dd format to generate a summary.");
        }
    }

    private double parseAmount(Object value) {
        try { return Double.parseDouble(String.valueOf(value)); }
        catch (NumberFormatException exception) { return 0; }
    }

    /**
     * This method displays an information, warning, or error message.
     *
     * @param message the text to display
     * @param messageType a JOptionPane message type
     */
    public void showMessage(String message, int messageType) {
        JOptionPane.showMessageDialog(this, message, "Reports", messageType);
    }
}
