package com.cybertrace.ui.component;

import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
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
        setBackground(CTColors.BG_CARD);
        setForeground(CTColors.TEXT_PRIMARY);
        setGridColor(CTColors.BORDER_ROW);
        setShowGrid(true);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setRowHeight(CTSpacing.TABLE_ROW_HEIGHT);
        setIntercellSpacing(new Dimension(0, 0));
        setSelectionBackground(CTColors.BG_SURFACE);
        setSelectionForeground(CTColors.TEXT_PRIMARY);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFocusable(true);
        setCellSelectionEnabled(false);
        setRowSelectionAllowed(true);
        setColumnSelectionAllowed(false);
        setAutoCreateRowSorter(false);
        setFillsViewportHeight(true);
        setAutoResizeMode(AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        setDefaultRenderer(Object.class, new RowRenderer());
        setDefaultRenderer(String.class, new RowRenderer());

        JTableHeader header = getTableHeader();
        header.setFont(CTTypography.headingSm());
        header.setBackground(CTColors.BG_SIDEBAR);
        header.setForeground(CTColors.TEXT_SECONDARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, CTSpacing.BORDER_WIDTH, 0, CTColors.BORDER_SUBTLE));
        header.setReorderingAllowed(true);
        header.setResizingAllowed(true);
        header.setPreferredSize(new Dimension(0, CTSpacing.TABLE_HEADER_HEIGHT));
        header.setDefaultRenderer(new HeaderRenderer());
    }

    public void setDensity(int rowHeight) {
        setRowHeight(rowHeight);
    }

    public void configureColumns(int... widths) {
        TableColumnModel columns = getColumnModel();
        for (int i = 0; i < Math.min(widths.length, columns.getColumnCount()); i++) {
            columns.getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    public void setColumnRenderer(int column, javax.swing.table.TableCellRenderer renderer) {
        if (column >= 0 && column < getColumnModel().getColumnCount()) {
            getColumnModel().getColumn(column).setCellRenderer(renderer);
        }
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
            label.setFont(CTTypography.headingSm());
            label.setForeground(CTColors.TEXT_SECONDARY);
            label.setBackground(CTColors.BG_SIDEBAR);
            label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, CTColors.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(0, CTSpacing.SPACE_3, 0, CTSpacing.SPACE_3)
            ));
            label.setHorizontalAlignment(SwingConstants.LEFT);
            return label;
        }
    }

    private static class RowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(CTTypography.body());
            setForeground(isSelected ? CTColors.TEXT_PRIMARY : CTColors.TEXT_PRIMARY);
            setBackground(isSelected ? CTColors.BG_SURFACE : CTColors.BG_CARD);
            setBorder(BorderFactory.createCompoundBorder(
                isSelected && column == 0
                    ? BorderFactory.createMatteBorder(0, 3, 1, 0, CTColors.ACCENT_RED)
                    : BorderFactory.createMatteBorder(0, 0, 1, 0, CTColors.BORDER_ROW),
                BorderFactory.createEmptyBorder(0, CTSpacing.SPACE_3, 0, CTSpacing.SPACE_3)
            ));
            setToolTipText(value == null ? null : value.toString());
            return this;
        }
    }

    public static class BadgeCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            String text = value != null ? value.toString() : "";
            CTBadge badge = new CTBadge(text, variantFor(text));
            badge.setToolTipText(text);
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            panel.setOpaque(true);
            panel.setBackground(isSelected ? CTColors.BG_SURFACE : CTColors.BG_CARD);
            panel.setBorder(BorderFactory.createCompoundBorder(
                isSelected && column == 0
                    ? BorderFactory.createMatteBorder(0, 3, 1, 0, CTColors.ACCENT_RED)
                    : BorderFactory.createMatteBorder(0, 0, 1, 0, CTColors.BORDER_ROW),
                BorderFactory.createEmptyBorder(8, CTSpacing.SPACE_3, 8, CTSpacing.SPACE_3)
            ));
            panel.add(badge);
            return panel;
        }

        static CTBadge.Variant variantFor(String text) {
            return switch (text.toLowerCase()) {
                case "critical", "crítica", "erro", "falhou", "regressão", "expirada" -> CTBadge.Variant.CRITICAL;
                case "high", "alta", "quota excedida" -> CTBadge.Variant.HIGH;
                case "medium", "média", "warning", "aviso", "pendente", "em execução" -> CTBadge.Variant.MEDIUM;
                case "low", "baixa" -> CTBadge.Variant.LOW;
                case "success", "sucesso", "conectado", "ok", "concluído", "confirmado", "corrigido", "válida" -> CTBadge.Variant.SUCCESS;
                case "info" -> CTBadge.Variant.INFO;
                default -> CTBadge.Variant.NEUTRAL;
            };
        }
    }

    public static class MonoCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(CTTypography.mono());
            setForeground(CTColors.TEXT_PRIMARY);
            setBackground(isSelected ? CTColors.BG_SURFACE : CTColors.BG_CARD);
            setBorder(BorderFactory.createCompoundBorder(
                isSelected && column == 0
                    ? BorderFactory.createMatteBorder(0, 3, 1, 0, CTColors.ACCENT_RED)
                    : BorderFactory.createMatteBorder(0, 0, 1, 0, CTColors.BORDER_ROW),
                BorderFactory.createEmptyBorder(0, CTSpacing.SPACE_3, 0, CTSpacing.SPACE_3)
            ));
            setToolTipText(value == null ? null : value.toString());
            return this;
        }
    }

    public static class ActionCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, CTSpacing.SPACE_1, 0));
            panel.setOpaque(true);
            panel.setBackground(isSelected ? CTColors.BG_SURFACE : CTColors.BG_CARD);
            panel.setBorder(BorderFactory.createCompoundBorder(
                isSelected && column == 0
                    ? BorderFactory.createMatteBorder(0, 3, 1, 0, CTColors.ACCENT_RED)
                    : BorderFactory.createMatteBorder(0, 0, 1, 0, CTColors.BORDER_ROW),
                BorderFactory.createEmptyBorder(6, CTSpacing.SPACE_2, 6, CTSpacing.SPACE_2)
            ));
            panel.add(actionIcon("eye", "Abrir detalhes", CTColors.TEXT_SECONDARY));
            panel.add(actionIcon("edit", "Editar", CTColors.TEXT_SECONDARY));
            panel.add(actionIcon("delete", "Eliminar", CTColors.STATUS_CRITICAL));
            return panel;
        }

        private JLabel actionIcon(String icon, String tooltip, Color color) {
            JLabel label = new JLabel(CTIcon.load(icon, 16, color));
            label.setToolTipText(tooltip);
            label.getAccessibleContext().setAccessibleName(tooltip);
            return label;
        }
    }
}
