package com.cybertrace.ui.view;

import com.cybertrace.ui.component.*;
import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SitesView extends JPanel {
    private final JTable sitesTable;
    private final DefaultTableModel tableModel;
    private final CTTextField searchField;
    private final JComboBox<String> authFilter;
    private final CTButton addButton;
    private final CTButton analyzeButton;
    private final CTButton deleteButton;
    private final JLabel selectionLabel;

    public SitesView() {
        setLayout(new BorderLayout());
        setBackground(com.cybertrace.ui.theme.CTColors.BG_PRIMARY);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6));

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        // Search and filters
        JPanel leftToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
        leftToolbar.setOpaque(false);

        searchField = new CTTextField("Buscar...");
        searchField.getTextField().setPreferredSize(new Dimension(300, 36));
        searchField.getTextField().addActionListener(e -> filterTable());
        leftToolbar.add(searchField);

        authFilter = new JComboBox<>(new String[]{"Todos", "Autorizados", "Expirados", "Sem autorização"});
        authFilter.setFont(com.cybertrace.ui.theme.CTTypography.body());
        authFilter.setBackground(com.cybertrace.ui.theme.CTColors.BG_CARD);
        authFilter.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        authFilter.addActionListener(e -> filterTable());
        leftToolbar.add(authFilter);

        JPanel toolbarPanel = new JPanel(new BorderLayout());
        toolbarPanel.setOpaque(false);
        toolbarPanel.add(leftToolbar, BorderLayout.WEST);

        // Right toolbar - actions
        JPanel rightToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, CTSpacing.SPACE_2, 0));
        rightToolbar.setOpaque(false);

        addButton = new CTButton("+ Adicionar Website", CTButton.Variant.PRIMARY);
        addButton.addActionListener(e -> showAddSiteDialog());
        rightToolbar.add(addButton);

        toolbar.add(rightToolbar, BorderLayout.EAST);

        add(toolbar, BorderLayout.NORTH);

        // Table
        String[] columns = {"", "Domínio", "URL Principal", "Última Análise", "Autorização", "Scans", "Vulns", "Ações"};
        this.tableModel = new DefaultTableModel(columns, 0) {
            @Override public Class<?> getColumnClass(int column) {
                return column == 0 ? Boolean.class : String.class;
            }
            @Override public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
        };

        JTable table = new CTTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(250);
        table.getColumnModel().getColumn(2).setCellRenderer(new CTTable.MonoCellRenderer());
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(60);
        table.getColumnModel().getColumn(6).setPreferredWidth(60);
        table.getColumnModel().getColumn(7).setPreferredWidth(100);
        table.getColumnModel().getColumn(7).setCellRenderer(new CTTable.ActionCellRenderer());

        // Empty state
        if (tableModel.getRowCount() == 0) {
            tableModel.addRow(new Object[]{false, "Nenhum website registado", "", "", "", "", "", ""});
        }

        sitesTable = table;

        // Row click -> detail
        sitesTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = sitesTable.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        showDetail(row);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(sitesTable);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(com.cybertrace.ui.theme.CTColors.BG_PRIMARY);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        // Bulk actions bar (initially hidden)
        JPanel bulkBar = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
        bulkBar.setOpaque(false);
        bulkBar.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, com.cybertrace.ui.theme.CTColors.BORDER_SUBTLE),
            javax.swing.BorderFactory.createEmptyBorder(CTSpacing.SPACE_2, CTSpacing.SPACE_4, CTSpacing.SPACE_2, CTSpacing.SPACE_4)
        ));
        bulkBar.setVisible(false);

        this.selectionLabel = new JLabel("0 selecionados");
        selectionLabel.setFont(com.cybertrace.ui.theme.CTTypography.body());
        selectionLabel.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);

        analyzeButton = new CTButton("Analisar Selecionados", CTButton.Variant.PRIMARY);
        analyzeButton.addActionListener(e -> bulkAnalyze());

        CTButton exportButton = new CTButton("Exportar", CTButton.Variant.SECONDARY);
        exportButton.addActionListener(e -> bulkExport());

        deleteButton = new CTButton("Eliminar", CTButton.Variant.DANGER);
        deleteButton.addActionListener(e -> bulkDelete());

        JPanel bulkLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
        bulkLeft.setOpaque(false);
        bulkLeft.add(selectionLabel);

        JPanel bulkRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, CTSpacing.SPACE_2, 0));
        bulkRight.setOpaque(false);
        bulkRight.add(analyzeButton);
        bulkRight.add(exportButton);
        bulkRight.add(deleteButton);

        JPanel bulkContainer = new JPanel(new BorderLayout());
        bulkContainer.setOpaque(false);
        bulkContainer.add(bulkLeft, BorderLayout.WEST);
        bulkContainer.add(bulkRight, BorderLayout.EAST);

        bulkBar.add(bulkContainer);

        add(bulkBar, BorderLayout.SOUTH);
    }

    private void filterTable() {
        // Implement filtering logic
    }

    private void showAddSiteDialog() {
        // Show dialog to add new site
    }

    private void showDetail(int row) {
        // Show detail dialog
    }

    private void bulkAnalyze() {
        // Bulk analyze selected sites
    }

    private void bulkExport() {
        // Export selected sites
    }

    private void bulkDelete() {
        // Delete selected sites
    }

    public void load() {
        // Load sites from database
    }
}