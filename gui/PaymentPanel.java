package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.awt.print.PrinterException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.border.EmptyBorder;

/**
 * This panel displays the selected order, payment form, and receipt preview.
 */
public class PaymentPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JTextField orderNoField;
    private final JTextField customerField;
    private final JTextField serviceField;
    private final JTextField weightField;
    private final JTextField totalField;
    private final JTextField paymentStatusField;
    private final JTextField dateField;
    private final JTextField amountPaidField;
    private final JLabel changeLabel;
    private final JTextArea receiptArea;
    private final JButton printReceiptButton;
    private String selectedOrderNo;
    private double selectedTotal;
    private String selectedPaymentStatus;
    private boolean selectedOrderValid;
    private PaymentConfirmedListener paymentConfirmedListener;

    /**
     * This constructor creates the payment details, form, and receipt area.
     */
    public PaymentPanel() {
        super(new BorderLayout(0, 14));
        setBackground(UIStyle.BACKGROUND);
        setBorder(new EmptyBorder(28, 30, 26, 30));

        orderNoField = createReadOnlyField();
        customerField = createReadOnlyField();
        serviceField = createReadOnlyField();
        weightField = createReadOnlyField();
        totalField = createReadOnlyField();
        paymentStatusField = createReadOnlyField();
        dateField = createReadOnlyField();
        amountPaidField = UIStyle.createTextField(12);
        printReceiptButton = UIStyle.createButton("Print Receipt");
        printReceiptButton.setEnabled(false);
        changeLabel = UIStyle.createLabel(formatCurrency(0));
        changeLabel.setFont(UIStyle.BOLD_FONT);
        changeLabel.setForeground(UIStyle.ACCENT_DARK);
        receiptArea = new JTextArea();
        receiptArea.setEditable(false);
        receiptArea.setFont(new java.awt.Font("Consolas", java.awt.Font.PLAIN, 13));
        receiptArea.setBackground(new java.awt.Color(250, 252, 253));
        receiptArea.setBorder(new EmptyBorder(12, 12, 12, 12));
        receiptArea.setText("Select an order to preview its receipt.");

        add(createTopArea(), BorderLayout.NORTH);
        add(new JScrollPane(receiptArea), BorderLayout.CENTER);
        connectActions();
        setSelectedOrderDetails("", "", "", "", "", "", "", "");
    }

    /**
     * This method creates a read-only text field for order details.
     *
     * @return the read-only text field
     */
    private JTextField createReadOnlyField() {
        JTextField field = UIStyle.createTextField(12);
        field.setEditable(false);
        field.setBackground(new java.awt.Color(238, 242, 244));
        return field;
    }

    /**
     * This method creates the title, details, and payment controls.
     *
     * @return the panel top area
     */
    private JPanel createTopArea() {
        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(UIStyle.createTitleLabel("Payments & Receipt"), BorderLayout.NORTH);

        JPanel details = new JPanel(new GridLayout(2, 4, 12, 8));
        details.setOpaque(false);
        details.add(createDetailGroup("Order No.", orderNoField));
        details.add(createDetailGroup("Customer", customerField));
        details.add(createDetailGroup("Service", serviceField));
        details.add(createDetailGroup("Weight (kg)", weightField));
        details.add(createDetailGroup("Total Charge", totalField));
        details.add(createDetailGroup("Payment Status", paymentStatusField));
        details.add(createDetailGroup("Order Date", dateField));
        details.add(createDetailGroup("Change", changeLabel));

        JPanel paymentControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        paymentControls.setOpaque(false);
        paymentControls.add(UIStyle.createLabel("Amount paid"));
        paymentControls.add(amountPaidField);
        JButton confirmButton = UIStyle.createPrimaryButton("Confirm Payment");
        paymentControls.add(confirmButton);
        paymentControls.add(printReceiptButton);

        JPanel section = new JPanel(new BorderLayout(0, 12));
        section.setOpaque(false);
        section.add(details, BorderLayout.NORTH);
        section.add(paymentControls, BorderLayout.SOUTH);
        top.add(section, BorderLayout.CENTER);

        confirmButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                confirmPaymentFromForm();
            }
        });
        printReceiptButton.addActionListener(event -> {
            try {
                receiptArea.print();
            } catch (PrinterException exception) {
                showMessage("The receipt could not be printed: " + exception.getMessage(),
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        amountPaidField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                confirmPaymentFromForm();
            }
        });
        return top;
    }

    /**
     * This method creates a label and read-only detail field group.
     *
     * @param title the detail label
     * @param valueField the detail field
     * @return the detail group
     */
    private JPanel createDetailGroup(String title, java.awt.Component valueField) {
        JPanel group = new JPanel(new BorderLayout(0, 4));
        group.setOpaque(false);
        group.add(UIStyle.createLabel(title), BorderLayout.NORTH);
        group.add(valueField, BorderLayout.CENTER);
        return group;
    }

    /**
     * This method listens for amount changes and refreshes the change display.
     */
    private void connectActions() {
        amountPaidField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                updateChange();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                updateChange();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                updateChange();
            }
        });
    }

    /**
     * This method calculates and displays change when the amount is valid.
     */
    private void updateChange() {
        if (!selectedOrderValid) {
            changeLabel.setText(formatCurrency(0));
            return;
        }
        String text = amountPaidField.getText().trim();
        if (text.isEmpty()) {
            changeLabel.setText(formatCurrency(0));
            return;
        }
        try {
            double amountPaid = Double.parseDouble(text);
            if (!Double.isFinite(amountPaid) || amountPaid < 0) {
                changeLabel.setText("Enter a valid amount");
                return;
            }
            changeLabel.setText(formatCurrency(Math.max(0, amountPaid - selectedTotal)));
        } catch (NumberFormatException exception) {
            changeLabel.setText("Enter a valid amount");
        }
    }

    /**
     * This method validates the payment form and calls the payment hook.
     */
    private void confirmPaymentFromForm() {
        if (selectedOrderNo == null || selectedOrderNo.isEmpty()) {
            showMessage("Select an order from the Orders panel first.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!selectedOrderValid) {
            showMessage("The selected order has an invalid total. Check its order details.",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        if ("Paid".equalsIgnoreCase(selectedPaymentStatus)) {
            showMessage("This order is already marked as paid.",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String amountText = amountPaidField.getText().trim();
        if (amountText.isEmpty()) {
            showMessage("Please enter the amount paid.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            double amountPaid = Double.parseDouble(amountText);
            if (!Double.isFinite(amountPaid) || amountPaid < 0) {
                showMessage("Enter a finite payment amount that is zero or higher.",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (amountPaid < selectedTotal) {
                showMessage("The amount paid is less than the total charge.",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            onConfirmPayment(selectedOrderNo, amountPaid);
        } catch (NumberFormatException exception) {
            showMessage("Enter a valid number for the amount paid.",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * This method saves the payment through the configured database listener.
     *
     * @param orderNo the order number
     * @param amount the amount paid
     */
    public void onConfirmPayment(String orderNo, double amount) {
        double change = amount - selectedTotal;
        if (paymentConfirmedListener == null) {
            showMessage("Database payment handling is not configured.",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            paymentConfirmedListener.onPaymentConfirmed(orderNo, amount);
        } catch (SQLException exception) {
            showMessage("Could not save payment: " + exception.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        selectedPaymentStatus = "Paid";
        paymentStatusField.setText(selectedPaymentStatus);
        changeLabel.setText(formatCurrency(change));
        receiptArea.setText(createReceiptText(orderNo, amount, change));
        showMessage("Payment confirmed for order " + orderNo + ".",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * This method creates the plain text receipt preview.
     *
     * @param orderNo the order number
     * @param amountPaid the amount paid, or zero before payment
     * @param change the change, or zero before payment
     * @return the receipt text
     */
    private String createReceiptText(String orderNo, double amountPaid, double change) {
        StringBuilder receipt = new StringBuilder();
        receipt.append("       LAUNDRY SERVICE\n");
        receipt.append("         PAYMENT RECEIPT\n");
        receipt.append("--------------------------------\n");
        receipt.append("Order No. : ").append(valueOrDash(orderNo)).append("\n");
        receipt.append("Customer  : ").append(valueOrDash(customerField.getText())).append("\n");
        receipt.append("Service   : ").append(valueOrDash(serviceField.getText())).append("\n");
        receipt.append("Weight    : ").append(valueOrDash(weightField.getText())).append(" kg\n");
        receipt.append("Date      : ").append(valueOrDash(dateField.getText())).append("\n");
        receipt.append("--------------------------------\n");
        receipt.append("Total     : ").append(formatCurrency(selectedTotal)).append("\n");
        if (amountPaid > 0) {
            receipt.append("Paid      : ").append(formatCurrency(amountPaid)).append("\n");
            receipt.append("Change    : ").append(formatCurrency(change)).append("\n");
            receipt.append("Status    : PAID\n");
        } else {
            receipt.append("Status    : ").append(valueOrDash(selectedPaymentStatus)).append("\n");
        }
        receipt.append("--------------------------------\n");
        receipt.append("       Thank you for your visit!\n");
        return receipt.toString();
    }

    /**
     * This method displays a dash when a receipt value is empty.
     *
     * @param value the value to check
     * @return the value or a dash
     */
    private String valueOrDash(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "-";
        }
        return value;
    }

    /**
     * This method formats a number as a display currency amount.
     *
     * @param amount the numeric amount
     * @return the formatted amount
     */
    private String formatCurrency(double amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new java.util.Locale("en", "PH"));
        return formatter.format(amount);
    }

    /**
     * This method updates the read-only details and receipt preview.
     *
     * @param orderNo the order number
     * @param customer the customer name
     * @param service the service name
     * @param weight the order weight
     * @param total the charge
     * @param payment the payment status
     * @param date the order date
     * @param amountPaidText the recorded payment amount, if paid
     */
    public void setSelectedOrderDetails(String orderNo, String customer, String service,
            String weight, String total, String payment, String date, String amountPaidText) {
        selectedOrderNo = orderNo;
        selectedPaymentStatus = payment;
        selectedOrderValid = false;
        orderNoField.setText(orderNo);
        customerField.setText(customer);
        serviceField.setText(service);
        weightField.setText(weight);
        totalField.setText(total);
        paymentStatusField.setText(payment);
        dateField.setText(date);
        if (orderNo == null || orderNo.trim().isEmpty()) {
            selectedTotal = 0.0;
        } else {
            try {
                selectedTotal = Double.parseDouble(total);
                if (!Double.isFinite(selectedTotal) || selectedTotal < 0) {
                    throw new NumberFormatException("The total must be finite and non-negative.");
                }
                selectedOrderValid = true;
            } catch (NumberFormatException exception) {
                selectedTotal = 0.0;
                showMessage("The selected order has an invalid total. Check its order details.",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
        boolean hasOrder = orderNo != null && !orderNo.trim().isEmpty();
        printReceiptButton.setEnabled(hasOrder);
        Double amountPaid = null;
        if (hasOrder && amountPaidText != null && !amountPaidText.trim().isEmpty()) {
            try {
                amountPaid = Double.valueOf(amountPaidText);
            } catch (NumberFormatException exception) {
                showMessage("The selected order has an invalid recorded payment.",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
        amountPaidField.setText(amountPaid == null ? "" : amountPaid.toString());
        if (amountPaid != null && selectedOrderValid) {
            double change = Math.max(0, amountPaid.doubleValue() - selectedTotal);
            changeLabel.setText(formatCurrency(change));
            receiptArea.setText(createReceiptText(orderNo, amountPaid.doubleValue(), change));
        } else {
            updateChange();
            receiptArea.setText(createReceiptText(orderNo, 0, 0));
        }
    }

    /**
     * This method sets the action to run when a demo payment is confirmed.
     *
     * @param listener the listener to call
     */
    public void setPaymentConfirmedListener(PaymentConfirmedListener listener) {
        paymentConfirmedListener = listener;
    }

    /**
     * This method displays an information, warning, or error message.
     *
     * @param message the text to display
     * @param messageType a JOptionPane message type
     */
    public void showMessage(String message, int messageType) {
        JOptionPane.showMessageDialog(this, message, "Payments", messageType);
    }

    /**
     * This interface saves a payment and then updates the order table.
     */
    public interface PaymentConfirmedListener {

        /**
         * This method receives the order number for a confirmed payment.
         *
         * @param orderNo the order number
         */
        void onPaymentConfirmed(String orderNo, double amount) throws SQLException;
    }
}
