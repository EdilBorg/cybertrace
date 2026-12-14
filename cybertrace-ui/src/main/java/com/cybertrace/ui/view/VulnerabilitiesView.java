package com.cybertrace.ui.view;

import com.cybertrace.ui.component.*;
import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;

public class VulnerabilitiesView extends JPanel {
    private final JTable vulnTable;
    private final DefaultTableModel tableModel;
    private final JTextField searchField;
    private final JComboBox<String> severityFilter;
    private final JComboBox<String> providerFilter;
    private final JComboBox<String> statusFilter;

    public VulnerabilitiesView() {
        setLayout(new BorderLayout());
        setBackground(com.cybertrace.ui.theme.CTColors.BG_PRIMARY);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6));

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        JPanel leftToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
        leftToolbar.setOpaque(false);

        searchField = new CTTextField("Buscar por título, CVE...");
        searchField.getTextField().setPreferredSize(new Dimension(300, 36));
        searchField.getTextField().addActionListener(e -> filterTable());
        leftToolbar.add(searchField);

        severityFilter = new JComboBox<>(new String[]{"Todas", "Critical", "High", "Medium", "Low", "Info"});
        severityFilter.setFont(com.cybertrace.ui.theme.CTTypography.body());
        severityFilter.setBackground(com.cybertrace.ui.theme.CTColors.BG_CARD);
        severityFilter.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        severityFilter.addActionListener(e -> filterTable());
        leftToolbar.add(severityFilter);

        providerFilter = new JComboBox<>(new String[]{"Todos", "VulnRadar", "Shodan", "Guardr"});
        providerFilter.setFont(com.cybertrace.ui.theme.CTTypography.body());
        providerFilter.setBackground(com.cybertrace.ui.theme.CTColors.BG_CARD);
        providerFilter.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        providerFilter.addActionListener(e -> filterTable());
        leftToolbar.add(providerFilter);

        statusFilter = new JComboBox<>(new String[]{"Todos", "Novo", "A Investigar", "Confirmado", "Falso Pos.", "Corrigido", "Regressão"});
        statusFilter.setFont(com.cybertrace.ui.theme.CTTypography.body());
        statusFilter.setBackground(com.cybertrace.ui.theme.CTColors.BG_CARD);
        statusFilter.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        statusFilter.addActionListener(e -> filterTable());
        leftToolbar.add(statusFilter);

        JPanel leftToolbarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
        leftToolbarPanel.setOpaque(false);
        leftToolbarPanel.add(searchField);
        leftToolbarPanel.add(severityFilter);
        leftToolbarPanel.add(providerFilter);
        leftToolbarPanel.add(statusFilter);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(leftToolbarPanel, BorderLayout.WEST);

        CTButton exportButton = new CTButton("Exportar", CTButton.Variant.SECONDARY);
        JPanel rightToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightToolbar.setOpaque(false);
        rightToolbar.add(exportButton);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(leftToolbarPanel, BorderLayout.WEST);
        toolbar.add(rightToolbar, BorderLayout.EAST);

        add(toolbar, BorderLayout.NORTH);

        // Table
        String[] columns = {"", "Severidade", "Título", "Ativo", "Origem", "Confiança", "1ª Detecção", "Status"};
        DefaultTableModel tableModel = new DefaultTableModel(new String[]{"", "Severidade", "Título", "Ativo", "Origem", "Confiança", "1ª Detecção", "Status"}, 0) {
            @Override public Class<?> getColumnClass(int column) {
                return column == 0 ? Boolean.class : String.class;
            }
            @Override public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
        };

        JTable table = new CTTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setCellRenderer(new CTTable.BadgeCellRenderer());
        table.getColumnModel().getColumn(2).setPreferredWidth(300);
        table.getColumnModel().getColumn(2).setCellRenderer(new CTTable.MonoCellRenderer());
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(120);
        table.getColumnModel().getColumn(7).setPreferredWidth(100);
        table.getColumnModel().getColumn(7).setCellRenderer(new CTTable.BadgeCellRenderer());

        // Empty state
        if (tableModel.getRowCount() == 0) {
            tableModel.addRow(new Object[]{false, "", "Nenhuma vulnerabilidade encontrada", "", "", "", "", ""});
        }

        JTable table = new CTTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setCellRenderer(new CTTable.BadgeCellRenderer());
        table.getColumnModel().getColumn(2).setPreferredWidth(300);
        table.getColumnModel().getColumn(2).setCellRenderer(new CTTable.MonoCellRenderer());
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(120);
        table.getColumnModel().getColumn(7).setPreferredWidth(100);
        table.getColumnModel().getColumn(7).setCellRenderer(new CTTable.BadgeCellRenderer());

        // Empty state
        if (tableModel.getRowCount() == 0) {
            tableModel.addRow(new Object[]{false, "", "Nenhuma vulnerabilidade encontrada", "", "", "", "", ""});
        }

        JTable table = new CTTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setCellRenderer(new CTTable.BadgeCellRenderer());
        table.getColumnModel().getColumn(2).setPreferredWidth(300);
        table.getColumnModel().getColumn(2).setCellRenderer(new CTTable.MonoCellRenderer());
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(120);
        table.getColumnModel().getColumn(7).setPreferredWidth(100);
        table.getColumnModel().getColumn(7).setCellRenderer(new CTTable.BadgeCellRenderer());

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

    private void filterTable() {
        // Implement filtering
    }

    private void showDetail(int row) {
        // Show detail modal
    }
}