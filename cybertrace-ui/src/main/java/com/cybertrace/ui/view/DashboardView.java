package com.cybertrace.ui.view;

import com.cybertrace.application.usecase.*;
import com.cybertrace.core.domain.*;
import com.cybertrace.ui.component.*;
import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class DashboardView extends JPanel implements Refreshable {
    private final JLabel websitesValue;
    private final JLabel websitesCaption;
    private final JLabel assetsValue;
    private final JLabel assetsCaption;
    private final JLabel scansValue;
    private final JLabel scansCaption;
    private final JLabel openValue;
    private final JLabel openCaption;
    private final SeverityChart severityChart;
    private final JPanel severityCardBody;
    private final CardLayout severityCards = new CardLayout();
    private final DefaultTableModel activityModel;
    private final CTTableContainer activityContainer;
    private final JPanel providersGrid;
    private final JLabel statusLine;

    private ProjectUseCases projectUC;
    private AssetUseCases assetUC;
    private ScanUseCases scanUC;
    private FindingUseCases findingUC;
    private HistoryUseCases historyUC;
    private SettingsUseCases settingsUC;
    private Consumer<String> navigator = section -> {};

    public DashboardView() {
        setLayout(new BorderLayout());
        setBackground(CTColors.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6));

        websitesValue = kpiValue();
        websitesCaption = kpiCaption();
        assetsValue = kpiValue();
        assetsCaption = kpiCaption();
        scansValue = kpiValue();
        scansCaption = kpiCaption();
        openValue = kpiValue();
        openCaption = kpiCaption();

        JPanel kpiGrid = new ResponsiveGrid(4, 2);
        kpiGrid.add(kpiCard("Websites", websitesValue, websitesCaption));
        kpiGrid.add(kpiCard("Ativos", assetsValue, assetsCaption));
        kpiGrid.add(kpiCard("Scans", scansValue, scansCaption));
        kpiGrid.add(kpiCard("Vulnerabilidades abertas", openValue, openCaption));

        severityChart = new SeverityChart();
        severityCardBody = new JPanel(severityCards);
        severityCardBody.setOpaque(false);
        severityCardBody.add(severityChart, "chart");
        severityCardBody.add(severityEmpty(), "empty");

        CTCard severityCard = new CTCard("Vulnerabilidades por severidade");
        severityCard.setSubtitle("Distribuição dos findings abertos");
        severityCard.setContentLayout(new BorderLayout());
        severityCard.getContentPanel().setBorder(BorderFactory.createEmptyBorder(
            CTSpacing.SPACE_3, CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4));
        severityCard.addContent(severityCardBody);

        activityModel = new DefaultTableModel(new String[]{"Hora", "Fornecedor", "Operação", "Estado"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        CTTable activityTable = new CTTable(activityModel);
        activityTable.configureColumns(80, 120, 220, 110);
        activityTable.setColumnRenderer(3, new CTTable.BadgeCellRenderer());
        activityTable.setRowHeight(32);
        activityContainer = new CTTableContainer(activityTable);
        activityContainer.setEmptyState(new CTEmptyState("history", "Nenhuma atividade recente",
            "As operações aos fornecedores aparecerão aqui após executar análises."));
        activityContainer.setLoadingState(new CTLoadingState(4));
        activityContainer.setErrorState(new CTErrorState("Não foi possível carregar a atividade recente",
            "Tente novamente para atualizar as operações recentes.", this::refresh));

        CTCard activityCard = new CTCard("Atividade recente");
        activityCard.setSubtitle("Últimas operações aos fornecedores");
        activityCard.setContentLayout(new BorderLayout());
        activityCard.getContentPanel().setBorder(BorderFactory.createEmptyBorder(
            CTSpacing.SPACE_2, CTSpacing.SPACE_3, CTSpacing.SPACE_3, CTSpacing.SPACE_3));
        activityCard.addContent(activityContainer);

        JPanel middle = new ResponsiveColumns(severityCard, activityCard, 0.58);

        providersGrid = new ResponsiveGrid(3, 1);
        providersGrid.setOpaque(false);
        CTCard providersCard = new CTCard("Estado dos fornecedores");
        providersCard.setSubtitle("Configuração e disponibilidade local");
        providersCard.setContentLayout(new BorderLayout());
        providersCard.getContentPanel().setBorder(BorderFactory.createEmptyBorder(
            CTSpacing.SPACE_3, CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4));
        providersCard.addContent(providersGrid);

        statusLine = Ui.muted("Dados locais. Nenhuma telemetria é enviada.");
        statusLine.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_3, 0, 0, 0));

        JPanel content = Ui.column();
        content.add(kpiGrid);
        content.add(Box.createVerticalStrut(CTSpacing.SPACE_5));
        content.add(middle);
        content.add(Box.createVerticalStrut(CTSpacing.SPACE_5));
        content.add(providersCard);
        content.add(statusLine);

        JScrollPane scroll = Ui.scroll(content);
        scroll.getViewport().setBackground(CTColors.BG_PRIMARY);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    public void bind(ProjectUseCases projectUC, AssetUseCases assetUC, ScanUseCases scanUC,
                     FindingUseCases findingUC, HistoryUseCases historyUC, SettingsUseCases settingsUC) {
        this.projectUC = projectUC;
        this.assetUC = assetUC;
        this.scanUC = scanUC;
        this.findingUC = findingUC;
        this.historyUC = historyUC;
        this.settingsUC = settingsUC;
        refresh();
    }

    public void setNavigator(Consumer<String> navigator) {
        this.navigator = navigator == null ? section -> {} : navigator;
    }

    @Override
    public void refresh() {
        if (projectUC == null) {
            applyEmpty();
            return;
        }
        try {
            List<Project> projects = projectUC.list();
            List<Asset> assets = new ArrayList<>();
            for (Project project : projects) {
                assets.addAll(assetUC.listAssets(project.id()));
            }
            List<Scan> scans = scanUC.getRecentScans(500);
            Set<Finding.Severity> allSeverities = EnumSet.allOf(Finding.Severity.class);
            Set<Finding.FindingStatus> openStatuses = EnumSet.of(
                Finding.FindingStatus.NEW, Finding.FindingStatus.INVESTIGATING,
                Finding.FindingStatus.CONFIRMED, Finding.FindingStatus.REGRESSED);
            List<Finding> open = findingUC.listFindings(allSeverities, openStatuses, Set.of(), 0, Long.MAX_VALUE);
            int[] counts = new int[5];
            for (Finding finding : open) {
                counts[severityIndex(finding.severity())]++;
            }
            int critical = counts[0];
            int high = counts[1];

            websitesValue.setText(String.valueOf(projects.size()));
            websitesCaption.setText(projects.isEmpty() ? "sem websites" : "registados");
            assetsValue.setText(String.valueOf(assets.size()));
            assetsCaption.setText(assets.isEmpty() ? "sem ativos" : "ativos registados");
            scansValue.setText(String.valueOf(scans.size()));
            scansCaption.setText(scans.isEmpty() ? "sem scans" : "scans registados");
            openValue.setText(String.valueOf(open.size()));
            openValue.setForeground(open.isEmpty() ? CTColors.TEXT_PRIMARY : CTColors.STATUS_CRITICAL);
            openCaption.setText(open.isEmpty() ? "sem findings" : critical + " críticas · " + high + " altas");

            severityChart.setCounts(counts);
            severityCards.show(severityCardBody, open.isEmpty() ? "empty" : "chart");

            loadActivity();
            loadProviders();
            statusLine.setText("Dados locais · " + (projects.isEmpty() ? "sem websites registados" : projects.size() + " websites"));
        } catch (RuntimeException ex) {
            applyEmpty();
            activityContainer.showError();
            statusLine.setText("Não foi possível carregar todos os dados locais.");
        }
    }

    private void loadActivity() {
        if (historyUC == null) {
            activityModel.setRowCount(0);
            activityContainer.showEmpty();
            return;
        }
        List<HistoryEntry> entries = historyUC.listHistory(Set.of(), Set.of(), 0, Long.MAX_VALUE, 10);
        activityModel.setRowCount(0);
        if (entries.isEmpty()) {
            activityContainer.showEmpty();
            return;
        }
        for (HistoryEntry entry : entries) {
            String status = entry.error() == null || entry.error().isBlank()
                ? (entry.statusCode() != null && entry.statusCode() >= 400 ? "Erro" : "Sucesso")
                : "Erro";
            activityModel.addRow(new Object[]{
                Ui.DATE_TIME.format(java.time.Instant.ofEpochMilli(entry.createdAt())),
                entry.provider(),
                entry.method() + " " + entry.endpoint(),
                status
            });
        }
        activityContainer.showTable();
    }

    private void loadProviders() {
        providersGrid.removeAll();
        List<ProviderConfig> configs = settingsUC == null ? List.of() : settingsUC.listProviderConfigs();
        Map<String, ProviderConfig> byId = configs.stream()
            .collect(Collectors.toMap(ProviderConfig::providerId, config -> config, (a, b) -> a));
        for (String provider : List.of("vulnradar", "shodan", "guardr")) {
            providersGrid.add(providerCard(provider, byId.get(provider)));
        }
        providersGrid.revalidate();
        providersGrid.repaint();
    }

    private JPanel providerCard(String providerId, ProviderConfig config) {
        CTCard card = new CTCard(providerName(providerId));
        card.setContentLayout(new BoxLayout(card.getContentPanel(), BoxLayout.Y_AXIS));

        boolean configured = config != null && config.enabled();
        CTBadge badge = configured ? CTBadge.neutral("Configurado") : CTBadge.neutral("Não configurado");
        if ("guardr".equals(providerId)) badge = CTBadge.warning("Termos pendentes");

        JPanel status = Ui.row(0);
        status.add(badge);

        JLabel metadata = Ui.muted("Plano: — · Quota: —");
        CTButton configure = new CTButton("Configurar", CTButton.Variant.SECONDARY);
        configure.setButtonSize(CTButton.Size.COMPACT);
        configure.addActionListener(e -> navigator.accept("settings"));

        card.addContent(status);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_2));
        card.addContent(metadata);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_3));
        card.addContent(configure);
        return card;
    }

    private String providerName(String id) {
        return switch (id) {
            case "vulnradar" -> "VulnRadar";
            case "shodan" -> "Shodan";
            case "guardr" -> "Guardr";
            default -> id;
        };
    }

    private JPanel severityEmpty() {
        CTEmptyState empty = new CTEmptyState("shield", "Sem vulnerabilidades registadas",
            "Execute uma análise num website autorizado para ver a distribuição por severidade.");
        CTButton analyze = new CTButton("Analisar Site", CTButton.Variant.SECONDARY);
        analyze.addActionListener(e -> navigator.accept("analyze"));
        empty.addAction(analyze);
        return empty;
    }

    private void applyEmpty() {
        websitesValue.setText("0");
        websitesCaption.setText("sem websites");
        assetsValue.setText("—");
        assetsCaption.setText("—");
        scansValue.setText("—");
        scansCaption.setText("—");
        openValue.setText("—");
        openValue.setForeground(CTColors.TEXT_PRIMARY);
        openCaption.setText("—");
        severityChart.setCounts(new int[5]);
        severityCards.show(severityCardBody, "empty");
        activityModel.setRowCount(0);
        activityContainer.showEmpty();
        providersGrid.removeAll();
        for (String provider : List.of("vulnradar", "shodan", "guardr")) {
            providersGrid.add(providerCard(provider, null));
        }
        providersGrid.revalidate();
        providersGrid.repaint();
    }

    private static int severityIndex(Finding.Severity severity) {
        return switch (severity) {
            case CRITICAL -> 0;
            case HIGH -> 1;
            case MEDIUM -> 2;
            case LOW -> 3;
            case INFO -> 4;
        };
    }

    private JLabel kpiValue() {
        JLabel label = new JLabel("—");
        label.setFont(CTTypography.display());
        label.setForeground(CTColors.TEXT_PRIMARY);
        return label;
    }

    private JLabel kpiCaption() {
        JLabel label = new JLabel("—");
        label.setFont(CTTypography.caption());
        label.setForeground(CTColors.TEXT_SECONDARY);
        return label;
    }

    private JPanel kpiCard(String title, JLabel value, JLabel caption) {
        CTCard card = new CTCard();
        card.setContentLayout(new BoxLayout(card.getContentPanel(), BoxLayout.Y_AXIS));
        JLabel label = new JLabel(title);
        label.setFont(CTTypography.label());
        label.setForeground(CTColors.TEXT_SECONDARY);
        card.addContent(label);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_2));
        card.addContent(value);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_1));
        card.addContent(caption);
        card.setPreferredSize(new Dimension(150, 100));
        return card;
    }

    private static class SeverityChart extends JPanel {
        private final int[] counts = new int[5];
        private final String[] names = {"Crítica", "Alta", "Média", "Baixa", "Info"};
        private final Color[] colors = {CTColors.STATUS_CRITICAL, CTColors.STATUS_HIGH,
            CTColors.STATUS_MEDIUM, CTColors.STATUS_LOW, CTColors.STATUS_INFO};

        SeverityChart() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_2, 0, 0, 0));
            getAccessibleContext().setAccessibleName("Distribuição de vulnerabilidades por severidade");
        }

        void setCounts(int[] values) {
            for (int i = 0; i < counts.length; i++) {
                counts[i] = values != null && i < values.length ? Math.max(0, values[i]) : 0;
            }
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(300, 190);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setFont(CTTypography.body());
            FontMetrics fm = g2.getFontMetrics();
            int rowHeight = 30;
            int y = 6;
            int max = Arrays.stream(counts).max().orElse(0);
            int labelWidth = 70;
            int countWidth = 34;
            int trackX = labelWidth;
            int trackWidth = Math.max(20, getWidth() - labelWidth - countWidth - 10);
            for (int i = 0; i < counts.length; i++) {
                g2.setColor(colors[i]);
                g2.fillOval(0, y + 8, 8, 8);
                g2.setColor(CTColors.TEXT_SECONDARY);
                g2.drawString(names[i], 14, y + fm.getAscent() + 2);
                g2.setColor(CTColors.BG_SURFACE);
                g2.fillRoundRect(trackX, y + 6, trackWidth, 8, 4, 4);
                if (max > 0 && counts[i] > 0) {
                    int width = Math.max(4, (int) Math.round(trackWidth * (counts[i] / (double) max)));
                    g2.setColor(colors[i]);
                    g2.fillRoundRect(trackX, y + 6, width, 8, 4, 4);
                }
                g2.setColor(CTColors.TEXT_PRIMARY);
                g2.setFont(CTTypography.mono());
                String value = String.valueOf(counts[i]);
                g2.drawString(value, getWidth() - fm.stringWidth(value) - 2, y + fm.getAscent() + 2);
                g2.setFont(CTTypography.body());
                y += rowHeight;
            }
            g2.dispose();
        }
    }

    private static class ResponsiveColumns extends JPanel {
        private final Component left;
        private final Component right;
        private final double weight;
        private boolean stacked;

        ResponsiveColumns(Component left, Component right, double weight) {
            this.left = left;
            this.right = right;
            this.weight = weight;
            setOpaque(false);
            setLayout(new GridBagLayout());
            addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override public void componentResized(java.awt.event.ComponentEvent e) { relayout(); }
            });
            relayout();
        }

        private void relayout() {
            boolean shouldStack = getWidth() > 0 && getWidth() < 980;
            if (shouldStack == stacked && getComponentCount() == 2) return;
            stacked = shouldStack;
            removeAll();
            if (stacked) {
                setLayout(new GridLayout(2, 1, 0, GRID_GAP));
                add(left);
                add(right);
            } else {
                setLayout(new GridBagLayout());
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.fill = GridBagConstraints.BOTH;
                gbc.weighty = 1;
                gbc.gridy = 0;
                gbc.gridx = 0;
                gbc.weightx = weight;
                add(left, gbc);
                gbc.gridx = 1;
                gbc.weightx = 1 - weight;
                add(right, gbc);
            }
            revalidate();
            repaint();
        }
    }

    private static final int GRID_GAP = CTSpacing.SPACE_4;

    static class ResponsiveGrid extends JPanel {
        private final int wideColumns;
        private final int narrowColumns;
        private boolean narrow;

        ResponsiveGrid(int wideColumns, int narrowColumns) {
            this.wideColumns = wideColumns;
            this.narrowColumns = narrowColumns;
            setOpaque(false);
            setLayout(new GridLayout(1, wideColumns, GRID_GAP, GRID_GAP));
            addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override public void componentResized(java.awt.event.ComponentEvent e) { relayout(); }
            });
        }

        private void relayout() {
            boolean shouldNarrow = getWidth() > 0 && getWidth() < 1000;
            if (shouldNarrow == narrow && getComponentCount() > 0) return;
            narrow = shouldNarrow;
            int columns = narrow ? narrowColumns : wideColumns;
            int rows = Math.max(1, (int) Math.ceil(getComponentCount() / (double) columns));
            setLayout(new GridLayout(rows, columns, GRID_GAP, GRID_GAP));
            revalidate();
        }

        @Override
        public void add(Component comp, Object constraints) {
            super.add(comp, constraints);
            relayout();
        }
    }
}
