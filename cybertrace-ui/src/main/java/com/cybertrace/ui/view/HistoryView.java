package com.cybertrace.ui.view;

import com.cybertrace.ui.component.*;
import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class HistoryView extends JPanel {
    private final JTable historyTable;
    private final DefaultTableModel tableModel;
    private final JComboBox<String> providerFilter;
    private final JComboBox<String> statusFilter;
    private final JComboBox<String> dateRangeFilter;

    public HistoryView() {
        setLayout(new BorderLayout());
        setBackground(com.cybertrace.ui.theme.CTColors.BG_PRIMARY);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6));

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        JPanel leftToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
        leftToolbar.setOpaque(false);

        dateRangeFilter = new JComboBox<>(new String[]{"Últimas 24h", "Últimos 7 dias", "Últimos 30 dias", "Todo o histórico"});
        dateRangeFilter.setFont(com.cybertrace.ui.theme.CTTypography.body());
        dateRangeFilter.setBackground(com.cybertrace.ui.theme.CTColors.BG_CARD);
        dateRangeFilter.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        leftToolbar.add(dateRangeFilter);

        providerFilter = new JComboBox<>(new String[]{"Todos", "VulnRadar", "Shodan", "Guardr"});
        providerFilter.setFont(com.cybertrace.ui.theme.CTTypography.body());
        providerFilter.setBackground(com.cybertrace.ui.theme.CTColors.BG_CARD);
        providerFilter.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        leftToolbar.add(providerFilter);

        statusFilter = new JComboBox<>(new String[]{"Todos", "Sucesso", "Erro", "Quota excedida", "Cancelado"});
        statusFilter.setFont(com.cybertrace.ui.theme.CTTypography.body());
        statusFilter.setBackground(com.cybertrace.ui.theme.CTColors.BG_CARD);
        statusFilter.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        leftToolbar.add(statusFilter);

        leftToolbar.add(new JSeparator(SwingConstants.VERTICAL));

        CTButton exportButton = new CTButton("Exportar CSV", CTButton.Variant.SECONDARY);
        leftToolbar.add(exportButton);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(leftToolbar, BorderLayout.WEST);

        add(toolbar, BorderLayout.NORTH);

        // Table
        String[] columns = {"Timestamp", "Fornecedor", "Método", "Endpoint", "Status", "Duração", "Erro"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable table = new CTTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(140);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(300);
        table.getColumnModel().getColumn(3).setCellRenderer(new CTTable.MonoCellRenderer());
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setCellRenderer(new CTTable.BadgeCellRenderer());
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(200);
        table.getColumnModel().getColumn(6).setCellRenderer(new CTTable.MonoCellRenderer());

        // Empty state
        if (tableModel.getRowCount() == 0) {
            tableModel.addRow(new Object[]{"—", "Histórico vazio", "", "", "", "", ""});
        }

        JTable table = new CTTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(140);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(300);
        table.getColumnModel().getColumn(3).setCellRenderer(new CTTable.MonoCellRenderer());
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setCellRenderer(new CTTable.BadgeCellRenderer());
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(200);
        table.getColumnModel().getColumn(6).setCellRenderer(new CTTable.MonoCellRenderer());

        // Row click -> detail
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        showDetail(row);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(com.cybertrace.ui.theme.CTColors.BG_PRIMARY);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        // Pagination
        JPanel pagination = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        pagination.setOpaque(false);
        CTButton prevButton = new CTButton("Anterior", CTButton.Variant.SECONDARY);
        CTButton nextButton = new CTButton("Próxima", CTButton.Variant.SECONDARY);
        JLabel pageLabel = new JLabel("Página 1 de 1");
        pageLabel.setFont(com.cybertrace.ui.theme.CTTypography.body());
        pageLabel.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);

        JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        paginationPanel.setOpaque(false);
        paginationPanel.add(prevButton);
        paginationPanel.add(pageLabel);
        paginationPanel.add(nextButton);

        add(paginationPanel, BorderLayout.SOUTH);
    }

    private void showDetail(int row) {
        // Show detail modal with sanitized request/response
    }
}