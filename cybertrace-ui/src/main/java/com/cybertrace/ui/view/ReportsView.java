package com.cybertrace.ui.view;

import com.cybertrace.ui.component.*;
import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ReportsView extends JPanel {
    private final JTable reportsTable;
    private final DefaultTableModel tableModel;
    private final CTButton generateButton;
    private final CardLayout wizardLayout;
    private final JPanel wizardPanel;
    private int currentStep = 0;

    public ReportsView() {
        setLayout(new BorderLayout());
        setBackground(com.cybertrace.ui.theme.CTColors.BG_PRIMARY);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6));

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        generateButton = new CTButton("+ Gerar Relatório", CTButton.Variant.PRIMARY);
        generateButton.addActionListener(e -> startWizard());

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(generateButton, BorderLayout.LEFT);

        add(toolbar, BorderLayout.NORTH);

        // Wizard (initially hidden)
        wizardPanel = new JPanel(new CardLayout());
        wizardLayout = (CardLayout) wizardPanel.getLayout();

        // Step 1: Scope
        wizardPanel.add(createScopeStep(), "scope");

        // Step 2: Format
        wizardPanel.add(createFormatStep(), "format");

        // Step 3: Options
        wizardPanel.add(createOptionsStep(), "options");

        // Step 4: Result
        wizardPanel.add(createResultStep(), "result");

        // Reports list table
        String[] columns = {"Nome", "Formato", "Gerado em", "Tamanho", "Ações"};
        DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Nome", "Formato", "Gerado em", "Tamanho", "Ações"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable table = new CTTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(250);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        // Empty state
        if (tableModel.getRowCount() == 0) {
            tableModel.addRow(new Object[]{"Nenhum relatório gerado", "", "", "", ""});
        }

        JTable table = new CTTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(250);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        JScrollPane scrollPane = new JScrollPane(new JTable(tableModel));
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(com.cybertrace.ui.theme.CTColors.BG_PRIMARY);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Main content with wizard overlay
        JPanel mainContent = new JPanel(new CardLayout());
        mainContent.add(scrollPane, "list");
        mainContent.add(wizardPanel, "wizard");

        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);
        container.add(mainContent, BorderLayout.CENTER);

        add(container, BorderLayout.CENTER);

        // Initially show list
        ((CardLayout) mainContent.getLayout()).show(mainContent, "list");
    }

    private void startWizard() {
        currentStep = 0;
        ((CardLayout) mainContent.getLayout()).show(mainContent, "wizard");
        wizardLayout.show(wizardPanel, "scope");
    }

    private JPanel createScopeStep() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Passo 1 de 4: Escopo");
        title.setFont(com.cybertrace.ui.theme.CTTypography.headingLg());
        title.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        panel.add(title);

        // ... scope selection UI
        panel.add(Box.createVerticalGlue());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        CTButton next = new CTButton("Próximo", CTButton.Variant.PRIMARY);
        next.addActionListener(e -> { currentStep = 1; wizardLayout.show(wizardPanel, "format"); });
        CTButton cancel = new CTButton("Cancelar", CTButton.Variant.SECONDARY);
        cancel.addActionListener(e -> { ((CardLayout) getComponent(0).getLayout()).show(getComponent(0), "list"); });
        buttons.add(cancel);
        buttons.add(next);
        panel.add(buttons);

        return panel;
    }

    private JPanel createFormatStep() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Passo 2 de 4: Formato");
        title.setFont(com.cybertrace.ui.theme.CTTypography.headingLg());
        title.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        panel.add(title);

        // Format cards
        JPanel formats = new JPanel(new GridLayout(1, 4, 16, 0));
        formats.setOpaque(false);
        formats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

        formats.add(createFormatCard("PDF", "📄", "Relatório pronto para impressão/arquivo", true));
        formats.add(createFormatCard("HTML", "🌐", "Visualização offline no browser", false));
        formats.add(createFormatCard("JSON", "{}", "Dados estruturados para automação", false));
        formats.add(createFormatCard("SARIF", "🔍", "GitHub Security Tab", false));

        panel.add(formats);
        panel.add(Box.createVerticalGlue());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        CTButton back = new CTButton("Voltar", CTButton.Variant.SECONDARY);
        back.addActionListener(e -> { wizardLayout.show(wizardPanel, "scope"); });
        CTButton next = new CTButton("Próximo", CTButton.Variant.PRIMARY);
        next.addActionListener(e -> { wizardLayout.show(wizardPanel, "options"); });
        buttons.add(back);
        buttons.add(next);
        panel.add(buttons);

        return panel;
    }

    private CTCard createFormatCard(String name, String icon, String desc, boolean selected) {
        CTCard card = new CTCard();
        card.setLayout(new BorderLayout());
        card.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(selected ? com.cybertrace.ui.theme.CTColors.ACCENT_RED : com.cybertrace.ui.theme.CTColors.BORDER_SUBTLE, selected ? 2 : 1),
            javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(iconLabel.getFont().deriveFont(48f));
        card.add(iconLabel, BorderLayout.NORTH);

        JLabel nameLabel = new JLabel(name, SwingConstants.CENTER);
        nameLabel.setFont(com.cybertrace.ui.theme.CTTypography.headingMd());
        nameLabel.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        card.add(nameLabel, BorderLayout.CENTER);

        JLabel descLabel = new JLabel(desc, SwingConstants.CENTER);
        descLabel.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        descLabel.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        card.add(descLabel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createOptionsStep() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Passo 3 de 4: Opções");
        title.setFont(com.cybertrace.ui.theme.CTTypography.headingLg());
        title.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        panel.add(title);

        // Options checkboxes
        JCheckBox execSummary = new JCheckBox("Sumário executivo");
        execSummary.setSelected(true);
        execSummary.setOpaque(false);
        execSummary.setFont(com.cybertrace.ui.theme.CTTypography.body());

        JCheckBox stats = new JCheckBox("Estatísticas gerais");
        stats.setSelected(true);
        stats.setOpaque(false);
        stats.setFont(com.cybertrace.ui.theme.CTTypography.body());

        JCheckBox detailed = new JCheckBox("Vulnerabilidades detalhadas");
        detailed.setSelected(true);
        detailed.setOpaque(false);
        detailed.setFont(com.cybertrace.ui.theme.CTTypography.body());

        JCheckBox evidence = new JCheckBox("Evidências técnicas");
        evidence.setSelected(true);
        evidence.setOpaque(false);
        evidence.setFont(com.cybertrace.ui.theme.CTTypography.body());

        JCheckBox remediation = new JCheckBox("Recomendações de remediação");
        remediation.setSelected(true);
        remediation.setOpaque(false);
        remediation.setFont(com.cybertrace.ui.theme.CTTypography.body());

        JCheckBox refs = new JCheckBox("Referências (CWE, OWASP, RFC)");
        refs.setSelected(true);
        refs.setOpaque(false);
        refs.setFont(com.cybertrace.ui.theme.CTTypography.body());

        JCheckBox compliance = new JCheckBox("Mapeamento compliance (PCI DSS, ISO 27001, OWASP Top 10)");
        compliance.setSelected(false);
        compliance.setOpaque(false);
        compliance.setFont(com.cybertrace.ui.theme.CTTypography.body());

        JPanel options = new JPanel();
        options.setLayout(new BoxLayout(options, BoxLayout.Y_AXIS));
        options.setOpaque(false);
        options.add(execSummary);
        options.add(stats);
        options.add(detailed);
        options.add(evidence);
        options.add(remediation);
        options.add(refs);
        options.add(compliance);

        panel.add(options);
        panel.add(Box.createVerticalGlue());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        CTButton back = new CTButton("Voltar", CTButton.Variant.SECONDARY);
        back.addActionListener(e -> { wizardLayout.show(wizardPanel, "format"); });
        CTButton generate = new CTButton("Gerar", CTButton.Variant.PRIMARY);
        generate.addActionListener(e -> { wizardLayout.show(wizardPanel, "result"); });
        buttons.add(back);
        buttons.add(generate);
        panel.add(buttons);

        return panel;
    }

    private JPanel createResultStep() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Passo 4 de 4: Concluído");
        title.setFont(com.cybertrace.ui.theme.CTTypography.headingLg());
        title.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        panel.add(title);

        JLabel success = new JLabel("✓ Relatório gerado com sucesso");
        success.setFont(com.cybertrace.ui.theme.CTTypography.body());
        success.setForeground(com.cybertrace.ui.theme.CTColors.STATUS_SUCCESS);
        panel.add(success);

        // Download links would be here
        panel.add(Box.createVerticalGlue());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        CTButton newReport = new CTButton("Novo Relatório", CTButton.Variant.PRIMARY);
        newReport.addActionListener(e -> { wizardLayout.show(wizardPanel, "scope"); currentStep = 0; });
        CTButton close = new CTButton("Fechar", CTButton.Variant.SECONDARY);
        close.addActionListener(e -> { ((CardLayout) getComponent(0).getLayout()).show(getComponent(0), "list"); });
        buttons.add(newReport);
        buttons.add(close);
        panel.add(buttons);

        return panel;
    }
}