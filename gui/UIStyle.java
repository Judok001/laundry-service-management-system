package laundry.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;

/**
 * This class holds shared colors, fonts, and small Swing styling helpers.
 */
public final class UIStyle {
    public static final Color BACKGROUND = new Color(245, 248, 250);
    public static final Color SURFACE = Color.WHITE;
    public static final Color ACCENT = new Color(20, 128, 145);
    public static final Color ACCENT_DARK = new Color(15, 101, 116);
    public static final Color TEXT = new Color(38, 52, 62);
    public static final Color MUTED_TEXT = new Color(105, 121, 132);
    public static final Color BORDER = new Color(220, 228, 232);
    public static final Color SIDEBAR = new Color(31, 48, 59);
    public static final Color SIDEBAR_HOVER = new Color(47, 70, 82);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Border FIELD_BORDER = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(7, 9, 7, 9));

    /**
     * This constructor prevents objects of this helper class from being made.
     */
    private UIStyle() {
    }

    /**
     * This method applies the same default font to common Swing controls.
     */
    public static void installDefaults() {
        UIManager.put("Label.font", BODY_FONT);
        UIManager.put("Button.font", BODY_FONT);
        UIManager.put("TextField.font", BODY_FONT);
        UIManager.put("TextArea.font", BODY_FONT);
        UIManager.put("ComboBox.font", BODY_FONT);
        UIManager.put("CheckBox.font", BODY_FONT);
        UIManager.put("Table.font", BODY_FONT);
        UIManager.put("TableHeader.font", BOLD_FONT);
    }

    /**
     * This method creates a title label for a panel.
     *
     * @param text the title to display
     * @return the styled title label
     */
    public static JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(TEXT);
        return label;
    }

    /**
     * This method creates a regular label.
     *
     * @param text the label text
     * @return the styled label
     */
    public static JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY_FONT);
        label.setForeground(TEXT);
        return label;
    }

    /**
     * This method creates a text field with the shared border and font.
     *
     * @param columns the preferred number of columns
     * @return the styled text field
     */
    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(BODY_FONT);
        field.setForeground(TEXT);
        field.setBorder(FIELD_BORDER);
        return field;
    }

    /**
     * This method creates a standard secondary action button.
     *
     * @param text the button text
     * @return the styled button
     */
    public static JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BODY_FONT);
        button.setForeground(TEXT);
        button.setBackground(SURFACE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        button.setMargin(new Insets(4, 8, 4, 8));
        return button;
    }

    /**
     * This method creates the blue-green primary action button.
     *
     * @param text the button text
     * @return the styled primary button
     */
    public static JButton createPrimaryButton(String text) {
        JButton button = createButton(text);
        button.setForeground(Color.WHITE);
        button.setBackground(ACCENT);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        return button;
    }

    /**
     * This method applies a shared appearance to a data table.
     *
     * @param table the table to style
     */
    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setForeground(TEXT);
        table.setBackground(SURFACE);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(215, 239, 241));
        table.setSelectionForeground(TEXT);
        table.getTableHeader().setFont(BOLD_FONT);
        table.getTableHeader().setBackground(new Color(234, 241, 244));
        table.getTableHeader().setForeground(TEXT);
        table.setDefaultEditor(Object.class, null);
    }
}
