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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ReportsView extends JPanel implements Refreshable {
    private static final String ALL = "Todos";
    private final CTFilterBar filterBar;
    private final DefaultTableModel model;
    private final CTTable table;
    private final CTTableContainer container;
    private final JLabel countLabel;
    private final List<Report> rows = new ArrayList<>();

    private ReportUseCases reportUC;
    private ProjectUseCases projectUC;
    private AssetUseCases assetUC;

    public ReportsView() {
        setLayout(new BorderLayout(0, CTSpacing.SPACE_4));
        setBackground(CTColors.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6));

        filterBar = new CTFilterBar("Pesquisar por nome do relatório");
        JComboBox<String> format = filterBar.addFilter("Formato", ALL, "PDF", "HTML", "JSON", "SARIF");
        JComboBox<String> period = filterBar.addFilter("Período", "Tudo", "24 horas", "7 dias", "30 dias");

        CTButton generate = new CTButton("Gerar Relatório", CTButton.Variant.PRIMARY);
        generate.setIcon(CTIcon.load("file-text", 16, Color.WHITE));
        generate.addActionListener(e -> openWizard());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, CTSpacing.SPACE_2, 0));
        actions.setOpaque(false);
        actions.add(generate);
        filterBar.add(actions, "right");

        model = new DefaultTableModel(new String[]{"Nome", "Formato", "Tamanho", "Gerado", "Autor", "Ações"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new CTTable(model);
        table.configureColumns(320, 80, 90, 140, 120, 80);
        table.setColumnRenderer(1, new CTTable.BadgeCellRenderer());
        table.setColumnRenderer(5, new CTTable.ActionCellRenderer());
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
        CTEmptyState empty = new CTEmptyState("file-text", "Sem relatórios gerados",
            "Crie um relatório a partir dos findings reais dos websites analisados.");
        CTButton emptyGenerate = new CTButton("Gerar Relatório", CTButton.Variant.SECONDARY);
        emptyGenerate.addActionListener(e -> openWizard());
        empty.addAction(emptyGenerate);
        container.setEmptyState(empty);
        container.setLoadingState(new CTLoadingState(5));
        container.setErrorState(new CTErrorState("Não foi possível carregar os relatórios",
            "Verifique os ficheiros e a base de dados local.", this::refresh));

        countLabel = Ui.muted("0 relatórios");
        JPanel header = new JPanel(new BorderLayout(0, CTSpacing.SPACE_2));
        header.setOpaque(false);
        header.add(filterBar, BorderLayout.NORTH);
        header.add(countLabel, BorderLayout.SOUTH);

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
        format.addActionListener(e -> applyFilters());
        period.addActionListener(e -> applyFilters());
        refresh();
    }

    public void bind(ReportUseCases reportUC, ProjectUseCases projectUC, AssetUseCases assetUC) {
        this.reportUC = reportUC;
        this.projectUC = projectUC;
        this.assetUC = assetUC;
        refresh();
    }

    @Override
    public void refresh() {
        rows.clear();
        if (reportUC != null) {
            try {
                rows.addAll(reportUC.listReports());
            } catch (RuntimeException ex) {
                rows.clear();
                container.showError();
            }
        }
        applyFilters();
    }

    private void applyFilters() {
        String query = filterBar.getSearchField().getText().toLowerCase(Locale.ROOT);
        String format = String.valueOf(filterBar.getFilter("Formato").getSelectedItem());
        String period = String.valueOf(filterBar.getFilter("Período").getSelectedItem());
        long from = periodStart(period);
        List<Report> filtered = rows.stream()
            .filter(report -> query.isBlank() || report.name().toLowerCase(Locale.ROOT).contains(query))
            .filter(report -> ALL.equals(format) || report.format().name().equals(format))
            .filter(report -> report.generatedAt() >= from)
            .sorted(Comparator.comparingLong(Report::generatedAt).reversed())
            .toList();
        model.setRowCount(0);
        for (Report report : filtered) {
            model.addRow(new Object[]{report.name(), report.format().name(),
                report.fileSize() == null ? "—" : Ui.bytes(report.fileSize()),
                Ui.DATE_TIME.format(java.time.Instant.ofEpochMilli(report.generatedAt())),
                report.generatedBy() == null ? "—" : report.generatedBy(), ""});
        }
        filterBar.setCount(filtered.size(), "relatório", "relatórios");
        countLabel.setText(filtered.size() + (filtered.size() == 1 ? " relatório" : " relatórios"));
        if (filtered.isEmpty()) container.showEmpty();
        else container.showTable();
    }

    private void openDetails(int modelRow) {
        if (modelRow < 0 || modelRow >= model.getRowCount()) return;
        String name = String.valueOf(model.getValueAt(modelRow, 0));
        Report report = rows.stream().filter(r -> r.name().equals(name)).findFirst().orElse(null);
        if (report == null) return;
        Path path = report.filePath() == null ? null : Path.of(report.filePath());
        boolean exists = path != null && Files.exists(path);
        CTModal modal = new CTModal(SwingUtilities.getWindowAncestor(this) instanceof Frame frame ? frame : null,
            "Detalhe do relatório", true);
        modal.setDialogSize(660, 480);
        JPanel body = Ui.column();
        body.add(Ui.label(report.name(), CTTypography.headingLg(), CTColors.TEXT_PRIMARY));
        body.add(Box.createVerticalStrut(CTSpacing.SPACE_2));
        body.add(new CTBadge(report.format().name(), CTBadge.Variant.INFO));
        body.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        body.add(detail("Formato", report.format().name()));
        body.add(detail("Tamanho", report.fileSize() == null ? "—" : Ui.bytes(report.fileSize())));
        body.add(detail("Gerado em", Ui.DATE_TIME.format(java.time.Instant.ofEpochMilli(report.generatedAt()))));
        body.add(detail("Gerado por", report.generatedBy() == null ? "—" : report.generatedBy()));
        body.add(detail("Ficheiro", report.filePath() == null ? "—" : report.filePath()));
        if (!exists) {
            body.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
            JLabel warning = Ui.label("Ficheiro não encontrado no sistema.", CTTypography.bodySm(), CTColors.STATUS_MEDIUM);
            body.add(warning);
        }
        CTButton close = new CTButton("Fechar", CTButton.Variant.SECONDARY);
        close.addActionListener(e -> modal.dispose());
        CTButton open = new CTButton("Abrir ficheiro", CTButton.Variant.PRIMARY);
        open.setEnabled(exists);
        open.setToolTipText(exists ? null : "O ficheiro já não existe no caminho registado.");
        open.addActionListener(e -> openFile(path));
        CTButton delete = new CTButton("Eliminar", CTButton.Variant.DANGER_INLINE);
        delete.addActionListener(e -> {
            int answer = JOptionPane.showConfirmDialog(modal,
                "Eliminar o registo deste relatório? O ficheiro no disco não será apagado.",
                "Eliminar relatório", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer == JOptionPane.YES_OPTION) {
                reportUC.deleteReport(report.id());
                modal.dispose();
                refresh();
            }
        });
        modal.addFooterAction(delete);
        modal.addFooterAction(close);
        modal.addFooterAction(open);
        modal.setContent(body);
        modal.setVisible(true);
    }

    private void openFile(Path path) {
        if (!Desktop.isDesktopSupported()) {
            JOptionPane.showMessageDialog(this, "Não foi possível abrir o ficheiro neste ambiente.",
                "CyberTrace", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            Desktop.getDesktop().open(path.toFile());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível abrir o ficheiro.",
                "CyberTrace", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openWizard() {
        if (reportUC == null) return;
        CTModal modal = new CTModal(SwingUtilities.getWindowAncestor(this) instanceof Frame frame ? frame : null,
            "Gerar relatório", true);
        modal.setDialogSize(820, 700);
        Wizard wizard = new Wizard(modal);
        wizard.show();
    }

    private JPanel detail(String label, String value) {
        JPanel panel = new JPanel(new BorderLayout(CTSpacing.SPACE_4, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_1, 0, CTSpacing.SPACE_1, 0));
        JLabel key = Ui.label(label, CTTypography.label(), CTColors.TEXT_SECONDARY);
        key.setPreferredSize(new Dimension(130, 20));
        JLabel val = Ui.label(value == null ? "—" : value, CTTypography.body(), CTColors.TEXT_PRIMARY);
        panel.add(key, BorderLayout.WEST);
        panel.add(val, BorderLayout.CENTER);
        return panel;
    }

    private static long periodStart(String period) {
        long now = System.currentTimeMillis();
        return switch (period) {
            case "24 horas" -> now - 24L * 60 * 60 * 1000;
            case "7 dias" -> now - 7L * 24 * 60 * 60 * 1000;
            case "30 dias" -> now - 30L * 24 * 60 * 60 * 1000;
            default -> 0;
        };
    }

    private static JCheckBox check(String text, boolean selected) {
        JCheckBox box = new JCheckBox(text);
        box.setFont(CTTypography.body());
        box.setForeground(CTColors.TEXT_PRIMARY);
        box.setOpaque(false);
        box.setSelected(selected);
        return box;
    }

    private class Wizard {
        private final CTModal modal;
        private final CardLayout cards = new CardLayout();
        private final JPanel steps = new JPanel(cards);
        private final CTStepper stepper = new CTStepper("Modelo", "Âmbito", "Opções", "Gerar");
        private final JLabel titleSummary = Ui.label("—", CTTypography.bodySm(), CTColors.TEXT_PRIMARY);
        private final JLabel scopeSummary = Ui.label("—", CTTypography.bodySm(), CTColors.TEXT_PRIMARY);
        private final JLabel formatSummary = Ui.label("—", CTTypography.bodySm(), CTColors.TEXT_PRIMARY);
        private final JLabel progress = Ui.muted("Pronto para gerar.");
        private final CTButton back = new CTButton("Voltar", CTButton.Variant.SECONDARY);
        private final CTButton next = new CTButton("Continuar", CTButton.Variant.PRIMARY);
        private final List<JCheckBox> projectChecks = new ArrayList<>();
        private final List<JCheckBox> assetChecks = new ArrayList<>();
        private CTTextField reportTitle;
        private CTTextField author;
        private CTTextField organization;
        private JCheckBox executive;
        private JCheckBox statistics;
        private JCheckBox detailed;
        private JCheckBox evidence;
        private JCheckBox remediation;
        private JCheckBox references;
        private JCheckBox compliance;
        private JCheckBox toc;
        private JCheckBox pageNumbers;
        private JCheckBox headerFooter;
        private Report.ReportFormat format = Report.ReportFormat.PDF;
        private int step;
        private boolean generating;

        Wizard(CTModal modal) {
            this.modal = modal;
            JPanel content = new JPanel(new BorderLayout(0, CTSpacing.SPACE_3));
            content.setOpaque(false);
            content.add(stepper, BorderLayout.NORTH);
            content.add(steps, BorderLayout.CENTER);
            JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, CTSpacing.SPACE_2, 0));
            footer.setOpaque(false);
            footer.add(back);
            footer.add(next);
            content.add(footer, BorderLayout.SOUTH);
            modal.setContent(content);

            steps.add(formatStep(), "0");
            steps.add(scopeStep(), "1");
            steps.add(optionsStep(), "2");
            steps.add(generateStep(), "3");

            back.setEnabled(false);
            back.addActionListener(e -> setStep(step - 1));
            next.addActionListener(e -> {
                if (step < 3) setStep(step + 1);
                else generate();
            });
            setStep(0);
        }

        void show() {
            modal.setVisible(true);
        }

        private JPanel formatStep() {
            JPanel content = Ui.column();
            content.add(Ui.label("Formato do relatório", CTTypography.headingSm(), CTColors.TEXT_PRIMARY));
            content.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
            JPanel grid = new JPanel(new GridLayout(2, 2, CTSpacing.SPACE_3, CTSpacing.SPACE_3));
            grid.setOpaque(false);
            ButtonGroup group = new ButtonGroup();
            grid.add(formatCard("PDF", "Documento final para arquivo", Report.ReportFormat.PDF, group, true));
            grid.add(formatCard("HTML", "Relatório navegável", Report.ReportFormat.HTML, group, false));
            grid.add(formatCard("JSON", "Dados estruturados", Report.ReportFormat.JSON, group, false));
            grid.add(formatCard("SARIF", "Integração com ferramentas", Report.ReportFormat.SARIF, group, false));
            content.add(grid);
            content.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
            content.add(Ui.muted("Markdown ainda não é suportado pelo gerador atual."));
            content.add(Box.createVerticalGlue());
            return wrap(content);
        }

        private JComponent formatCard(String title, String description, Report.ReportFormat value,
                                   ButtonGroup group, boolean selected) {
            JToggleButton button = new JToggleButton();
            button.setLayout(new BorderLayout(0, CTSpacing.SPACE_1));
            button.setBackground(CTColors.BG_CARD);
            button.setForeground(CTColors.TEXT_PRIMARY);
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(selected ? CTColors.ACCENT_RED : CTColors.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(CTSpacing.SPACE_3, CTSpacing.SPACE_3, CTSpacing.SPACE_3, CTSpacing.SPACE_3)));
            button.setPreferredSize(new Dimension(220, 110));
            button.setSelected(selected);
            JLabel heading = Ui.label(title, CTTypography.headingMd(), CTColors.TEXT_PRIMARY);
            JLabel caption = Ui.muted(description);
            button.add(heading, BorderLayout.NORTH);
            button.add(caption, BorderLayout.CENTER);
            group.add(button);
            button.addActionListener(e -> {
                format = value;
                for (Component component : button.getParent().getComponents()) {
                    if (component instanceof JToggleButton toggle) {
                        toggle.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(toggle.isSelected() ? CTColors.ACCENT_RED : CTColors.BORDER_SUBTLE),
                            BorderFactory.createEmptyBorder(CTSpacing.SPACE_3, CTSpacing.SPACE_3, CTSpacing.SPACE_3, CTSpacing.SPACE_3)));
                    }
                }
                updateSummary();
            });
            return button;
        }

        private JPanel scopeStep() {
            JPanel content = Ui.column();
            content.add(Ui.label("Projetos e ativos", CTTypography.headingSm(), CTColors.TEXT_PRIMARY));
            content.add(Box.createVerticalStrut(CTSpacing.SPACE_1));
            content.add(Ui.muted("Selecione os projetos e ativos incluídos no relatório."));
            content.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
            JPanel projects = new JPanel(new GridLayout(0, 2, CTSpacing.SPACE_2, CTSpacing.SPACE_1));
            projects.setOpaque(false);
            for (Project project : projectUC.list()) {
                JCheckBox check = check(project.name(), true);
                projectChecks.add(check);
                projects.add(check);
                for (Asset asset : assetUC.listAssets(project.id())) {
                    JCheckBox assetCheck = check("  " + (asset.displayName() == null
                        || asset.displayName().isBlank() ? asset.value() : asset.displayName()), true);
                    assetCheck.setToolTipText(asset.value());
                    assetChecks.add(assetCheck);
                    projects.add(assetCheck);
                }
            }
            if (projectChecks.isEmpty()) {
                projects.add(Ui.muted("Sem projetos registados. Todos os findings serão considerados."));
            }
            content.add(projects);
            content.add(Box.createVerticalGlue());
            return wrap(content);
        }

        private JPanel optionsStep() {
            JPanel content = Ui.column();
            content.add(Ui.label("Identificação e opções", CTTypography.headingSm(), CTColors.TEXT_PRIMARY));
            content.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
            reportTitle = new CTTextField("Título");
            reportTitle.setPlaceholder("Relatório de segurança");
            author = new CTTextField("Autor");
            author.setPlaceholder("Nome do responsável");
            organization = new CTTextField("Organização");
            organization.setPlaceholder("Nome da organização");
            content.add(reportTitle);
            content.add(Box.createVerticalStrut(CTSpacing.SPACE_2));
            content.add(author);
            content.add(Box.createVerticalStrut(CTSpacing.SPACE_2));
            content.add(organization);
            content.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
            JLabel optionsTitle = Ui.label("Incluir no relatório", CTTypography.label(), CTColors.TEXT_SECONDARY);
            content.add(optionsTitle);
            content.add(Box.createVerticalStrut(CTSpacing.SPACE_1));
            JPanel options = new JPanel(new GridLayout(0, 2, CTSpacing.SPACE_2, CTSpacing.SPACE_1));
            options.setOpaque(false);
            executive = check("Resumo executivo", true);
            statistics = check("Estatísticas", true);
            detailed = check("Findings detalhados", true);
            evidence = check("Evidência", false);
            remediation = check("Remediação", false);
            references = check("Referências", false);
            compliance = check("Mapeamento de conformidade", false);
            toc = check("Índice", true);
            pageNumbers = check("Números de página", true);
            headerFooter = check("Cabeçalho e rodapé", true);
            for (JCheckBox box : List.of(executive, statistics, detailed, evidence, remediation,
                references, compliance, toc, pageNumbers, headerFooter)) {
                options.add(box);
            }
            content.add(options);
            content.add(Box.createVerticalGlue());
            return wrap(content);
        }

        private JPanel generateStep() {
            JPanel content = Ui.column();
            content.add(Ui.label("Confirmar geração", CTTypography.headingSm(), CTColors.TEXT_PRIMARY));
            content.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
            content.add(summary("Título", titleSummary));
            content.add(summary("Âmbito", scopeSummary));
            content.add(summary("Formato", formatSummary));
            content.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
            progress.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(progress);
            content.add(Box.createVerticalGlue());
            return wrap(content);
        }

        private JPanel summary(String label, JLabel value) {
            JPanel panel = new JPanel(new BorderLayout(CTSpacing.SPACE_3, 0));
            panel.setOpaque(false);
            panel.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_2, 0, CTSpacing.SPACE_2, 0));
            JLabel key = Ui.label(label, CTTypography.label(), CTColors.TEXT_SECONDARY);
            key.setPreferredSize(new Dimension(90, 20));
            panel.add(key, BorderLayout.WEST);
            panel.add(value, BorderLayout.CENTER);
            panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
            return panel;
        }

        private JPanel wrap(JPanel content) {
            return content;
        }

        private void setStep(int newStep) {
            step = Math.max(0, Math.min(3, newStep));
            cards.show(steps, String.valueOf(step));
            stepper.setCurrentStep(step);
            back.setEnabled(step > 0 && !generating);
            next.setText(step == 3 ? "Gerar relatório" : "Continuar");
            next.setEnabled(!generating);
            updateSummary();
        }

        private void updateSummary() {
            titleSummary.setText(reportTitle == null || reportTitle.getText().isBlank()
                ? "Relatório CyberTrace" : reportTitle.getText());
            scopeSummary.setText(projectChecks.isEmpty() ? "Todos os findings"
                : projectChecks.stream().filter(AbstractButton::isSelected).count() + " projetos, "
                    + assetChecks.stream().filter(AbstractButton::isSelected).count() + " ativos");
            formatSummary.setText(format.name());
        }

        private void generate() {
            if (generating) return;
            String title = reportTitle == null || reportTitle.getText().isBlank()
                ? "Relatório CyberTrace" : reportTitle.getText();
            Set<String> projectIds = new HashSet<>();
            Set<String> assetIds = new HashSet<>();
            if (!projectChecks.isEmpty()) {
                List<Project> projects = projectUC.list();
                for (int i = 0; i < projectChecks.size() && i < projects.size(); i++) {
                    if (projectChecks.get(i).isSelected()) projectIds.add(projects.get(i).id());
                }
                for (Project project : projects) {
                    for (Asset asset : assetUC.listAssets(project.id())) {
                        for (JCheckBox assetCheck : assetChecks) {
                            String label = asset.displayName() == null || asset.displayName().isBlank()
                                ? asset.value() : asset.displayName();
                            if (assetCheck.getText().strip().equals(label) && assetCheck.isSelected()) {
                                assetIds.add(asset.id());
                            }
                        }
                    }
                }
            }
            generating = true;
            next.setEnabled(false);
            back.setEnabled(false);
            progress.setForeground(CTColors.TEXT_SECONDARY);
            progress.setText("A gerar relatório…");
            CompletableFuture<Report> future = reportUC.generateReport(
                projectIds, assetIds, 0, System.currentTimeMillis(),
                EnumSet.allOf(Finding.Severity.class), EnumSet.allOf(Finding.FindingStatus.class), Set.of(),
                title, author == null ? "" : author.getText(), organization == null ? "" : organization.getText(),
                format, executive.isSelected(), statistics.isSelected(), detailed.isSelected(),
                evidence.isSelected(), remediation.isSelected(), references.isSelected(),
                compliance.isSelected(), toc.isSelected(), pageNumbers.isSelected(),
                headerFooter.isSelected(), "");
            future.whenComplete((report, error) -> SwingUtilities.invokeLater(() -> {
                generating = false;
                if (error != null) {
                    progress.setForeground(CTColors.STATUS_CRITICAL);
                    progress.setText("Não foi possível gerar o relatório: "
                        + (error.getMessage() == null ? "erro desconhecido" : error.getMessage()));
                    next.setEnabled(true);
                    next.setText("Tentar novamente");
                    back.setEnabled(true);
                    return;
                }
                progress.setForeground(CTColors.STATUS_SUCCESS);
                progress.setText("Relatório gerado em " + report.filePath());
                next.setText("Fechar");
                next.setEnabled(true);
                next.removeActionListener(next.getActionListeners()[0]);
                next.addActionListener(e -> modal.dispose());
                refresh();
            }));
        }
    }
}
