package com.photography.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Utility class for UI styling and modern aesthetics.
 */
public class UIStyle {
    // "Clean Light" Theme Palette
    public static final Color BG_PRIMARY = new Color(255, 255, 255); // Pure White
    public static final Color BG_SECONDARY = new Color(243, 246, 249); // Very Light Blue-Gray
    public static final Color BG_TERTIARY = new Color(229, 231, 235); // Light Gray Border
    public static final Color ACCENT = new Color(37, 99, 235); // Business Blue
    public static final Color TEXT_PRIMARY = new Color(17, 24, 39); // Blue-Black Dark Text
    public static final Color TEXT_SECONDARY = new Color(107, 114, 128); // Medium Neutral Gray
    public static final Color SUCCESS = new Color(22, 163, 74); // Vibrant Green
    public static final Color ERROR = new Color(220, 38, 38); // Red Alert

    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);

    /**
     * Set up global UI Manager defaults for a modern look.
     */
    public static void setupGlobalUI() {
        try {
            // Base Colors for Light Theme
            UIManager.put("control", BG_PRIMARY);
            UIManager.put("nimbusBase", BG_SECONDARY);
            UIManager.put("nimbusBlueGrey", BG_TERTIARY);
            UIManager.put("nimbusFocus", ACCENT);

            UIManager.put("Panel.background", BG_PRIMARY);
            UIManager.put("Label.foreground", TEXT_PRIMARY);
            UIManager.put("Label.font", FONT_NORMAL);

            UIManager.put("Button.background", BG_SECONDARY);
            UIManager.put("Button.foreground", TEXT_PRIMARY);
            UIManager.put("Button.font", FONT_NORMAL);
            UIManager.put("Button.border", BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BG_TERTIARY, 1),
                    BorderFactory.createEmptyBorder(5, 15, 5, 15)));

            UIManager.put("TextField.background", Color.WHITE);
            UIManager.put("TextField.foreground", TEXT_PRIMARY);
            UIManager.put("TextField.caretForeground", TEXT_PRIMARY);
            UIManager.put("TextField.border", BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BG_TERTIARY, 1),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)));

            UIManager.put("PasswordField.background", Color.WHITE);
            UIManager.put("PasswordField.foreground", TEXT_PRIMARY);
            UIManager.put("PasswordField.caretForeground", TEXT_PRIMARY);
            UIManager.put("PasswordField.border", BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BG_TERTIARY, 1),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)));

            UIManager.put("TextArea.background", Color.WHITE);
            UIManager.put("TextArea.foreground", TEXT_PRIMARY);

            UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(BG_TERTIARY));
            UIManager.put("Table.background", Color.WHITE);
            UIManager.put("Table.foreground", TEXT_PRIMARY);
            UIManager.put("Table.gridColor", BG_TERTIARY);
            UIManager.put("Table.selectionBackground", ACCENT);
            UIManager.put("Table.selectionForeground", Color.WHITE);

            UIManager.put("TableHeader.background", BG_SECONDARY);
            UIManager.put("TableHeader.foreground", TEXT_PRIMARY);
            UIManager.put("TableHeader.font", FONT_SMALL);

            UIManager.put("TabbedPane.background", BG_PRIMARY);
            UIManager.put("TabbedPane.foreground", TEXT_PRIMARY);
            UIManager.put("TabbedPane.selected", BG_TERTIARY);

            UIManager.put("OptionPane.background", BG_PRIMARY);
            UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);

            UIManager.put("ComboBox.background", Color.WHITE);
            UIManager.put("ComboBox.foreground", TEXT_PRIMARY);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Style a button to look more modern.
     */
    public static void stylePrimaryButton(JButton button) {
        button.setBackground(ACCENT);
        button.setForeground(BG_PRIMARY);
        button.setFocusPainted(false);
        button.setFont(FONT_NORMAL.deriveFont(Font.BOLD));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /**
     * Style a panel as a container with secondary background and rounded-like
     * border.
     */
    public static void styleCardPanel(JPanel panel) {
        panel.setBackground(BG_SECONDARY);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BG_TERTIARY, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
    }

    /**
     * Explicitly style a label to ensure contrast.
     */
    public static void styleLabel(JLabel label, boolean isSecondary) {
        label.setForeground(isSecondary ? TEXT_SECONDARY : TEXT_PRIMARY);
        if (isSecondary) {
            label.setFont(FONT_SMALL);
        } else {
            label.setFont(FONT_NORMAL);
        }
    }

    /**
     * Explicitly style a table for dark theme consistency.
     */
    public static void styleTable(JTable table) {
        table.setBackground(BG_SECONDARY);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BG_TERTIARY);
        table.setSelectionBackground(ACCENT);
        table.setSelectionForeground(BG_PRIMARY);
        table.setRowHeight(30);

        table.getTableHeader().setBackground(BG_PRIMARY);
        table.getTableHeader().setForeground(TEXT_PRIMARY);
        table.getTableHeader().setFont(FONT_SMALL);
    }

    /**
     * Style text fields explicitly.
     */
    public static void styleTextField(JTextField field) {
        field.setBackground(BG_SECONDARY);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
    }

    /**
     * Style combo boxes explicitly.
     */
    public static void styleComboBox(JComboBox<?> box) {
        box.setBackground(BG_SECONDARY);
        box.setForeground(TEXT_PRIMARY);
    }

    /**
     * Create a modern header component.
     */
    public static JLabel createHeader(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_TITLE);
        label.setForeground(ACCENT);
        label.setBorder(new EmptyBorder(0, 0, 20, 0));
        return label;
    }
}
