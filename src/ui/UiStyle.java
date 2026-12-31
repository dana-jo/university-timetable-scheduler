package ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Font;

final class UiStyle {
    static final Color NAVY = new Color(24, 45, 76);
    static final Color BLUE = new Color(48, 105, 170);
    static final Color PALE_BLUE = new Color(238, 244, 251);
    static final Color TEXT = new Color(41, 52, 68);
    static final Color MUTED = new Color(111, 124, 142);
    static final Color BORDER = new Color(218, 226, 236);
    static final Color WHITE = Color.WHITE;
    static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14);
    static final Font BOLD = new Font("Segoe UI", Font.BOLD, 14);

    private UiStyle() {
    }

    static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY);
        label.setForeground(TEXT);
        return label;
    }

    static void field(JTextField field) {
        field.setFont(BODY);
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
    }

    static void primary(JButton button) {
        button.setFont(BOLD);
        button.setForeground(WHITE);
        button.setBackground(BLUE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
    }

    static void secondary(JButton button) {
        button.setFont(BODY);
        button.setForeground(NAVY);
        button.setBackground(PALE_BLUE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 13, 8, 13));
    }

    static void card(JComponent component) {
        component.setBackground(WHITE);
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
    }
}
