package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class CTTable extends JTable {
    public CTTable(DefaultTableModel model) {
        super(model);
        init();
    }

    public CTTable() {
        this(new DefaultTableModel());
    }

    private void init() {
        setFont(CTTypography.body());
        setBackground(CTColors.BG_PRIMARY);
        setForeground(CTColors.TEXT_PRIMARY);
        setGridColor(CTColors.BORDER_SUBTLE);
        setShowGrid(true);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setRowHeight(CTSpacing.TABLE_ROW_HEIGHT);
        setIntercellSpacing(new Dimension(0, 0));
        setSelectionBackground(CTColors.ACCENT_RED);
        setSelectionForeground(Color.WHITE);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFocusable(true);
        setCellSelectionEnabled(false);
        setRowSelectionAllowed(true);
        setColumnSelectionAllowed(false);
        setAutoCreateRowSorter(true);

        // Header
        JTableHeader header = getTableHeader();
        header.setFont(CTTypography.headingSm());
        header.setBackground(CTColors.BG_SIDEBAR);
        header.setForeground(CTColors.TEXT_SECONDARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, CTSpacing.BORDER_WIDTH, 0, CTColors.BORDER_SUBTLE));
        header.setReorderingAllowed(true);
        header.setResizingAllowed(true);
        header.setPreferredSize(new Dimension(0, 32));

        // Scroll pane integration
        setFillsViewportHeight(true);

        // Default renderers
        setDefaultRenderer(String.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    setBackground(CTColors.ACCENT_RED);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(row % 2 == 0 ? CTColors.BG_CARD : CTColors.BG_PRIMARY);
                    setForeground(CTColors.TEXT_PRIMARY);
                }
                setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, CTColors.BORDER_SUBTLE));
                setFont(CTTypography.body());
                return c;
            }
        });

        // Scroll pane
        setAutoResizeMode(AUTO_RESIZE_SUBSEQUENT_COLUMNS);
    }

    public static class BadgeCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String text = value != null ? value.toString() : "";

            CTBadge.Variant variant = CTBadge.Variant.NEUTRAL;
            if (text.equalsIgnoreCase("Critical") || text.equalsIgnoreCase("CRITICAL")) {
                variant = CTBadge.Variant.CRITICAL;
            } else if (text.equalsIgnoreCase("High") || text.equalsIgnoreCase("HIGH")) {
                variant = CTBadge.Variant.HIGH;
            } else if (text.equalsIgnoreCase("Medium") || text.equalsIgnoreCase("MEDIUM")) {
                variant = CTBadge.Variant.MEDIUM;
            } else if (text.equalsIgnoreCase("Low") || text.equalsIgnoreCase("LOW")) {
                variant = CTBadge.Variant.LOW;
            } else if (text.equalsIgnoreCase("Info") || text.equalsIgnoreCase("INFO")) {
                variant = CTBadge.Variant.INFO;
            } else if (text.equalsIgnoreCase("Success") || text.equalsIgnoreCase("SUCCESS") || text.equalsIgnoreCase("Conectado") || text.equalsIgnoreCase("OK")) {
                variant = CTBadge.Variant.SUCCESS;
            } else if (text.equalsIgnoreCase("Warning") || text.equalsIgnoreCase("WARNING") || text.equalsIgnoreCase("Pendente") || text.equalsIgnoreCase("Expirado")) {
                variant = CTBadge.Variant.WARNING;
            } else if (text.equalsIgnoreCase("Falhou") || text.equalsIgnoreCase("Erro") || text.equalsIgnoreCase("FAILED") || text.equalsIgnoreCase("ERROR")) {
                variant = CTBadge.Variant.CRITICAL;
            } else if (text.equalsIgnoreCase("Novo") || text.equalsIgnoreCase("NEW")) {
                variant = CTBadge.Variant.INFO;
            } else if (text.equalsIgnoreCase("Confirmado") || text.equalsIgnoreCase("CONFIRMED")) {
                variant = CTBadge.Variant.SUCCESS;
            } else if (text.equalsIgnoreCase("Falso Pos.") || text.equalsIgnoreCase("FALSE_POSITIVE")) {
                variant = CTBadge.Variant.NEUTRAL;
            } else if (text.equalsIgnoreCase("Corrigido") || text.equalsIgnoreCase("FIXED")) {
                variant = CTBadge.Variant.SUCCESS;
            } else if (text.equalsIgnoreCase("Regressão") || text.equalsIgnoreCase("REGRESSED")) {
                variant = CTBadge.Variant.CRITICAL;
            }

            CTBadge badge = new CTBadge(text, variant);
            badge.setHorizontalAlignment(SwingConstants.CENTER);
            badge.setOpaque(true);
            if (isSelected) {
                badge.setBackground(CTColors.ACCENT_RED);
                badge.setForeground(Color.WHITE);
            }
            return badge;
        }
    }

    public static class MonoCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (isSelected) {
                setBackground(CTColors.ACCENT_RED);
                setForeground(Color.WHITE);
            } else {
                setBackground(row % 2 == 0 ? CTColors.BG_CARD : CTColors.BG_PRIMARY);
                setForeground(CTColors.TEXT_PRIMARY);
            }
            setFont(CTTypography.mono());
            setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, CTColors.BORDER_SUBTLE));
            return c;
        }
    }

    public static class ActionCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
            panel.setOpaque(true);

            if (isSelected) {
                panel.setBackground(CTColors.ACCENT_RED);
            } else {
                panel.setBackground(row % 2 == 0 ? CTColors.BG_CARD : CTColors.BG_PRIMARY);
            }

            JButton editBtn = new JButton("✎");
            editBtn.setFont(CTTypography.caption());
            editBtn.setContentAreaFilled(false);
            editBtn.setBorderPainted(false);
            editBtn.setFocusPainted(false);
            editBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            editBtn.setForeground(isSelected ? Color.WHITE : CTColors.TEXT_SECONDARY);

            JButton deleteBtn = new JButton("🗑");
            deleteBtn.setFont(CTTypography.caption());
            deleteBtn.setContentAreaFilled(false);
            deleteBtn.setBorderPainted(false);
            deleteBtn.setFocusPainted(false);
            deleteBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            deleteBtn.setForeground(isSelected ? Color.WHITE : CTColors.STATUS_CRITICAL);

            panel.add(editBtn);
            panel.add(deleteBtn);

            return panel;
        }
    }
}