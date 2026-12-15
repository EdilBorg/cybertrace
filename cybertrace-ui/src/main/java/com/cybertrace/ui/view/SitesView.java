package com.cybertrace.ui.view;

import com.cybertrace.application.usecase.*;
import com.cybertrace.core.domain.*;
import com.cybertrace.core.exception.ValidationException;
import com.cybertrace.ui.component.*;
import com.cybertrace.ui.main.MainFrame;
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

public class SitesView extends JPanel implements Refreshable {
    private static final String ALL = "Todos";
    private final CTFilterBar filterBar;
    private final DefaultTableModel model;
    private final CTTable table;
    private final CTTableContainer container;
    private final JPanel bulkBar;
    private final JLabel bulkLabel;
    private final CTButton analyzeSelected;
    private final CTButton exportSelected;
    private final CTButton deleteSelected;
    private final JLabel pageLabel;
    private final CTButton previousPage;
    private final CTButton nextPage;

    private final List<SiteRow> rows = new ArrayList<>();
    private int page = 0;
    private static final int PAGE_SIZE = 50;

    private ProjectUseCases projectUC;
    private AssetUseCases assetUC;
    private AuthorizationUseCases authUC;
    private ScanUseCases scanUC;
    private FindingUseCases findingUC;
    private Consumer<String> navigator = section -> {};
    private MainFrame mainFrame;

    public SitesView() {
        setLayout(new BorderLayout(0, CTSpacing.SPACE_4));
        setBackground(CTColors.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6));

        filterBar = new CTFilterBar("Domínio, URL ou nome");
        JComboBox<String> authFilter = filterBar.addFilter("Autorização", ALL, "Válida", "Expirada", "Sem autorização");
        JComboBox<String> typeFilter = filterBar.addFilter("Tipo", ALL, "URL", "Domínio", "IP");

        CTButton add = new CTButton("Adicionar Website", CTButton.Variant.PRIMARY);
        add.setIcon(CTIcon.load("plus", 16, Color.WHITE));
        add.addActionListener(e -> openAddDialog());
        filterBar.addAction(add);

        model = new DefaultTableModel(new String[]{"", "Domínio", "URL principal", "Última análise",
            "Autorização", "Scans", "Findings", "Ações"}, 0) {
            @Override public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Boolean.class : String.class;
            }
            @Override public boolean isCellEditable(int row, int column) { return column == 0; }
        };
        table = new CTTable(model);
        table.configureColumns(34, 170, 260, 120, 115, 60, 75, 90);
        table.setColumnRenderer(4, new CTTable.BadgeCellRenderer());
        table.setColumnRenderer(7, new CTTable.ActionCellRenderer());
        table.setAutoCreateColumnsFromModel(false);
        table.getTableHeader().setReorderingAllowed(false);
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int column = table.columnAtPoint(e.getPoint());
                if (row < 0) return;
                if (column == 0) {
                    Boolean selected = (Boolean) model.getValueAt(row, 0);
                    model.setValueAt(selected == null || !selected, row, 0);
                    updateBulkBar();
                } else if (e.getClickCount() == 2) {
                    openDetails(row);
                }
            }
        });
        model.addTableModelListener(e -> updateBulkBar());

        container = new CTTableContainer(table);
        container.setEmptyState(new CTEmptyState("globe", "Nenhum website registado",
            "Adicione um website autorizado para começar a analisar a superfície pública."));
        container.setLoadingState(new CTLoadingState(6));
        container.setErrorState(new CTErrorState("Não foi possível carregar os websites",
            "Verifique a base de dados local e tente novamente.", this::refresh));
        ((CTEmptyState) container.getComponent(1)).addAction(addButtonForEmpty());

        bulkBar = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
        bulkBar.setOpaque(false);
        bulkBar.setVisible(false);
        bulkLabel = Ui.label("", CTTypography.bodySm(), CTColors.TEXT_SECONDARY);
        bulkBar.add(bulkLabel);
        analyzeSelected = new CTButton("Analisar", CTButton.Variant.SECONDARY);
        analyzeSelected.setButtonSize(CTButton.Size.COMPACT);
        analyzeSelected.addActionListener(e -> {
            List<SiteRow> selected = selectedRows();
            if (selected.size() == 1) {
                String url = selected.get(0).asset.value();
                navigator.accept("analyze");
                // Pass the URL to the AnalyzeSiteView after navigation
                SwingUtilities.invokeLater(() -> {
                    if (mainFrame != null) {
                        AnalyzeSiteView analyzeView = (AnalyzeSiteView) mainFrame.getView("analyze");
                        if (analyzeView != null) {
                            analyzeView.setPrefilledUrl(url);
                        }
                    }
                });
            }
        });
        exportSelected = new CTButton("Exportar", CTButton.Variant.GHOST);
        exportSelected.setButtonSize(CTButton.Size.COMPACT);
        exportSelected.addActionListener(e -> exportSelected());
        deleteSelected = new CTButton("Eliminar", CTButton.Variant.DANGER_INLINE);
        deleteSelected.setButtonSize(CTButton.Size.COMPACT);
        deleteSelected.addActionListener(e -> deleteSelected());
        bulkBar.add(analyzeSelected);
        bulkBar.add(exportSelected);
        bulkBar.add(deleteSelected);

        pageLabel = Ui.muted("Página 1");
        previousPage = new CTButton("Anterior", CTButton.Variant.GHOST);
        previousPage.setButtonSize(CTButton.Size.COMPACT);
        previousPage.addActionListener(e -> { if (page > 0) { page--; applyFilters(); } });
        nextPage = new CTButton("Seguinte", CTButton.Variant.GHOST);
        nextPage.setButtonSize(CTButton.Size.COMPACT);
        nextPage.addActionListener(e -> { if ((page + 1) * PAGE_SIZE < rows.size()) { page++; applyFilters(); } });
        JPanel pagination = new JPanel(new FlowLayout(FlowLayout.RIGHT, CTSpacing.SPACE_2, 0));
        pagination.setOpaque(false);
        pagination.add(previousPage);
        pagination.add(pageLabel);
        pagination.add(nextPage);

        JPanel header = new JPanel(new BorderLayout(0, CTSpacing.SPACE_2));
        header.setOpaque(false);
        header.add(filterBar, BorderLayout.NORTH);
        header.add(bulkBar, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(header, BorderLayout.NORTH);
        body.add(container, BorderLayout.CENTER);
        body.add(pagination, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);

        DocumentListener listener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilters(); }
        };
        filterBar.getSearchField().getTextField().getDocument().addDocumentListener(listener);
        authFilter.addActionListener(e -> applyFilters());
        typeFilter.addActionListener(e -> applyFilters());
        refresh();
    }

    public void bind(ProjectUseCases projectUC, AssetUseCases assetUC, AuthorizationUseCases authUC,
                     ScanUseCases scanUC, FindingUseCases findingUC) {
        this.projectUC = projectUC;
        this.assetUC = assetUC;
        this.authUC = authUC;
        this.scanUC = scanUC;
        this.findingUC = findingUC;
        refresh();
    }

    public void setNavigator(Consumer<String> navigator) {
        this.navigator = navigator == null ? section -> {} : navigator;
    }

    public void setMainFrame(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
    }

    @Override
    public void refresh() {
        rows.clear();
        if (projectUC != null) {
            try {
                for (Project project : projectUC.list()) {
                    for (Asset asset : assetUC.listAssets(project.id())) {
                        Optional<Authorization> auth = authUC.getAuthorization(asset.id());
                        List<Scan> scans = scanUC.listScans(asset.id());
                        Scan last = scans.stream().max(Comparator.comparingLong(Scan::startedAt)).orElse(null);
                        int findings = findingUC.getFindingsByAsset(asset.id()).size();
                        String authStatus = auth.isEmpty() ? "Sem autorização"
                            : auth.get().isExpired() ? "Expirada" : "Válida";
                        rows.add(new SiteRow(asset, project.name(), authStatus,
                            last == null ? "—" : Ui.relative(last.startedAt()),
                            scans.size(), findings, last == null ? "—" : last.status().name()));
                    }
                }
            } catch (RuntimeException ex) {
                rows.clear();
                container.showError();
            }
        }
        page = 0;
        applyFilters();
    }

    private void applyFilters() {
        String query = filterBar.getSearchField().getText().toLowerCase(Locale.ROOT);
        String authFilter = String.valueOf(filterBar.getFilter("Autorização").getSelectedItem());
        String typeFilter = String.valueOf(filterBar.getFilter("Tipo").getSelectedItem());
        model.setRowCount(0);
        List<SiteRow> filtered = rows.stream()
            .filter(row -> query.isBlank()
                || row.asset.value().toLowerCase(Locale.ROOT).contains(query)
                || displayName(row).toLowerCase(Locale.ROOT).contains(query))
            .filter(row -> ALL.equals(authFilter) || authFilter.equals(row.authorization))
            .filter(row -> ALL.equals(typeFilter) || typeLabel(row.asset.type()).equals(typeFilter))
            .toList();
        int from = Math.min(page * PAGE_SIZE, filtered.size());
        int to = Math.min(from + PAGE_SIZE, filtered.size());
        for (SiteRow row : filtered.subList(from, to)) {
            model.addRow(new Object[]{false, displayName(row), row.asset.value(), row.lastAnalysis,
                row.authorization, String.valueOf(row.scans), String.valueOf(row.findings), ""});
        }
        filterBar.setCount(filtered.size(), "website", "websites");
        int pageCount = Math.max(1, (int) Math.ceil(filtered.size() / (double) PAGE_SIZE));
        pageLabel.setText("Página " + (page + 1) + " de " + pageCount);
        previousPage.setEnabled(page > 0);
        nextPage.setEnabled(to < filtered.size());
        if (filtered.isEmpty()) {
            container.showEmpty();
        } else {
            container.showTable();
        }
        updateBulkBar();
    }

    private void updateBulkBar() {
        int selected = selectedRows().size();
        bulkBar.setVisible(selected > 0);
        bulkLabel.setText(selected + (selected == 1 ? " selecionado" : " selecionados"));
        analyzeSelected.setEnabled(selected == 1);
        analyzeSelected.setToolTipText(selected == 1 ? null : "Selecione um único website para analisar.");
        deleteSelected.setEnabled(selected > 0);
        exportSelected.setEnabled(selected > 0);
        bulkBar.revalidate();
        bulkBar.repaint();
    }

    private List<SiteRow> selectedRows() {
        List<SiteRow> selected = new ArrayList<>();
        for (int i = 0; i < model.getRowCount(); i++) {
            if (Boolean.TRUE.equals(model.getValueAt(i, 0))) {
                String value = String.valueOf(model.getValueAt(i, 2));
                rows.stream().filter(row -> row.asset.value().equals(value)).findFirst().ifPresent(selected::add);
            }
        }
        return selected;
    }

    private void openAddDialog() {
        if (projectUC == null) return;
        CTModal modal = new CTModal(SwingUtilities.getWindowAncestor(this) instanceof Frame frame ? frame : null,
            "Adicionar Website", true);
        modal.setDialogSize(560, 440);
        JPanel form = Ui.column();
        CTTextField url = new CTTextField("URL do website");
        url.setPlaceholder("https://exemplo.pt");
        CTTextField name = new CTTextField("Nome do website");
        name.setPlaceholder("Nome para identificação interna");
        JComboBox<Project> project = new JComboBox<>(projectUC.list().toArray(new Project[0]));
        project.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                    boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(value instanceof Project p ? p.name() : "");
                return this;
            }
        });
        project.setFont(CTTypography.body());
        project.setBackground(CTColors.BG_CARD);
        project.setForeground(CTColors.TEXT_PRIMARY);
        project.setPreferredSize(new Dimension(300, CTSpacing.INPUT_HEIGHT));
        project.setMaximumSize(new Dimension(Integer.MAX_VALUE, CTSpacing.INPUT_HEIGHT));
        JLabel projectLabel = Ui.label("Projeto", CTTypography.label(), CTColors.TEXT_SECONDARY);
        form.add(url);
        form.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
        form.add(name);
        form.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
        form.add(projectLabel);
        form.add(Box.createVerticalStrut(CTSpacing.SPACE_1));
        form.add(project);

        CTButton cancel = new CTButton("Cancelar", CTButton.Variant.SECONDARY);
        cancel.addActionListener(e -> modal.dispose());
        CTButton save = new CTButton("Adicionar", CTButton.Variant.PRIMARY);
        save.addActionListener(e -> {
            String value = url.getText();
            if (!isValidHttpsUrl(value)) {
                url.setError("Introduza um URL HTTPS válido. Endereços locais não são permitidos.");
                return;
            }
            try {
                Project selectedProject = (Project) project.getSelectedItem();
                if (selectedProject == null) selectedProject = projectUC.create("Análises");
                assetUC.registerAsset(selectedProject.id(), Asset.AssetType.URL, value,
                    name.getText().isBlank() ? value : name.getText());
                modal.dispose();
                refresh();
            } catch (ValidationException ex) {
                url.setError(ex.getMessage());
            } catch (RuntimeException ex) {
                url.setError("Não foi possível registar o website.");
            }
        });
        modal.addFooterAction(cancel);
        modal.addFooterAction(save);
        modal.setContent(form);
        modal.setVisible(true);
    }

    private CTButton addButtonForEmpty() {
        CTButton button = new CTButton("Adicionar Website", CTButton.Variant.SECONDARY);
        button.addActionListener(e -> openAddDialog());
        return button;
    }

    private void openDetails(int modelRow) {
        int index = modelRow;
        if (index < 0 || index >= model.getRowCount()) return;
        String value = String.valueOf(model.getValueAt(index, 2));
        SiteRow row = rows.stream().filter(r -> r.asset.value().equals(value)).findFirst().orElse(null);
        if (row == null) return;
        CTModal modal = new CTModal(SwingUtilities.getWindowAncestor(this) instanceof Frame frame ? frame : null,
            row.asset.displayName() == null ? displayName(row) : row.asset.displayName(), true);
        modal.setDialogSize(640, 520);
        JPanel body = Ui.column();
        body.add(detailRow("URL", row.asset.value()));
        body.add(detailRow("Projeto", row.projectName));
        body.add(detailRow("Tipo", typeLabel(row.asset.type())));
        body.add(detailRow("Criado", Ui.DATE_TIME.format(java.time.Instant.ofEpochMilli(row.asset.createdAt()))));
        body.add(detailRow("Autorização", row.authorization));
        body.add(detailRow("Scans", String.valueOf(row.scans)));
        body.add(detailRow("Findings", String.valueOf(row.findings)));
        body.add(detailRow("Última análise", row.lastAnalysis));
        CTButton close = new CTButton("Fechar", CTButton.Variant.SECONDARY);
        close.addActionListener(e -> modal.dispose());
        CTButton analyze = new CTButton("Analisar", CTButton.Variant.PRIMARY);
        analyze.setEnabled(!"Sem autorização".equals(row.authorization) && !"Expirada".equals(row.authorization));
        analyze.setToolTipText(analyze.isEnabled() ? null : "É necessária uma autorização válida para analisar.");
        String url = row.asset.value();
        analyze.addActionListener(e -> { 
            modal.dispose(); 
            navigator.accept("analyze"); 
            SwingUtilities.invokeLater(() -> {
                if (mainFrame != null) {
                    AnalyzeSiteView analyzeView = (AnalyzeSiteView) mainFrame.getView("analyze");
                    if (analyzeView != null) {
                        analyzeView.setPrefilledUrl(url);
                    }
                }
            });
        });
        modal.addFooterAction(close);
        modal.addFooterAction(analyze);
        modal.setContent(body);
        modal.setVisible(true);
    }

    private JPanel detailRow(String label, String value) {
        JPanel panel = new JPanel(new BorderLayout(CTSpacing.SPACE_4, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_2, 0, CTSpacing.SPACE_2, 0));
        JLabel key = Ui.label(label, CTTypography.label(), CTColors.TEXT_SECONDARY);
        key.setPreferredSize(new Dimension(130, 22));
        JLabel val = Ui.label(value == null ? "—" : value, CTTypography.body(), CTColors.TEXT_PRIMARY);
        panel.add(key, BorderLayout.WEST);
        panel.add(val, BorderLayout.CENTER);
        return panel;
    }

    private void exportSelected() {
        List<SiteRow> selected = selectedRows();
        if (selected.isEmpty()) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("cybertrace-websites.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        StringBuilder csv = new StringBuilder("nome,url,projeto,autorizacao,scans,findings\n");
        for (SiteRow row : selected) {
            csv.append(csv(displayName(row))).append(',')
                .append(csv(row.asset.value())).append(',')
                .append(csv(row.projectName)).append(',')
                .append(csv(row.authorization)).append(',')
                .append(row.scans).append(',')
                .append(row.findings).append('\n');
        }
        try {
            Files.writeString(chooser.getSelectedFile().toPath(), csv.toString(), StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this, "Exportação concluída.", "CyberTrace", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível exportar o ficheiro.", "CyberTrace", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        List<SiteRow> selected = selectedRows();
        if (selected.isEmpty()) return;
        int answer = JOptionPane.showConfirmDialog(this,
            "Eliminar " + selected.size() + (selected.size() == 1 ? " website" : " websites")
                + " e as autorizações associadas? Esta ação não pode ser anulada.",
            "Eliminar websites", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        for (SiteRow row : selected) {
            assetUC.deleteAsset(row.asset.id());
        }
        refresh();
    }

    private static String displayName(SiteRow row) {
        return row.asset.displayName() == null || row.asset.displayName().isBlank()
            ? row.asset.value() : row.asset.displayName();
    }

    private static String typeLabel(Asset.AssetType type) {
        return switch (type) {
            case URL -> "URL";
            case DOMAIN -> "Domínio";
            case IP -> "IP";
        };
    }

    private static String csv(String value) {
        if (value == null) return "";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static boolean isValidHttpsUrl(String value) {
        try {
            java.net.URI uri = java.net.URI.create(value);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) return false;
            String host = uri.getHost().toLowerCase(Locale.ROOT);
            if (host.equals("localhost") || host.endsWith(".localhost") || host.equals("::1")) return false;
            if (host.matches("^(127|10|0|169\\.254)\\..*")) return false;
            if (host.matches("^192\\.168\\..*")) return false;
            if (host.matches("^172\\.(1[6-9]|2[0-9]|3[01])\\..*")) return false;
            return !host.contains(" ");
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private record SiteRow(Asset asset, String projectName, String authorization,
                           String lastAnalysis, int scans, int findings, String lastStatus) {}
}
