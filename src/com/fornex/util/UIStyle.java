package com.fornex.util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Centralized Cyber-Security Design System and UI Utilities.
 * Provides high-contrast, crystal-clear typography, robust button painting,
 * and dark-mode styled dropdowns that remain legible across all Windows environments.
 */
public class UIStyle {

    // Cyber Security Theme Color Palette
    public static final Color BG_DARK = new Color(13, 19, 31);         // #0d131f
    public static final Color BG_SIDEBAR = new Color(18, 25, 41);      // #121929
    public static final Color BG_CARD = new Color(22, 32, 50);         // #162032
    public static final Color BG_CARD_HOVER = new Color(38, 54, 84);   // #263654
    public static final Color BG_INPUT = new Color(26, 38, 59);        // #1a263b
    public static final Color BORDER_COLOR = new Color(55, 78, 115);   // #374e73
    public static final Color BORDER_FOCUS = new Color(0, 173, 181);   // #00ADB5

    public static final Color CYAN_ACCENT = new Color(0, 173, 181);    // #00ADB5
    public static final Color CYAN_LIGHT = new Color(0, 210, 211);     // #00d2d3
    public static final Color SUCCESS_GREEN = new Color(16, 185, 129); // #10B981
    public static final Color WARNING_AMBER = new Color(245, 158, 11); // #F59E0B
    public static final Color DANGER_RED = new Color(239, 68, 68);     // #EF4444
    public static final Color INFO_BLUE = new Color(59, 130, 246);     // #3B82F6

    public static final Color TEXT_PRIMARY = new Color(248, 250, 252); // #F8FAFC - crisp white
    public static final Color TEXT_MUTED = new Color(175, 190, 215);   // #AFBED7 - clear readable slate
    public static final Color TEXT_CYAN = new Color(103, 232, 249);    // #67e8f9

    // Standard Typography
    public static final Font FONT_HEADER_LARGE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADER_MEDIUM = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_REGULAR_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    /**
     * Styles a modern button with cyber theme.
     * Uses custom paintComponent to guarantee opaque, high-contrast backgrounds
     * regardless of Windows Look-and-Feel overrides.
     */
    public static JButton createButton(String text, Color bgColor, Color fgColor) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (!isEnabled()) {
                    g2.setColor(new Color(25, 35, 52));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                    setForeground(new Color(100, 116, 139));
                } else if (getModel().isPressed()) {
                    g2.setColor(bgColor.darker());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                    setForeground(fgColor);
                } else if (getModel().isRollover()) {
                    g2.setColor(bgColor.brighter());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                    setForeground(fgColor);
                } else {
                    g2.setColor(bgColor);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                    setForeground(fgColor);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setFont(FONT_REGULAR_BOLD);
        btn.setForeground(fgColor);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color borderColor = (bgColor.equals(CYAN_ACCENT) || bgColor.equals(SUCCESS_GREEN) || bgColor.equals(DANGER_RED))
                ? bgColor.darker()
                : new Color(70, 95, 135);

        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)
        ));
        return btn;
    }

    public static JButton createPrimaryButton(String text) {
        return createButton(text, CYAN_ACCENT, Color.BLACK);
    }

    public static JButton createSuccessButton(String text) {
        return createButton(text, SUCCESS_GREEN, Color.WHITE);
    }

    public static JButton createDangerButton(String text) {
        return createButton(text, DANGER_RED, Color.WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        return createButton(text, new Color(45, 85, 125), Color.WHITE);
    }

    /**
     * Styles an input text field.
     */
    public static void styleTextField(JTextField field) {
        field.setBackground(BG_INPUT);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(CYAN_ACCENT);
        field.setFont(FONT_REGULAR);
        field.setDisabledTextColor(new Color(160, 175, 200));
        field.setSelectedTextColor(Color.BLACK);
        field.setSelectionColor(CYAN_ACCENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }

    /**
     * Styles a combo box and ensures its popup list is high-contrast and legible.
     */
    public static void styleComboBox(JComboBox<?> box) {
        box.setBackground(BG_INPUT);
        box.setForeground(TEXT_PRIMARY);
        box.setFont(FONT_REGULAR);
        box.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setFont(FONT_REGULAR);
                if (isSelected) {
                    l.setBackground(CYAN_ACCENT);
                    l.setForeground(Color.BLACK);
                } else {
                    l.setBackground(BG_CARD);
                    l.setForeground(TEXT_PRIMARY);
                }
                l.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                return l;
            }
        });
    }

    /**
     * Styles a data table for cyber crime records.
     */
    public static void styleTable(JTable table) {
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_COLOR);
        table.setFont(FONT_REGULAR);
        table.setRowHeight(32);
        table.setSelectionBackground(new Color(0, 173, 181, 75));
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(false);

        // Header style
        JTableHeader header = table.getTableHeader();
        header.setBackground(BG_DARK);
        header.setForeground(CYAN_LIGHT);
        header.setFont(FONT_TITLE);
        header.setPreferredSize(new Dimension(0, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, CYAN_ACCENT));

        // Cell renderer with subtle alternate rows
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFoc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, isSel, hasFoc, row, col);
                if (!isSel) {
                    c.setBackground(row % 2 == 0 ? BG_CARD : new Color(18, 27, 43));
                    c.setForeground(TEXT_PRIMARY);
                } else {
                    c.setBackground(new Color(0, 173, 181, 85));
                    c.setForeground(Color.WHITE);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }

    /**
     * Styles a scrollpane.
     */
    public static void styleScrollPane(JScrollPane sp) {
        sp.setBackground(BG_DARK);
        sp.getViewport().setBackground(BG_DARK);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
    }

    /**
     * Creates a styled card container.
     */
    public static JPanel createCardPanel() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        return p;
    }
}
