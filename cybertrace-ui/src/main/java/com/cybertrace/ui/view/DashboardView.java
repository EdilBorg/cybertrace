package com.cybertrace.ui.view;

import com.cybertrace.ui.component.*;
import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class DashboardView extends JPanel {
    private final JLabel totalProjectsLabel;
    private final JLabel totalAssetsLabel;
    private final JLabel totalScansLabel;
    private final JLabel vulnCriticalLabel;
    private final JLabel vulnHighLabel;
    private final JLabel vulnMediumLabel;
    private final JLabel vulnLowLabel;
    private final JTable activityTable;
    private final DefaultTableModel activityModel;

    public DashboardView() {
        setLayout(new BorderLayout());
        setBackground(com.cybertrace.ui.theme.CTColors.BG_PRIMARY);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Dashboard");
        title.setFont(CTTypography.headingLg());
        title.setForeground(CTColors.TEXT_PRIMARY);
        add(title, BorderLayout.NORTH);

        // Stats row
        JPanel statsRow = new JPanel(new GridLayout(1, 4, CTSpacing.SPACE_4, 0));
        statsRow.setOpaque(false);

        totalProjectsLabel = createStatCard("Websites", "0", CTColors.STATUS_INFO);
        totalAssetsLabel = createStatCard("Ativos", "0", CTColors.STATUS_SUCCESS);
        totalScansLabel = createStatCard("Scans", "0", CTColors.STATUS_WARNING);
        vulnCriticalLabel = createStatCard("Críticas", "0", CTColors.STATUS_CRITICAL);

        statsRow.add(totalProjectsLabel);
        statsRow.add(totalAssetsLabel);
        statsRow.add(totalScansLabel);
        statsRow.add(vulnCriticalLabel);

        // Charts row
        JPanel chartsRow = new JPanel(new GridLayout(1, 2, CTSpacing.SPACE_4, 0));
        chartsRow.setOpaque(false);

        JPanel vulnChart = createVulnChartCard();
        JPanel activityCard = createActivityCard();

        chartsRow.add(vulnChart);
        chartsRow.add(activityCard);

        // Providers row
        JPanel providersRow = createProvidersRow();

        // Layout
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setOpaque(false);
        mainContent.add(statsRow);
        mainContent.add(Box.createVerticalStrut(CTSpacing.SPACE_6));
        mainContent.add(chartsRow);
        mainContent.add(Box.createVerticalStrut(CTSpacing.SPACE_6));
        mainContent.add(providersRow);

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(com.cybertrace.ui.theme.CTColors.BG_PRIMARY);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JLabel createStatCard(String label, String value, Color accent) {
        JPanel card = new CTCard();
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(200, 100));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(com.cybertrace.ui.theme.CTTypography.display());
        valueLabel.setForeground(accent);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel labelLabel = new JLabel(label);
        labelLabel.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        labelLabel.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        labelLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(new JLabel(), BorderLayout.NORTH); // spacer
        center.add(valueLabel, BorderLayout.CENTER);
        center.add(labelLabel, BorderLayout.SOUTH);

        // Accent dot
        JPanel accentDot = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillOval(8, 8, 8, 8);
                g2.dispose();
            }
        };
        accentDot.setPreferredSize(new Dimension(24, 24));
        accentDot.setOpaque(false);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(accentDot, BorderLayout.WEST);
        top.add(new JLabel(), BorderLayout.CENTER);

        card.add(top, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);

        // We need to return the value label for updates
        // This is a simplified approach - in real implementation, we'd keep references
        return new JLabel(value);
    }

    private JPanel createVulnChartCard() {
        CTCard card = new CTCard("Vulnerabilidades por Severidade");
        card.setLayout(new BoxLayout(card.getContentPanel(), BoxLayout.Y_AXIS));

        // Placeholder for chart - in real implementation, use a chart library
        JLabel placeholder = new JLabel("Gráfico de barras horizontais", SwingConstants.CENTER);
        placeholder.setFont(com.cybertrace.ui.theme.CTTypography.body());
        placeholder.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        placeholder.setAlignmentX(Component.CENTER_ALIGNMENT);
        placeholder.setBorder(javax.swing.BorderFactory.createEmptyBorder(50, 0, 50, 0));

        card.addContent(placeholder);
        return card;
    }

    private JPanel createActivityCard() {
        CTCard card = new CTCard("Atividade Recente");
        card.setLayout(new BorderLayout());

        String[] columns = {"Hora", "Fornecedor", "Operação", "Status"};
        activityModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        activityTable = new CTTable(activityModel);
        activityTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        activityTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        activityTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        activityTable.getColumnModel().getColumn(3).setPreferredWidth(100);

        JScrollPane scrollPane = new JScrollPane(activityTable);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(com.cybertrace.ui.theme.CTColors.BG_CARD);

        // Empty state
        if (activityModel.getRowCount() == 0) {
            activityModel.addRow(new Object[]{"—", "Nenhuma atividade", "", ""});
        }

        add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel createProvidersRow() {
        CTCard card = new CTCard("Estado dos Fornecedores");
        card.setLayout(new GridLayout(1, 3, CTSpacing.SPACE_4, 0));

        // These would be populated from actual provider status
        card.addContent(createProviderCard("VulnRadar", "Conectado", "23/25 scans", true));
        card.addContent(createProviderCard("Shodan", "Conectado", "87/100 queries", true));
        card.addContent(createProviderCard("Guardr", "Não configurado", "—", false));

        return card;
    }

    private JPanel createProviderCard(String name, String status, String detail, boolean connected) {
        CTCard card = new CTCard();
        card.setLayout(new BoxLayout(card.getContentPanel(), BoxLayout.Y_AXIS));

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(com.cybertrace.ui.theme.CTTypography.headingMd());
        nameLabel.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        CTBadge statusBadge = connected ? CTBadge.success(status) : CTBadge.neutral(status);
        JLabel detailLabel = new JLabel(detail);
        detailLabel.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        detailLabel.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_MUTED);
        detailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        statusRow.setOpaque(false);
        statusRow.add(statusBadge);

        card.addContent(nameLabel);
        card.addContent(Box.createVerticalStrut(4));
        card.addContent(statusRow);
        card.addContent(Box.createVerticalStrut(8));
        card.addContent(detailLabel);

        return card;
    }

    public void load() {
        // Called when dashboard is shown - load real data from use cases
        // This would be called by NavigationController
    }

    public void updateStats(int projects, int assets, int scans, int critical, int high, int medium, int low) {
        // Update stat cards
    }
}