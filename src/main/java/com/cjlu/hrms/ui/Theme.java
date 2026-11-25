package com.cjlu.hrms.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

/** One place for colours, fonts and the small factory methods every screen reuses. */
public final class Theme {

    public static final Color NAVY = new Color(0x16243B);
    public static final Color NAVY_LIGHT = new Color(0x21344F);
    public static final Color ACCENT = new Color(0x2F6FED);
    public static final Color ACCENT_DARK = new Color(0x1F56C4);
    public static final Color BACKGROUND = new Color(0xF4F6F9);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xDFE3E8);
    public static final Color TEXT = new Color(0x1F2933);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color SUCCESS = new Color(0x2E7D32);
    public static final Color DANGER = new Color(0xC62828);
    public static final Color ROW_ALT = new Color(0xFAFBFC);

    public static final String FAMILY = "Segoe UI";

    private Theme() {
    }

    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // The cross-platform look and feel is a perfectly usable fallback.
        }
        UIManager.put("Table.showGrid", Boolean.FALSE);
        UIManager.put("Table.intercellSpacing", new java.awt.Dimension(0, 1));
        UIManager.put("ToolTip.font", font(Font.PLAIN, 12));
    }

    public static Font font(int style, int size) {
        return new Font(FAMILY, style, size);
    }

    public static Font body() {
        return font(Font.PLAIN, 14);
    }

    public static Font bodyBold() {
        return font(Font.BOLD, 14);
    }

    public static Font small() {
        return font(Font.PLAIN, 12);
    }

    public static Font h1() {
        return font(Font.BOLD, 26);
    }

    public static Font h2() {
        return font(Font.BOLD, 18);
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(h1());
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel subtitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(body());
        label.setForeground(MUTED);
        return label;
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(body());
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.BOLD, 12));
        label.setForeground(MUTED);
        return label;
    }

    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(bodyBold());
        button.setForeground(Color.WHITE);
        button.setBackground(ACCENT);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_DARK),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        return button;
    }

    public static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(body());
        button.setForeground(TEXT);
        button.setBackground(CARD);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 16, 7, 16)));
        return button;
    }

    public static JButton dangerButton(String text) {
        JButton button = secondaryButton(text);
        button.setForeground(DANGER);
        return button;
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(16, 18, 16, 18));
    }

    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD);
        panel.setBorder(cardBorder());
        return panel;
    }

    public static void styleField(JComponent field) {
        field.setFont(body());
        field.setBackground(CARD);
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }
}