package com.trainingproject.issuetracksys.ui;

import com.formdev.flatlaf.FlatClientProperties;
import javax.swing.*;
import java.awt.*;

public class UIUtils {

    public static final Color PRIMARY_COLOR = new Color(99, 102, 241);   // Electric Violet
    public static final Color SECONDARY_COLOR = new Color(244, 63, 94); // Vibrant Rose
    public static final Color ACCENT_COLOR = new Color(6, 182, 212);    // Luminous Cyan
    public static final Color BACKGROUND_COLOR = new Color(248, 250, 252); // Crystal White
    public static final Color SIDEBAR_COLOR = new Color(15, 23, 42);    // Deep Midnight
    
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.PLAIN, 16);
    public static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font INPUT_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public static void applyStyle(JComponent component, String styleType) {
        switch (styleType) {
            case "title" -> {
                component.setFont(TITLE_FONT);
                component.setForeground(PRIMARY_COLOR);
            }
            case "input" -> {
                component.putClientProperty(FlatClientProperties.STYLE, "arc: 12; background: #ffffff; focusColor: #6366f1");
                component.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter detail...");
                component.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
                component.setFont(INPUT_FONT);
            }
            case "button-primary" -> {
                component.putClientProperty(FlatClientProperties.STYLE, "arc: 12; background: #6366f1; foreground: #ffffff; hoverBackground: #4f46e5");
                component.setFont(LABEL_FONT);
                component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
            case "button-link" -> {
                component.setForeground(ACCENT_COLOR);
                component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                ((JButton)component).setBorderPainted(false);
                ((JButton)component).setContentAreaFilled(false);
            }
        }
    }

    public static void prepareTable(JTable table) {
        table.setRowHeight(55);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(238, 242, 255));
        table.setSelectionForeground(PRIMARY_COLOR);
        table.setFont(INPUT_FONT);

        // Vibrant Header Styling
        table.getTableHeader().setPreferredSize(new Dimension(0, 50));
        table.getTableHeader().setBackground(PRIMARY_COLOR);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(LABEL_FONT);
        table.getTableHeader().setReorderingAllowed(false);
        
        // Alternate Row Shading
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                java.awt.Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                if (!s) {
                    comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                ((JLabel)comp).setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
                return comp;
            }
        });
    }

    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 25; background: #ffffff");
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }
}
