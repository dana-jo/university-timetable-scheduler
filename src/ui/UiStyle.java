package ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.Color;
import java.awt.Font;

final class UiStyle {
    static final Color NAVY = new Color(24, 45, 76);
    static final Color BLUE = new Color(28, 82, 143);
    static final Color SECONDARY_BUTTON = new Color(211, 224, 240);
    static final Color SECONDARY_BORDER = new Color(126, 151, 181);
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
        button.setUI(new BasicButtonUI());
        button.setFont(BOLD);
        button.setForeground(WHITE);
        button.setBackground(BLUE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NAVY),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)));
    }

    static void secondary(JButton button) {
        button.setUI(new BasicButtonUI());
        button.setFont(BODY);
        button.setForeground(NAVY);
        button.setBackground(SECONDARY_BUTTON);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SECONDARY_BORDER),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));
    }

    static void card(JComponent component) {
        component.setBackground(WHITE);
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
    }
}
