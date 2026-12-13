package gui;

import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import laundry.db.LaundryDatabase;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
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
    private String selectedOrderNo;
    private BigDecimal selectedTotal = BigDecimal.ZERO;
    private final LaundryDatabase database;
    private String selectedPaymentStatus;
    private boolean selectedOrderValid;
    private PaymentConfirmedListener paymentConfirmedListener;

    /**
     * This constructor creates the payment details, form, and receipt area.
     */
    public PaymentPanel() {
        this(null);
    }

    public PaymentPanel(LaundryDatabase database) {
        super(new BorderLayout(0, 14));
        setBackground(UIStyle.BACKGROUND);
        setBorder(new EmptyBorder(28, 30, 26, 30));

        orderNoField = createReadOnlyField();
        this.database = database;
        customerField = createReadOnlyField();
        serviceField = createReadOnlyField();
        weightField = createReadOnlyField();
        totalField = createReadOnlyField();
        paymentStatusField = createReadOnlyField();
        dateField = createReadOnlyField();
        amountPaidField = UIStyle.createTextField(12);
        changeLabel = UIStyle.createLabel("$0.00");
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
        setSelectedOrderDetails("", "", "", "", "", "", "");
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
            changeLabel.setText("$0.00");
            return;
        }
        String text = amountPaidField.getText().trim();
        if (text.isEmpty()) {
            changeLabel.setText("$0.00");
            return;
        }
        try {
            BigDecimal amountPaid = new BigDecimal(text);
            if (amountPaid.signum() < 0) {
                changeLabel.setText("Enter a valid amount");
                return;
            }
            changeLabel.setText(formatCurrency(amountPaid.subtract(selectedTotal).max(BigDecimal.ZERO)));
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
            BigDecimal amountPaid = new BigDecimal(amountText).setScale(2, RoundingMode.UNNECESSARY);
            if (amountPaid.signum() < 0 || amountPaid.precision() > 16) {
                showMessage("Enter a finite payment amount that is zero or higher.",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (amountPaid.compareTo(selectedTotal) < 0) {
                showMessage("The amount paid is less than the total charge.",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            onConfirmPayment(selectedOrderNo, amountPaid);
        } catch (NumberFormatException | ArithmeticException exception) {
            showMessage("Enter a valid amount with up to two decimal places.",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * This method records a demo payment and marks the logic hook.
     *
     * @param orderNo the order number
     * @param amount the amount paid
     */
    public void onConfirmPayment(String orderNo, double amount) {
        onConfirmPayment(orderNo, BigDecimal.valueOf(amount));
    }

    private void onConfirmPayment(String orderNo, BigDecimal amount) {
        if (database != null) {
            try {
                database.pay(orderNo, amount);
            } catch (SQLException exception) {
                showMessage("Could not confirm payment was saved. " + exception.getMessage(),
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        showRecordedPayment(amount);
        if (paymentConfirmedListener != null) {
            paymentConfirmedListener.onPaymentConfirmed(orderNo);
        }
        showMessage("Payment confirmed for order " + orderNo + ".",
                JOptionPane.INFORMATION_MESSAGE);
    }

    void showRecordedPayment(BigDecimal amount) {
        if (amount == null) {
            return;
        }
        BigDecimal change = amount.subtract(selectedTotal);
        selectedPaymentStatus = "Paid";
        paymentStatusField.setText(selectedPaymentStatus);
        changeLabel.setText(formatCurrency(change));
        receiptArea.setText(createReceiptText(selectedOrderNo, amount, change));
    }

    /**
     * This method creates the plain text receipt preview.
     *
     * @param orderNo the order number
     * @param amountPaid the amount paid, or zero before payment
     * @param change the change, or zero before payment
     * @return the receipt text
     */
    private String createReceiptText(String orderNo, BigDecimal amountPaid, BigDecimal change) {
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
        if (amountPaid != null) {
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
    private String formatCurrency(BigDecimal amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance();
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
     */
    public void setSelectedOrderDetails(String orderNo, String customer, String service,
            String weight, String total, String payment, String date) {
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
            selectedTotal = BigDecimal.ZERO;
        } else {
            try {
                selectedTotal = new BigDecimal(total);
                if (selectedTotal.signum() < 0) {
                    throw new NumberFormatException("The total must be non-negative.");
                }
                selectedOrderValid = true;
            } catch (NumberFormatException exception) {
                selectedTotal = BigDecimal.ZERO;
                showMessage("The selected order has an invalid total. Check its order details.",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
        amountPaidField.setText("");
        updateChange();
        receiptArea.setText(createReceiptText(orderNo, null, null));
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
     * This interface reports a successful payment to the order table.
     */
    public interface PaymentConfirmedListener {

        /**
         * This method receives the order number for a confirmed payment.
         *
         * @param orderNo the order number
         */
        void onPaymentConfirmed(String orderNo);
    }
}
