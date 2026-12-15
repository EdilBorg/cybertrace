package com.cybertrace.ui.view;

import com.cybertrace.application.usecase.HistoryUseCases;
import com.cybertrace.core.domain.HistoryEntry;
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

public class HistoryView extends JPanel implements Refreshable {
    private static final String ALL = "Todos";
    private final CTFilterBar filterBar;
    private final DefaultTableModel model;
    private final CTTable table;
    private final CTTableContainer container;
    private final JLabel countLabel;
    private final List<HistoryEntry> rows = new ArrayList<>();

    private HistoryUseCases historyUC;
    private Consumer<String> navigator = section -> {};

    public HistoryView() {
        setLayout(new BorderLayout(0, CTSpacing.SPACE_4));
        setBackground(CTColors.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6));

        filterBar = new CTFilterBar("Pesquisar por endpoint ou fornecedor");
        JComboBox<String> provider = filterBar.addFilter("Fornecedor", ALL, "VulnRadar", "Shodan", "Guardr");
        JComboBox<String> status = filterBar.addFilter("Estado", ALL, "Sucesso", "Erro 4xx", "Erro 5xx", "Rate limit");
        JComboBox<String> period = filterBar.addFilter("Período", "24 horas", "7 dias", "30 dias", "Tudo");

        CTButton export = new CTButton("Exportar", CTButton.Variant.SECONDARY);
        export.setIcon(CTIcon.load("upload", 16, CTColors.TEXT_SECONDARY));
        export.addActionListener(e -> exportCsv());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, CTSpacing.SPACE_2, 0));
        actions.setOpaque(false);
        actions.add(export);
        filterBar.add(actions, "right");

        model = new DefaultTableModel(new String[]{"Hora", "Fornecedor", "Operação", "Endpoint",
            "Duração", "Estado"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new CTTable(model);
        table.configureColumns(120, 110, 70, 330, 90, 90);
        table.setColumnRenderer(5, new CTTable.BadgeCellRenderer());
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
        CTEmptyState empty = new CTEmptyState("history", "Sem histórico de operações",
            "As chamadas aos fornecedores são registadas aqui, com pedidos e respostas sanitizados.");
        CTButton analyze = new CTButton("Analisar Site", CTButton.Variant.SECONDARY);
        analyze.addActionListener(e -> navigator.accept("analyze"));
        empty.addAction(analyze);
        container.setEmptyState(empty);
        container.setLoadingState(new CTLoadingState(6));
        container.setErrorState(new CTErrorState("Não foi possível carregar o histórico",
            "Verifique a base de dados local e tente novamente.", this::refresh));

        countLabel = Ui.muted("0 operações");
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
        provider.addActionListener(e -> applyFilters());
        status.addActionListener(e -> applyFilters());
        period.addActionListener(e -> applyFilters());
        refresh();
    }

    public void bind(HistoryUseCases historyUC) {
        this.historyUC = historyUC;
        refresh();
    }

    public void setNavigator(Consumer<String> navigator) {
        this.navigator = navigator == null ? section -> {} : navigator;
    }

    @Override
    public void refresh() {
        rows.clear();
        if (historyUC != null) {
            try {
                rows.addAll(historyUC.listHistory(Set.of(), Set.of(), 0, Long.MAX_VALUE, 1000));
            } catch (RuntimeException ex) {
                rows.clear();
                container.showError();
            }
        }
        applyFilters();
    }

    private void applyFilters() {
        String query = filterBar.getSearchField().getText().toLowerCase(Locale.ROOT);
        String provider = String.valueOf(filterBar.getFilter("Fornecedor").getSelectedItem());
        String status = String.valueOf(filterBar.getFilter("Estado").getSelectedItem());
        String period = String.valueOf(filterBar.getFilter("Período").getSelectedItem());
        long from = periodStart(period);
        List<HistoryEntry> filtered = rows.stream()
            .filter(entry -> query.isBlank()
                || entry.endpoint().toLowerCase(Locale.ROOT).contains(query)
                || entry.provider().toLowerCase(Locale.ROOT).contains(query)
                || entry.method().toLowerCase(Locale.ROOT).contains(query))
            .filter(entry -> ALL.equals(provider) || providerName(entry.provider()).equals(provider))
            .filter(entry -> statusMatches(entry, status))
            .filter(entry -> entry.createdAt() >= from)
            .sorted(Comparator.comparingLong(HistoryEntry::createdAt).reversed())
            .toList();
        model.setRowCount(0);
        for (HistoryEntry entry : filtered) {
            model.addRow(new Object[]{Ui.DATE_TIME.format(java.time.Instant.ofEpochMilli(entry.createdAt())),
                providerName(entry.provider()), entry.method(), entry.endpoint(),
                entry.durationMs() + " ms", statusLabel(entry)});
        }
        filterBar.setCount(filtered.size(), "operação", "operações");
        countLabel.setText(filtered.size() + (filtered.size() == 1 ? " operação" : " operações"));
        if (filtered.isEmpty()) container.showEmpty();
        else container.showTable();
    }

    private void openDetails(int modelRow) {
        if (modelRow < 0 || modelRow >= model.getRowCount()) return;
        int index = rows.indexOf(rows.stream()
            .filter(entry -> Ui.DATE_TIME.format(java.time.Instant.ofEpochMilli(entry.createdAt()))
                .equals(model.getValueAt(modelRow, 0)))
            .filter(entry -> entry.endpoint().equals(model.getValueAt(modelRow, 3)))
            .findFirst().orElse(null));
        if (index < 0) return;
        HistoryEntry entry = rows.get(index);
        CTModal modal = new CTModal(SwingUtilities.getWindowAncestor(this) instanceof Frame frame ? frame : null,
            "Detalhe da operação", true);
        modal.setDialogSize(820, 720);
        modalsize(modal);
        JPanel body = Ui.column();
        JPanel meta = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
        meta.setOpaque(false);
        meta.add(new CTBadge(providerName(entry.provider()), CTBadge.Variant.NEUTRAL));
        meta.add(new CTBadge(entry.method(), CTBadge.Variant.INFO));
        meta.add(new CTBadge(statusLabel(entry), statusVariant(entry)));
        meta.add(new CTBadge(entry.durationMs() + " ms", CTBadge.Variant.NEUTRAL));
        body.add(meta);
        body.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
        body.add(detail("Endpoint", entry.endpoint()));
        body.add(detail("Scan", entry.scanId()));
        body.add(detail("Data", Ui.DATE_TIME.format(java.time.Instant.ofEpochMilli(entry.createdAt()))));
        body.add(detail("Código HTTP", entry.statusCode() == null ? "—" : String.valueOf(entry.statusCode())));
        if (entry.error() != null && !entry.error().isBlank()) {
            body.add(detail("Erro", entry.error()));
        }
        body.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
        CTCodeViewer request = new CTCodeViewer("Pedido");
        request.setContent(entry.requestSanitized());
        CTCodeViewer response = new CTCodeViewer("Resposta");
        response.setContent(entry.responseSanitized());
        body.add(request);
        body.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
        body.add(response);
        CTButton close = new CTButton("Fechar", CTButton.Variant.SECONDARY);
        close.addActionListener(e -> modal.dispose());
        modal.addFooterAction(close);
        modal.setContent(body);
        modal.setVisible(true);
    }

    private void modalsize(CTModal modal) {
        modal.setDialogSize(820, 700);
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

    private void exportCsv() {
        if (model.getRowCount() == 0) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("cybertrace-historico.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        StringBuilder csv = new StringBuilder("hora,fornecedor,metodo,endpoint,duracao_ms,estado\n");
        for (int i = 0; i < model.getRowCount(); i++) {
            for (int j = 0; j < 6; j++) {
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

    private static long periodStart(String period) {
        long now = System.currentTimeMillis();
        return switch (period) {
            case "24 horas" -> now - 24L * 60 * 60 * 1000;
            case "7 dias" -> now - 7L * 24 * 60 * 60 * 1000;
            case "30 dias" -> now - 30L * 24 * 60 * 60 * 1000;
            default -> 0;
        };
    }

    private static boolean statusMatches(HistoryEntry entry, String status) {
        if (ALL.equals(status)) return true;
        Integer code = entry.statusCode();
        boolean error = entry.error() != null && !entry.error().isBlank();
        return switch (status) {
            case "Sucesso" -> !error && code != null && code < 400;
            case "Erro 4xx" -> error || (code != null && code >= 400 && code < 500);
            case "Erro 5xx" -> error || (code != null && code >= 500);
            case "Rate limit" -> code != null && code == 429;
            default -> true;
        };
    }

    private static String statusLabel(HistoryEntry entry) {
        if (entry.error() != null && !entry.error().isBlank()) return "Erro";
        if (entry.statusCode() == null) return "Sem resposta";
        if (entry.statusCode() == 429) return "Rate limit";
        if (entry.statusCode() >= 500) return "Erro 5xx";
        if (entry.statusCode() >= 400) return "Erro 4xx";
        return "Sucesso";
    }

    private static CTBadge.Variant statusVariant(HistoryEntry entry) {
        String status = statusLabel(entry);
        return switch (status) {
            case "Sucesso" -> CTBadge.Variant.SUCCESS;
            case "Erro", "Erro 5xx", "Erro 4xx" -> CTBadge.Variant.CRITICAL;
            case "Rate limit" -> CTBadge.Variant.HIGH;
            default -> CTBadge.Variant.NEUTRAL;
        };
    }

    private static String providerName(String provider) {
        return switch (provider) {
            case "vulnradar" -> "VulnRadar";
            case "shodan" -> "Shodan";
            case "guardr" -> "Guardr";
            default -> provider;
        };
    }
}
