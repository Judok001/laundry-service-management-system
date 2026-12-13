package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import laundry.db.LaundryDatabase;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * This frame displays the sidebar and the selected application panel.
 */
public class MainDashboard extends JFrame {
    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        boolean demo = java.util.Arrays.asList(args).contains("--demo");
        LaundryDatabase database = demo ? null : LaundryDatabase.localConfiguration();
        SwingUtilities.invokeLater(() -> new MainDashboard(database).setVisible(true));
    }

    private static final String DASHBOARD = "Dashboard";
    private static final String CUSTOMERS = "Customers";
    private static final String SERVICES = "Services";
    private static final String ORDERS = "Orders";
    private static final String PAYMENTS = "Payments";
    private static final String REPORTS = "Reports";

    // CardLayout switches between screens inside the same window.
    private final CardLayout cardLayout;
    private final JPanel cardPanel;
    private final CustomerPanel customerPanel;
    private final ServicePanel servicePanel;
    private final OrderPanel orderPanel;
    private final PaymentPanel paymentPanel;
    private final ReportPanel reportPanel;
    private final LaundryDatabase database;
    private final JLabel orderDashboardStatus = UIStyle.createLabel("");
    private final DefaultTableModel recentOrders = new DefaultTableModel(
            new Object[] {"Order No.", "Customer", "Service", "Status", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    // These arrays use matching positions: each button opens the card with the same index.
    private final JButton[] navigationButtons;
    private final String[] cardNames;

    /** Builds the main window, its screens, and the navigation sidebar. */
    public MainDashboard() {
        this(LaundryDatabase.localConfiguration());
    }

    public MainDashboard(LaundryDatabase database) {
        super("Laundry Service Management System");
        this.database = database;
        UIStyle.installDefaults();

        // Ask before closing, rather than closing the window immediately.
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                confirmExit();
            }
        });
        setSize(1120, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardNames = new String[] {
            DASHBOARD,
            CUSTOMERS,
            SERVICES,
            ORDERS,
            PAYMENTS,
            REPORTS
        };
        navigationButtons = new JButton[cardNames.length];

        customerPanel = new CustomerPanel(database);
        servicePanel = new ServicePanel(database);
        orderPanel = new OrderPanel(database);
        paymentPanel = new PaymentPanel(database);
        reportPanel = new ReportPanel(database);

        orderPanel.setOrderSelectionListener((number, customer, service, weight, total, payment, date) -> {
            paymentPanel.setSelectedOrderDetails(number, customer, service, weight, total, payment, date);
            if (database != null) {
                paymentPanel.showRecordedPayment(orderPanel.paymentFor(number));
            }
        });
        orderPanel.setViewReceiptAction(() -> showCard(PAYMENTS));
        paymentPanel.setPaymentConfirmedListener(number -> {
            if (database == null) {
                orderPanel.markOrderPaid(number);
                return;
            }
            try {
                orderPanel.loadOrders(number);
            } catch (SQLException exception) {
                JOptionPane.showMessageDialog(this, "Payment saved. Reopen Orders to reload the list.",
                        "Payment", JOptionPane.WARNING_MESSAGE);
            }
        });

        // Add every screen to the card panel using the same name as its navigation button.
        cardPanel.add(createDashboardPanel(), DASHBOARD);
        cardPanel.add(customerPanel, CUSTOMERS);
        cardPanel.add(servicePanel, SERVICES);
        cardPanel.add(orderPanel, ORDERS);
        cardPanel.add(paymentPanel, PAYMENTS);
        cardPanel.add(reportPanel, REPORTS);

        setLayout(new BorderLayout());
        add(createSidebar(), BorderLayout.WEST);
        add(cardPanel, BorderLayout.CENTER);
        showCard(DASHBOARD);
    }

    /** Creates the left sidebar with the app name, screen buttons, and Exit button. */
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UIStyle.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(215, 0));
        sidebar.setBorder(new EmptyBorder(22, 14, 18, 14));

        JLabel brand = new JLabel(
                "<html><b>LAUNDRY</b><br><span style='font-size:11px'>SERVICE MANAGEMENT</span></html>");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brand.setBorder(new EmptyBorder(4, 8, 26, 4));
        sidebar.add(brand, BorderLayout.NORTH);

        // Create one button for each screen name.
        JPanel buttonList = new JPanel(new GridLayout(cardNames.length, 1, 0, 7));
        buttonList.setOpaque(false);
        for (int i = 0; i < cardNames.length; i++) {
            String cardName = cardNames[i];
            JButton button = createNavigationButton(cardName);
            button.addActionListener(event -> showCard(cardName));
            navigationButtons[i] = button;
            buttonList.add(button);
        }
        sidebar.add(buttonList, BorderLayout.CENTER);

        // Put Exit at the bottom of the sidebar.
        JButton exitButton = UIStyle.createButton("Exit");
        exitButton.setForeground(Color.WHITE);
        exitButton.setBackground(UIStyle.SIDEBAR);
        exitButton.setOpaque(true);
        exitButton.setHorizontalAlignment(SwingConstants.LEFT);
        exitButton.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 10));
        exitButton.setFocusPainted(false);
        exitButton.addActionListener(event -> confirmExit());
        JPanel exitArea = new JPanel(new BorderLayout());
        exitArea.setOpaque(false);
        exitArea.setBorder(new EmptyBorder(12, 0, 0, 0));
        exitArea.add(exitButton, BorderLayout.CENTER);
        sidebar.add(exitArea, BorderLayout.SOUTH);
        return sidebar;
    }

    /** Creates a styled button for one screen in the sidebar. */
    private JButton createNavigationButton(String text) {
        JButton button = UIStyle.createButton(text);
        button.setForeground(new Color(226, 236, 240));
        button.setBackground(UIStyle.SIDEBAR);
        button.setOpaque(true);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 10));
        button.setMargin(new Insets(6, 8, 6, 8));
        return button;
    }

    /** Creates the welcome screen and its shortcut buttons. */
    private JPanel createDashboardPanel() {
        JPanel dashboard = new JPanel(new BorderLayout(0, 22));
        dashboard.setBackground(UIStyle.BACKGROUND);
        dashboard.setBorder(new EmptyBorder(34, 36, 34, 36));

        JPanel heading = new JPanel(new BorderLayout(0, 8));
        heading.setOpaque(false);
        heading.add(UIStyle.createTitleLabel("Laundry Service Dashboard"), BorderLayout.NORTH);
        JLabel subtitle = UIStyle.createLabel("Manage customers and services in one place.");
        subtitle.setForeground(UIStyle.MUTED_TEXT);
        heading.add(subtitle, BorderLayout.CENTER);
        dashboard.add(heading, BorderLayout.NORTH);

        JPanel quickActions = new JPanel();
        quickActions.setLayout(new BoxLayout(quickActions, BoxLayout.Y_AXIS));
        quickActions.setOpaque(false);
        JLabel quickTitle = UIStyle.createLabel("Quick access");
        quickTitle.setFont(UIStyle.BOLD_FONT);
        quickTitle.setAlignmentX(LEFT_ALIGNMENT);
        quickActions.add(quickTitle);
        JLabel quickSubtitle = UIStyle.createLabel("Choose an area to manage.");
        quickSubtitle.setForeground(UIStyle.MUTED_TEXT);
        quickSubtitle.setAlignmentX(LEFT_ALIGNMENT);
        quickActions.add(quickSubtitle);
        quickActions.add(Box.createVerticalStrut(14));

        JPanel quickButtons = new JPanel(new GridLayout(2, 3, 14, 14));
        quickButtons.setOpaque(false);
        quickButtons.add(createDashboardAction(
                "Customers", "View and manage customer records.", CUSTOMERS));
        quickButtons.add(createDashboardAction(
                "Services", "Review available laundry services.", SERVICES));
        quickButtons.add(createDashboardAction(
                "Orders", "Create and track laundry orders.", ORDERS));
        quickButtons.add(createDashboardAction(
                "Payments", "Record payments and view receipts.", PAYMENTS));
        quickButtons.add(createDashboardAction(
                "Reports", "View daily sales and order summaries.", REPORTS));
        int shortcutsHeight = database == null ? 260 : 170;
        quickButtons.setPreferredSize(new Dimension(780, shortcutsHeight));
        quickButtons.setMaximumSize(new Dimension(Integer.MAX_VALUE, shortcutsHeight));
        quickButtons.setAlignmentX(LEFT_ALIGNMENT);
        quickActions.add(quickButtons);
        if (database != null) {
            quickActions.add(Box.createVerticalStrut(20));
            JLabel recentTitle = UIStyle.createLabel("Recent orders");
            recentTitle.setAlignmentX(LEFT_ALIGNMENT);
            quickActions.add(recentTitle);
            orderDashboardStatus.setForeground(UIStyle.MUTED_TEXT);
            orderDashboardStatus.setAlignmentX(LEFT_ALIGNMENT);
            orderDashboardStatus.setVisible(false);
            quickActions.add(orderDashboardStatus);
            JTable table = new JTable(recentOrders);
            UIStyle.styleTable(table);
            JScrollPane recent = new JScrollPane(table);
            recent.setAlignmentX(LEFT_ALIGNMENT);
            recent.setPreferredSize(new Dimension(780, 180));
            quickActions.add(recent);
        }
        dashboard.add(quickActions, BorderLayout.CENTER);
        return dashboard;
    }

    private JButton createDashboardAction(String title, String description, String cardName) {
        JButton button = UIStyle.createButton(
                "<html><div style='width:190px'><b>" + title + "</b><br>"
                        + "<span style='color:#697984'>" + description + "</span><br><br>"
                        + "<font color='#0f6574'>Open section &rarr;</font></div></html>");
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setVerticalAlignment(SwingConstants.TOP);
        button.setBackground(UIStyle.SURFACE);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER),
                BorderFactory.createEmptyBorder(18, 18, 14, 14)));
        button.addActionListener(event -> showCard(cardName));
        return button;
    }

    /** Shows a screen and highlights its matching sidebar button. */
    private void showCard(String cardName) {
        // The name must match the name used when the screen was added to cardPanel.
        cardLayout.show(cardPanel, cardName);
        for (int i = 0; i < cardNames.length; i++) {
            boolean isActive = cardNames[i].equals(cardName);
            navigationButtons[i].setBackground(isActive ? UIStyle.ACCENT : UIStyle.SIDEBAR);
            navigationButtons[i].setForeground(Color.WHITE);
        }
        if (database != null) {
            try {
                switch (cardName) {
                    case DASHBOARD -> loadRecentOrders();
                    case CUSTOMERS -> customerPanel.loadCustomers();
                    case SERVICES -> servicePanel.loadServices();
                    case ORDERS -> orderPanel.loadDatabaseData();
                    case REPORTS -> reportPanel.loadReport();
                    default -> { }
                }
            } catch (SQLException exception) {
                JOptionPane.showMessageDialog(cardPanel,
                        "Could not load " + cardName + " from MariaDB. Check XAMPP and your connection settings.\n"
                                + exception.getMessage(), "Database", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadRecentOrders() throws SQLException {
        var orders = database.recentOrders();
        orderDashboardStatus.setText("Add a customer and a service, then create your first order.");
        orderDashboardStatus.setVisible(orders.isEmpty());
        recentOrders.setRowCount(0);
        for (var order : orders) {
            recentOrders.addRow(new Object[] {order.number(), order.customer(), order.service(),
                OrderPanel.displayStatus(order.status()), order.total().toPlainString()});
        }
    }

    /** Asks the user to confirm before closing the application. */
    private void confirmExit() {
        int answer = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to exit the Laundry Service Management System?",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            dispose();
        }
    }
}
