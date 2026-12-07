package laundry.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * This frame displays the sidebar and the selected application panel.
 */
public class MainDashboard extends JFrame {
    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MainDashboard().setVisible(true);
            }
        });
    }

    private static final String DASHBOARD = "Dashboard";
    private static final String CUSTOMERS = "Customers";

    private final CardLayout cardLayout;
    private final JPanel cardPanel;
    private final CustomerPanel customerPanel;
    private final JButton[] navigationButtons;
    private final String[] cardNames;

    /**
     * This constructor builds the main window and all navigation cards.
     */
    public MainDashboard() {
        super("Laundry Service Management System");
        UIStyle.installDefaults();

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
            CUSTOMERS
        };
        navigationButtons = new JButton[cardNames.length];

        customerPanel = new CustomerPanel();
        cardPanel.add(createDashboardPanel(), DASHBOARD);
        cardPanel.add(customerPanel, CUSTOMERS);

        setLayout(new BorderLayout());
        add(createSidebar(), BorderLayout.WEST);
        add(cardPanel, BorderLayout.CENTER);
        showCard(DASHBOARD);
    }

    /**
     * This method creates the left navigation area.
     *
     * @return the sidebar panel
     */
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

        JPanel buttonList = new JPanel(new GridLayout(cardNames.length, 1, 0, 7));
        buttonList.setOpaque(false);
        for (int i = 0; i < cardNames.length; i++) {
            final int buttonIndex = i;
            JButton button = createNavigationButton(cardNames[i]);
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    showCard(cardNames[buttonIndex]);
                }
            });
            navigationButtons[i] = button;
            buttonList.add(button);
        }
        sidebar.add(buttonList, BorderLayout.CENTER);

        JButton exitButton = UIStyle.createButton("Exit");
        exitButton.setForeground(Color.WHITE);
        exitButton.setBackground(UIStyle.SIDEBAR);
        exitButton.setOpaque(true);
        exitButton.setHorizontalAlignment(SwingConstants.LEFT);
        exitButton.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 10));
        exitButton.setFocusPainted(false);
        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                confirmExit();
            }
        });
        JPanel exitArea = new JPanel(new BorderLayout());
        exitArea.setOpaque(false);
        exitArea.setBorder(new EmptyBorder(12, 0, 0, 0));
        exitArea.add(exitButton, BorderLayout.CENTER);
        sidebar.add(exitArea, BorderLayout.SOUTH);
        return sidebar;
    }

    /**
     * This method creates one sidebar navigation button.
     *
     * @param text the panel name
     * @return the navigation button
     */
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

    /**
     * This method builds the dashboard welcome text and summary cards.
     *
     * @return the dashboard panel
     */
    private JPanel createDashboardPanel() {
        JPanel dashboard = new JPanel(new BorderLayout(0, 22));
        dashboard.setBackground(UIStyle.BACKGROUND);
        dashboard.setBorder(new EmptyBorder(34, 36, 34, 36));

        JPanel heading = new JPanel(new BorderLayout(0, 8));
        heading.setOpaque(false);
        heading.add(UIStyle.createTitleLabel("Laundry Service Dashboard"), BorderLayout.NORTH);
        JLabel subtitle = UIStyle.createLabel("Manage customer information in one place.");
        subtitle.setForeground(UIStyle.MUTED_TEXT);
        heading.add(subtitle, BorderLayout.CENTER);
        dashboard.add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        JPanel quickActions = new JPanel(new BorderLayout(0, 12));
        quickActions.setOpaque(false);
        JLabel quickTitle = UIStyle.createLabel("Customer management");
        quickTitle.setFont(UIStyle.BOLD_FONT);
        quickActions.add(quickTitle, BorderLayout.NORTH);
        JPanel quickButtons = new JPanel(new GridLayout(1, 1));
        quickButtons.setOpaque(false);
        JButton customersButton = UIStyle.createPrimaryButton("Open Customers");
        customersButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                showCard(CUSTOMERS);
            }
        });
        quickButtons.add(customersButton);
        quickActions.add(quickButtons, BorderLayout.CENTER);
        center.add(quickActions, BorderLayout.CENTER);
        dashboard.add(center, BorderLayout.CENTER);
        return dashboard;
    }

    /**
     * This method displays a card and marks its navigation button as active.
     *
     * @param cardName the name of the card to display
     */
    private void showCard(String cardName) {
        cardLayout.show(cardPanel, cardName);
        for (int i = 0; i < cardNames.length; i++) {
            boolean isActive = cardNames[i].equals(cardName);
            navigationButtons[i].setBackground(isActive ? UIStyle.ACCENT : UIStyle.SIDEBAR);
            navigationButtons[i].setForeground(Color.WHITE);
        }
    }

    /**
     * This method asks before closing the application window.
     */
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
