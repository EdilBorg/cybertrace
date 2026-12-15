package com.cybertrace.ui.view;

import com.cybertrace.application.usecase.*;
import com.cybertrace.core.domain.*;
import com.cybertrace.ui.component.*;
import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

public class VulnerabilitiesView extends JPanel implements Refreshable {
    private static final String ALL = "Todas";
    private final CTFilterBar filterBar;
    private final DefaultTableModel model;
    private final CTTable table;
    private final CTTableContainer container;
    private final JLabel countLabel;
    private final List<VulnerabilityRow> rows = new ArrayList<>();

    private FindingUseCases findingUC;
    private AssetUseCases assetUC;
    private ProjectUseCases projectUC;
    private Consumer<String> navigator = section -> {};

    public VulnerabilitiesView() {
        setLayout(new BorderLayout(0, CTSpacing.SPACE_4));
        setBackground(CTColors.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6));

        filterBar = new CTFilterBar("Pesquisar por título, ativo ou CWE");
        JComboBox<String> severity = filterBar.addFilter("Severidade", ALL, "Crítica", "Alta", "Média", "Baixa", "Info");
        JComboBox<String> status = filterBar.addFilter("Estado", ALL, "Novo", "Em investigação", "Confirmado",
            "Falso positivo", "Corrigido", "Regressão");
        JComboBox<String> confidence = filterBar.addFilter("Confiança", ALL, "Alta", "Média", "Baixa", "Falso positivo");

        CTButton export = new CTButton("Exportar", CTButton.Variant.SECONDARY);
        export.setIcon(CTIcon.load("upload", 16, CTColors.TEXT_SECONDARY));
        export.addActionListener(e -> exportCsv());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, CTSpacing.SPACE_2, 0));
        actions.setOpaque(false);
        actions.add(export);
        filterBar.add(actions, "right");

        model = new DefaultTableModel(new String[]{"Severidade", "Título", "Ativo", "Origem", "Confiança",
            "1ª Deteção", "Estado", "Ações"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new CTTable(model);
        table.configureColumns(90, 310, 170, 110, 85, 110, 125, 80);
        table.setColumnRenderer(0, new CTTable.BadgeCellRenderer());
        table.setColumnRenderer(6, new CTTable.BadgeCellRenderer());
        table.setColumnRenderer(7, new CTTable.ActionCellRenderer());
        table.getTableHeader().setReorderingAllowed(false);
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.rowAtPoint(e.getPoint());
                    if (row >= 0) openDetails(row);
                }
            }
        });

        container = new CTTableContainer(table);
        container.setEmptyState(new CTEmptyState("bug", "Sem vulnerabilidades",
            "Os findings aparecerão aqui após uma análise com resultados."));
        container.setLoadingState(new CTLoadingState(6));
        container.setErrorState(new CTErrorState("Não foi possível carregar as vulnerabilidades",
            "Verifique a base de dados local e tente novamente.", this::refresh));

        countLabel = Ui.muted("0 findings");

        JPanel header = new JPanel(new BorderLayout(0, CTSpacing.SPACE_2));
        header.setOpaque(false);
        header.add(filterBar, BorderLayout.NORTH);
        JPanel headerBottom = new JPanel(new BorderLayout());
        headerBottom.setOpaque(false);
        headerBottom.add(countLabel, BorderLayout.WEST);
        header.add(headerBottom, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(header, BorderLayout.NORTH);
        body.add(container, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        DocumentListener listener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilters(); }
        };
        filterBar.getSearchField().getTextField().getDocument().addDocumentListener(listener);
        severity.addActionListener(e -> applyFilters());
        status.addActionListener(e -> applyFilters());
        confidence.addActionListener(e -> applyFilters());
        refresh();
    }

    public void bind(FindingUseCases findingUC, AssetUseCases assetUC, ProjectUseCases projectUC) {
        this.findingUC = findingUC;
        this.assetUC = assetUC;
        this.projectUC = projectUC;
        refresh();
    }

    public void setNavigator(Consumer<String> navigator) {
        this.navigator = navigator == null ? section -> {} : navigator;
    }

    @Override
    public void refresh() {
        rows.clear();
        if (findingUC != null && assetUC != null && projectUC != null) {
            try {
                for (Project project : projectUC.list()) {
                    for (Asset asset : assetUC.listAssets(project.id())) {
                        for (Finding finding : findingUC.getFindingsByAsset(asset.id())) {
                            rows.add(new VulnerabilityRow(finding, asset));
                        }
                    }
                }
            } catch (RuntimeException ex) {
                rows.clear();
                container.showError();
            }
        }
        applyFilters();
    }

    private void applyFilters() {
        String query = filterBar.getSearchField().getText().toLowerCase(Locale.ROOT);
        String severity = String.valueOf(filterBar.getFilter("Severidade").getSelectedItem());
        String status = String.valueOf(filterBar.getFilter("Estado").getSelectedItem());
        String confidence = String.valueOf(filterBar.getFilter("Confiança").getSelectedItem());
        List<VulnerabilityRow> filtered = rows.stream()
            .filter(row -> query.isBlank()
                || row.finding.title().toLowerCase(Locale.ROOT).contains(query)
                || row.asset.value().toLowerCase(Locale.ROOT).contains(query)
                || (row.finding.cweId() != null && row.finding.cweId().toLowerCase(Locale.ROOT).contains(query)))
            .filter(row -> ALL.equals(severity) || severityLabel(row.finding.severity()).equals(severity))
            .filter(row -> ALL.equals(status) || statusLabel(row.finding.status()).equals(status))
            .filter(row -> ALL.equals(confidence) || confidenceLabel(row.finding.confidence()).equals(confidence))
            .sorted(Comparator.comparingInt(row -> severityOrder(row.finding.severity())))
            .toList();
        model.setRowCount(0);
        for (VulnerabilityRow row : filtered) {
            model.addRow(new Object[]{severityLabel(row.finding.severity()), row.finding.title(),
                row.asset.displayName() == null || row.asset.displayName().isBlank()
                    ? row.asset.value() : row.asset.displayName(),
                row.finding.providerFindingId() == null ? "—" : "Externo",
                confidenceLabel(row.finding.confidence()),
                Ui.DATE_TIME.format(java.time.Instant.ofEpochMilli(row.finding.firstSeen())),
                statusLabel(row.finding.status()), ""});
        }
        filterBar.setCount(filtered.size(), "finding", "findings");
        countLabel.setText(filtered.size() + (filtered.size() == 1 ? " finding" : " findings"));
        if (filtered.isEmpty()) container.showEmpty();
        else container.showTable();
    }

    private void openDetails(int modelRow) {
        if (modelRow < 0 || modelRow >= model.getRowCount()) return;
        String title = String.valueOf(model.getValueAt(modelRow, 1));
        VulnerabilityRow row = rows.stream().filter(r -> r.finding.title().equals(title)).findFirst().orElse(null);
        if (row == null) return;
        Finding finding = row.finding;
        CTModal modal = new CTModal(SwingUtilities.getWindowAncestor(this) instanceof Frame frame ? frame : null,
            "Detalhe da vulnerabilidade", true);
        modal.setDialogSize(720, 640);
        JPanel body = Ui.column();
        body.add(Ui.label(finding.title(), CTTypography.headingLg(), CTColors.TEXT_PRIMARY));
        body.add(Box.createVerticalStrut(CTSpacing.SPACE_2));
        JPanel meta = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
        meta.setOpaque(false);
        meta.add(new CTBadge(severityLabel(finding.severity()), severityVariant(finding.severity())));
        meta.add(new CTBadge(statusLabel(finding.status()), CTBadge.Variant.NEUTRAL));
        if (finding.cweId() != null) meta.add(new CTBadge(finding.cweId(), CTBadge.Variant.INFO));
        body.add(meta);
        body.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        body.add(detail("Ativo", row.asset.value()));
        body.add(detail("Descrição", finding.description() == null ? "Sem descrição disponível." : finding.description()));
        body.add(detail("Categoria", finding.category() == null ? "—" : finding.category()));
        body.add(detail("CVSS", finding.cvssVector() == null ? "—" : finding.cvssVector()));
        body.add(detail("Confiança", confidenceLabel(finding.confidence())));
        body.add(detail("Primeira deteção", Ui.DATE_TIME.format(java.time.Instant.ofEpochMilli(finding.firstSeen()))));
        body.add(detail("Última deteção", Ui.DATE_TIME.format(java.time.Instant.ofEpochMilli(finding.lastSeen()))));
        body.add(detail("ID do fornecedor", finding.providerFindingId() == null ? "—" : finding.providerFindingId()));
        body.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        JLabel evidenceTitle = Ui.label("Evidência", CTTypography.headingSm(), CTColors.TEXT_PRIMARY);
        body.add(evidenceTitle);
        body.add(Box.createVerticalStrut(CTSpacing.SPACE_1));
        body.add(Ui.muted("O fornecedor não devolveu evidência estruturada para este finding."));

        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Novo", "Em investigação",
            "Confirmado", "Falso positivo", "Corrigido", "Regressão"});
        statusCombo.setSelectedItem(statusLabel(finding.status()));
        statusCombo.setFont(CTTypography.body());
        statusCombo.setBackground(CTColors.BG_CARD);
        statusCombo.setForeground(CTColors.TEXT_PRIMARY);

        CTButton close = new CTButton("Fechar", CTButton.Variant.SECONDARY);
        close.addActionListener(e -> modal.dispose());
        CTButton viewSite = new CTButton("Ver website", CTButton.Variant.GHOST);
        viewSite.addActionListener(e -> { modal.dispose(); navigator.accept("sites"); });
        CTButton save = new CTButton("Guardar estado", CTButton.Variant.PRIMARY);
        save.addActionListener(e -> {
            try {
                findingUC.updateFindingStatus(finding.id(), statusFromLabel(String.valueOf(statusCombo.getSelectedItem())));
                modal.dispose();
                refresh();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(modal, "Não foi possível atualizar o estado.",
                    "CyberTrace", JOptionPane.ERROR_MESSAGE);
            }
        });
        modal.addFooterAction(viewSite);
        modal.addFooterAction(close);
        modal.addFooterAction(save);
        modal.setContent(body);
        modal.setVisible(true);
    }

    private JPanel detail(String label, String value) {
        JPanel panel = new JPanel(new BorderLayout(CTSpacing.SPACE_4, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_2, 0, CTSpacing.SPACE_2, 0));
        JLabel key = Ui.label(label, CTTypography.label(), CTColors.TEXT_SECONDARY);
        key.setPreferredSize(new Dimension(130, 20));
        JLabel val = Ui.label(value, CTTypography.body(), CTColors.TEXT_PRIMARY);
        panel.add(key, BorderLayout.WEST);
        panel.add(val, BorderLayout.CENTER);
        return panel;
    }

    private void exportCsv() {
        if (model.getRowCount() == 0) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("cybertrace-vulnerabilidades.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        StringBuilder csv = new StringBuilder("severidade,titulo,ativo,confianca,primeira_deteccao,estado\n");
        for (int i = 0; i < model.getRowCount(); i++) {
            for (int j = 0; j < 7; j++) {
                if (j > 0) csv.append(',');
                csv.append('"').append(String.valueOf(model.getValueAt(i, j)).replace("\"", "\"\"")).append('"');
            }
            csv.append('\n');
        }
        try {
            Files.writeString(chooser.getSelectedFile().toPath(), csv.toString(), StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this, "Exportação concluída.", "CyberTrace", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível exportar.", "CyberTrace", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static int severityOrder(Finding.Severity severity) {
        return switch (severity) {
            case CRITICAL -> 0;
            case HIGH -> 1;
            case MEDIUM -> 2;
            case LOW -> 3;
            case INFO -> 4;
        };
    }

    private static CTBadge.Variant severityVariant(Finding.Severity severity) {
        return switch (severity) {
            case CRITICAL -> CTBadge.Variant.CRITICAL;
            case HIGH -> CTBadge.Variant.HIGH;
            case MEDIUM -> CTBadge.Variant.MEDIUM;
            case LOW -> CTBadge.Variant.LOW;
            case INFO -> CTBadge.Variant.INFO;
        };
    }

    private static String severityLabel(Finding.Severity severity) {
        return switch (severity) {
            case CRITICAL -> "Crítica";
            case HIGH -> "Alta";
            case MEDIUM -> "Média";
            case LOW -> "Baixa";
            case INFO -> "Info";
        };
    }

    private static String confidenceLabel(Finding.Confidence confidence) {
        return switch (confidence) {
            case HIGH -> "Alta";
            case MEDIUM -> "Média";
            case LOW -> "Baixa";
            case FALSE_POSITIVE -> "Falso positivo";
        };
    }

    private static String statusLabel(Finding.FindingStatus status) {
        return switch (status) {
            case NEW -> "Novo";
            case INVESTIGATING -> "Em investigação";
            case CONFIRMED -> "Confirmado";
            case FALSE_POSITIVE -> "Falso positivo";
            case FIXED -> "Corrigido";
            case REGRESSED -> "Regressão";
        };
    }

    private static Finding.FindingStatus statusFromLabel(String label) {
        return switch (label) {
            case "Novo" -> Finding.FindingStatus.NEW;
            case "Em investigação" -> Finding.FindingStatus.INVESTIGATING;
            case "Confirmado" -> Finding.FindingStatus.CONFIRMED;
            case "Falso positivo" -> Finding.FindingStatus.FALSE_POSITIVE;
            case "Corrigido" -> Finding.FindingStatus.FIXED;
            case "Regressão" -> Finding.FindingStatus.REGRESSED;
            default -> Finding.FindingStatus.NEW;
        };
    }

    private record VulnerabilityRow(Finding finding, Asset asset) {}
}
