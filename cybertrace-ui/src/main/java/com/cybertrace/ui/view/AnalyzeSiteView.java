package com.cybertrace.ui.view;

import com.cybertrace.application.usecase.*;
import com.cybertrace.core.domain.*;
import com.cybertrace.core.exception.ValidationException;
import com.cybertrace.core.port.CredentialStore;
import com.cybertrace.core.service.TargetValidator;
import com.cybertrace.ui.component.*;
import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.Instant;
import java.util.*;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class AnalyzeSiteView extends JPanel implements Refreshable {
    private final CTTextField urlField;
    private final JCheckBox attestationCheck;
    private final CTButton startButton;
    private final JPanel validationPanel;
    private final JPanel providersPanel;
    private final JLabel providersSummary;
    private final JComboBox<ScanProfile> profileCombo;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);

    // Fields initialized in build methods (not final)
    private JLabel progressTitle;
    private JLabel progressMessage;
    private JPanel progressRows;
    private JPanel resultsPanel;
    private JLabel resultCount;
    private DefaultTableModel findingsModel;
    private CTTableContainer findingsContainer;
    private CTScanAnimation scanAnimation;

    private ProjectUseCases projectUC;
    private AssetUseCases assetUC;
    private ScanUseCases scanUC;
    private FindingUseCases findingUC;
    private SettingsUseCases settingsUC;
    private CredentialStore credentialStore;
    private Consumer<String> navigator = section -> {};

    private Asset matchedAsset;
    private boolean running;
    private Scan lastScan;
    private final List<ProviderConfig> providerConfigs = new ArrayList<>();
    private final Map<String, JCheckBox> providerChecks = new LinkedHashMap<>();

    private final TargetValidator targetValidator = new com.cybertrace.security.TargetValidatorImpl();

    public AnalyzeSiteView() {
        setLayout(new BorderLayout(CTSpacing.SPACE_5, 0));
        setBackground(CTColors.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6));

        urlField = new CTTextField("URL do website");
        urlField.setPlaceholder("https://exemplo.pt");
        
        attestationCheck = new JCheckBox("Confirmo que tenho autorização para realizar esta análise neste website.");
        attestationCheck.setFont(CTTypography.body());
        attestationCheck.setForeground(CTColors.TEXT_PRIMARY);
        attestationCheck.setOpaque(false);
        attestationCheck.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        startButton = new CTButton("Iniciar análise", CTButton.Variant.PRIMARY);
        startButton.setButtonSize(CTButton.Size.LARGE);
        startButton.setEnabled(false);
        startButton.addActionListener(e -> startScan());

        validationPanel = new JPanel();
        validationPanel.setLayout(new BoxLayout(validationPanel, BoxLayout.Y_AXIS));
        validationPanel.setOpaque(false);

        providersPanel = new JPanel();
        providersPanel.setLayout(new BoxLayout(providersPanel, BoxLayout.Y_AXIS));
        providersPanel.setOpaque(false);

        profileCombo = new JComboBox<>(ScanProfile.values());
        profileCombo.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                     boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(value instanceof ScanProfile profile ? profile.displayName() : "");
                return this;
            }
        });
        profileCombo.setFont(CTTypography.body());
        profileCombo.setBackground(CTColors.BG_CARD);
        profileCombo.setForeground(CTColors.TEXT_PRIMARY);
        profileCombo.setPreferredSize(new Dimension(220, CTSpacing.INPUT_HEIGHT));

        providersSummary = Ui.muted("Nenhum fornecedor configurado");

        cardPanel.setOpaque(false);
        cardPanel.add(buildInputCard(), "input");
        cardPanel.add(buildProgressCard(), "progress");
        cardPanel.add(buildResultsCard(), "results");

        JPanel rail = buildRail();

        JPanel left = new JPanel(new BorderLayout(0, CTSpacing.SPACE_3));
        left.setOpaque(false);
        left.add(cardPanel, BorderLayout.CENTER);

        JPanel content = new ResponsiveSplit(left, rail);
        content.setOpaque(false);

        JScrollPane scroll = Ui.scroll(content);
        scroll.getViewport().setBackground(CTColors.BG_PRIMARY);
        add(scroll, BorderLayout.CENTER);

        urlField.getTextField().addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { updateValidation(); }
        });
        urlField.addActionListener(e -> updateValidation());
        attestationCheck.addActionListener(e -> updateValidation());
        profileCombo.addActionListener(e -> updateSummary());
        
        loadProviders();
        updateValidation();
        cardLayout.show(cardPanel, "input");
    }

    public void bind(ProjectUseCases projectUC, AssetUseCases assetUC, ScanUseCases scanUC,
                     FindingUseCases findingUC, SettingsUseCases settingsUC, CredentialStore credentialStore) {
        this.projectUC = projectUC;
        this.assetUC = assetUC;
        this.scanUC = scanUC;
        this.findingUC = findingUC;
        this.settingsUC = settingsUC;
        this.credentialStore = credentialStore;
        refresh();
    }

    public void setNavigator(Consumer<String> navigator) {
        this.navigator = navigator == null ? section -> {} : navigator;
    }

    public void setPrefilledUrl(String url) {
        if (url != null && !url.isBlank()) {
            urlField.setText(url);
            updateValidation();
        }
    }

    public void onShown() {
        refresh();
    }

    @Override
    public void refresh() {
        loadProviders();
        updateValidation();
        updateSummary();
    }

    private JPanel buildInputCard() {
        JPanel content = Ui.column();
        
        CTCard targetCard = card("Website a analisar", "Insira a URL do website a ser analisado.");
        targetCard.setContentLayout(new BoxLayout(targetCard.getContentPanel(), BoxLayout.Y_AXIS));
        targetCard.addContent(urlField);
        targetCard.addContent(Box.createVerticalStrut(CTSpacing.SPACE_3));
        targetCard.addContent(validationPanel);
        content.add(targetCard);

        content.add(Box.createVerticalStrut(CTSpacing.SPACE_4));

        CTCard attestationCard = card("Autorização", "Confirme que possui autorização para analisar este website.");
        attestationCard.setContentLayout(new BoxLayout(attestationCard.getContentPanel(), BoxLayout.Y_AXIS));
        attestationCard.addContent(attestationCheck);
        attestationCard.addContent(Box.createVerticalStrut(CTSpacing.SPACE_3));
        JLabel note = Ui.muted("Esta declaração é um atestado do utilizador. Não substitui autorização escrita para scans ativos.");
        attestationCard.addContent(note);
        content.add(attestationCard);

        content.add(Box.createVerticalStrut(CTSpacing.SPACE_4));

        CTCard configCard = card("Configuração", "Perfil de análise e fornecedores disponíveis.");
        configCard.setContentLayout(new BoxLayout(configCard.getContentPanel(), BoxLayout.Y_AXIS));
        configCard.addContent(Ui.label("Perfil", CTTypography.label(), CTColors.TEXT_SECONDARY));
        configCard.addContent(Box.createVerticalStrut(CTSpacing.SPACE_1));
        configCard.addContent(profileCombo);
        configCard.addContent(Box.createVerticalStrut(CTSpacing.SPACE_3));
        configCard.addContent(Ui.label("Fornecedores disponíveis", CTTypography.label(), CTColors.TEXT_SECONDARY));
        configCard.addContent(Box.createVerticalStrut(CTSpacing.SPACE_1));
        configCard.addContent(providersSummary);
        configCard.addContent(Box.createVerticalStrut(CTSpacing.SPACE_2));
        configCard.addContent(providersPanel);
        content.add(configCard);

        content.add(Box.createVerticalStrut(CTSpacing.SPACE_4));

        startButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(startButton);

        content.add(Box.createVerticalGlue());
        return wrapScroll(content);
    }

    private JPanel buildProgressCard() {
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        
        CTCard card = card("Análise em execução", "Aguarde enquanto os fornecedores respondem de forma independente.");
        card.setContentLayout(new BoxLayout(card.getContentPanel(), BoxLayout.Y_AXIS));
        
        // Centered scanning animation
        CTScanAnimation scanAnimation = new CTScanAnimation();
        scanAnimation.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel animationWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        animationWrapper.setOpaque(false);
        animationWrapper.add(scanAnimation);
        animationWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.addContent(animationWrapper);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_4));
        
        progressTitle = Ui.label("A preparar análise", CTTypography.headingSm(), CTColors.TEXT_PRIMARY);
        progressTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        progressMessage = Ui.muted("A contactar fornecedores configurados…");
        progressMessage.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.addContent(progressTitle);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_1));
        card.addContent(progressMessage);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_4));
        
        // Target being analyzed
        JLabel targetLabel = Ui.muted("Alvo: —");
        targetLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        targetLabel.setName("targetLabel");
        card.addContent(targetLabel);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_4));
        
        progressRows = new JPanel();
        progressRows.setLayout(new BoxLayout(progressRows, BoxLayout.Y_AXIS));
        progressRows.setOpaque(false);
        progressRows.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.addContent(progressRows);
        
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_4));
        
        // Centered back button
        JPanel backRow = new JPanel(new FlowLayout(FlowLayout.CENTER, CTSpacing.SPACE_2, 0));
        backRow.setOpaque(false);
        backRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        CTButton backButton = new CTButton("Voltar", CTButton.Variant.SECONDARY);
        backButton.setButtonSize(CTButton.Size.COMPACT);
        backButton.addActionListener(e -> {
            running = false;
            cardLayout.show(cardPanel, "input");
            startButton.setEnabled(true);
        });
        backRow.add(backButton);
        card.addContent(backRow);
        
        content.add(card);
        
        // Store reference to animation for start/stop control
        this.scanAnimation = scanAnimation;
        
        return wrapScroll(content);
    }

    private JPanel buildResultsCard() {
        resultsPanel = Ui.column();
        resultsPanel.setOpaque(false);
        
        CTCard summary = card("Resultados", "Findings associados ao ativo analisado.");
        summary.setContentLayout(new BorderLayout());
        resultCount = Ui.label("—", CTTypography.display(), CTColors.TEXT_PRIMARY);
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(resultCount, BorderLayout.WEST);
        CTButton openAll = new CTButton("Ver todas", CTButton.Variant.GHOST);
        openAll.addActionListener(e -> navigator.accept("vulnerabilities"));
        head.add(openAll, BorderLayout.EAST);
        summary.getContentPanel().add(head, BorderLayout.NORTH);

        findingsModel = new DefaultTableModel(new String[]{"Severidade", "Título", "Estado"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        CTTable findingsTable = new CTTable(findingsModel);
        findingsTable.configureColumns(90, 360, 120);
        findingsTable.setColumnRenderer(0, new CTTable.BadgeCellRenderer());
        findingsTable.setColumnRenderer(2, new CTTable.BadgeCellRenderer());
        findingsContainer = new CTTableContainer(findingsTable);
        findingsContainer.setEmptyState(new CTEmptyState("shield", "Ainda sem resultados",
            "Execute uma análise para obter findings."));
        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setOpaque(false);
        tableWrap.setPreferredSize(new Dimension(500, 230));
        tableWrap.add(findingsContainer, BorderLayout.CENTER);

        resultsPanel.add(summary);
        resultsPanel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        resultsPanel.add(tableWrap);
        
        // Centered back button on results screen
        JPanel backRow = new JPanel(new FlowLayout(FlowLayout.CENTER, CTSpacing.SPACE_2, 0));
        backRow.setOpaque(false);
        CTButton backButton = new CTButton("Voltar", CTButton.Variant.SECONDARY);
        backButton.setButtonSize(CTButton.Size.COMPACT);
        backButton.addActionListener(e -> {
            cardLayout.show(cardPanel, "input");
            startButton.setEnabled(true);
        });
        backRow.add(backButton);
        resultsPanel.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
        resultsPanel.add(backRow);
        
        resultsPanel.add(Box.createVerticalGlue());
        return wrapScroll(resultsPanel);
    }

    private JPanel wrapScroll(JPanel content) {
        JScrollPane scroll = Ui.scroll(content);
        scroll.getViewport().setBackground(CTColors.BG_PRIMARY);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private CTCard card(String title, String subtitle) {
        CTCard card = new CTCard(title);
        card.setSubtitle(subtitle);
        card.getContentPanel().setBorder(BorderFactory.createEmptyBorder(
            CTSpacing.SPACE_2, CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4));
        return card;
    }

    private void updateValidation() {
        validationPanel.removeAll();
        String value = urlField.getText();
        
        var validation = targetValidator.validate(value);
        boolean validUrl = validation != null && validation.valid();
        boolean attested = attestationCheck.isSelected();
        List<String> selected = selectedProviders();
        
        validationPanel.add(check("URL válida (HTTP/HTTPS)", validUrl));
        validationPanel.add(check("Autorização atestada", attested));
        validationPanel.add(check(selected.isEmpty() ? "Nenhum fornecedor selecionado" : selected.size() + " fornecedor(es) selecionado(s)", !selected.isEmpty()));
        
        if (!validUrl && value != null && !value.isBlank()) {
            urlField.setError(validation.errorMessage() != null ? validation.errorMessage() : "URL inválida.");
        } else {
            urlField.clearError();
        }
        
        boolean canStart = validUrl && attested && !running;
        startButton.setEnabled(canStart);
        if (canStart) {
            startButton.setToolTipText(selected.isEmpty() ? "Nenhum fornecedor configurado — será exibida uma mensagem ao iniciar" : null);
        } else if (!validUrl) {
            startButton.setToolTipText("URL inválida.");
        } else if (!attested) {
            startButton.setToolTipText("É necessário atestar a autorização.");
        } else {
            startButton.setToolTipText("Preencha todos os requisitos para iniciar.");
        }
        
        revalidate();
        repaint();
    }

    private JPanel check(String text, boolean ok) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
        row.setOpaque(false);
        JLabel icon = new JLabel(CTIcon.load(ok ? "check-circle" : "alert-circle", 15,
            ok ? CTColors.STATUS_SUCCESS : CTColors.STATUS_MEDIUM));
        JLabel label = Ui.label(text, CTTypography.bodySm(), ok ? CTColors.TEXT_PRIMARY : CTColors.TEXT_SECONDARY);
        row.add(icon);
        row.add(label);
        return row;
    }

    private void loadProviders() {
        providersPanel.removeAll();
        providerChecks.clear();
        providerConfigs.clear();
        if (settingsUC != null) {
            try {
                providerConfigs.addAll(settingsUC.listProviderConfigs());
            } catch (RuntimeException ignored) {
                providerConfigs.clear();
            }
        }
        Map<String, ProviderConfig> byId = new LinkedHashMap<>();
        for (ProviderConfig config : providerConfigs) byId.put(config.providerId(), config);
        
        int availableCount = 0;
        for (String id : List.of("vulnradar", "shodan", "guardr")) {
            ProviderConfig config = byId.get(id);
            boolean hasKeyInDb = config != null && config.apiKeyEncrypted() != null
                && !config.apiKeyEncrypted().isBlank() && !"[ENCRYPTED]".equals(config.apiKeyEncrypted());
            boolean encrypted = config != null && "[ENCRYPTED]".equals(config.apiKeyEncrypted());
            boolean enabled = config != null && config.enabled();
            
            // Check actual credential store and provider registry for real availability
            boolean credentialExists = credentialStore != null && credentialStore.exists(id);
            boolean providerRegistered = credentialStore != null && settingsUC != null;
            // Note: providerRegistry is not directly accessible here, but we can infer from credential existence
            
            boolean available = enabled && (credentialExists || encrypted);
            
            JCheckBox check = new JCheckBox(providerName(id));
            check.setFont(CTTypography.body());
            check.setForeground(CTColors.TEXT_PRIMARY);
            check.setOpaque(false);
            check.setSelected(available);
            check.setEnabled(available && !"guardr".equals(id));
            String tooltip = "guardr".equals(id) ? "Termos de utilização pendentes."
                : available ? null : "Fornecedor não configurado. Configure em Configurações.";
            check.setToolTipText(tooltip);
            check.addActionListener(e -> { updateValidation(); updateSummary(); });
            providerChecks.put(id, check);
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_1, 0, CTSpacing.SPACE_1, 0));
            row.add(check, BorderLayout.WEST);
            String statusText;
            if ("guardr".equals(id)) {
                statusText = credentialExists ? "Termos pendentes · Chave guardada" : "Termos pendentes";
            } else {
                statusText = available ? "Configurado" : "Não configurado";
            }
            JLabel status = Ui.muted(statusText);
            row.add(status, BorderLayout.EAST);
            providersPanel.add(row);
            if (available) availableCount++;
        }
        providersPanel.revalidate();
        providersPanel.repaint();
        updateSummary();
    }

    private void updateSummary() {
        List<String> selected = selectedProviders();
        providersSummary.setText(selected.isEmpty() 
            ? "Nenhum fornecedor selecionado" 
            : selected.size() + " selecionado(s): " + String.join(", ", selected.stream().map(this::providerName).toList()));
    }

    private List<String> selectedProviders() {
        List<String> providers = new ArrayList<>();
        providerChecks.forEach((id, check) -> {
            if (check.isSelected() && check.isEnabled()) providers.add(id);
        });
        return providers;
    }

    private void startScan() {
        if (running || scanUC == null) return;
        List<String> providers = selectedProviders();
        ScanProfile profile = profileCombo.getSelectedItem() instanceof ScanProfile selected
            ? selected : ScanProfile.STANDARD;
        
        if (providers.isEmpty()) {
            // No providers configured - show message and offer navigation to Settings
            cardLayout.show(cardPanel, "progress");
            progressTitle.setText("Nenhum fornecedor configurado");
            progressMessage.setText("Não há fornecedores de análise configurados e ativados. Configure pelo menos um fornecedor em Configurações para prosseguir.");
            progressRows.removeAll();
            
            JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, CTSpacing.SPACE_2, 0));
            actionRow.setOpaque(false);
            CTButton settingsButton = new CTButton("Abrir Configurações", CTButton.Variant.PRIMARY);
            settingsButton.setButtonSize(CTButton.Size.COMPACT);
            settingsButton.addActionListener(e -> {
                navigator.accept("settings");
                cardLayout.show(cardPanel, "input");
            });
            actionRow.add(settingsButton);
            progressRows.add(actionRow);
            progressRows.revalidate();
            progressRows.repaint();
            startButton.setEnabled(true);
            return;
        }
        
        running = true;
        
        // Update target label with URL being analyzed
        JLabel targetLabel = (JLabel) SwingUtilities.getAncestorOfClass(JPanel.class, progressTitle).getComponent(0);
        // Find the target label by name
        for (Component comp : ((JPanel) SwingUtilities.getAncestorOfClass(JPanel.class, progressTitle)).getComponents()) {
            if (comp instanceof JLabel && "targetLabel".equals(comp.getName())) {
                ((JLabel) comp).setText("Alvo: " + urlField.getText());
                break;
            }
        }
        
        cardLayout.show(cardPanel, "progress");
        progressTitle.setText("Análise em execução");
        progressMessage.setText("A contactar fornecedores…");
        progressRows.removeAll();
        
        // Start animation
        if (scanAnimation != null) {
            scanAnimation.start();
        }
        
        Map<String, CTProgressRow> rows = new LinkedHashMap<>();
        for (String provider : providers) {
            CTProgressRow row = new CTProgressRow(providerName(provider));
            row.setStatus("A aguardar", CTBadge.Variant.NEUTRAL);
            row.setDetail("A preparar pedido…");
            row.setProgress(null);
            rows.put(provider, row);
            progressRows.add(row);
        }
        progressRows.revalidate();
        progressRows.repaint();
        startButton.setEnabled(false);

        CompletableFuture<Scan> future;
        try {
            future = scanUC.startPassiveScanFromUrl(urlField.getText(), providers, profile, ScanTrigger.MANUAL);
        } catch (RuntimeException ex) {
            if (scanAnimation != null) scanAnimation.stop();
            finishWithError(rows, ex.getMessage());
            return;
        }
        
        future.whenComplete((scan, error) -> SwingUtilities.invokeLater(() -> {
            running = false;
            if (scanAnimation != null) scanAnimation.stop();
            if (error != null) {
                finishWithError(rows, error.getMessage());
                return;
            }
            lastScan = scan;
            
            // Set matchedAsset from the scan's asset ID
            if (scan != null && assetUC != null) {
                assetUC.getAsset(scan.assetId()).ifPresent(asset -> {
                    matchedAsset = asset;
                });
            }
            
            // Load provider-specific results
            loadProviderResults(scan, rows);
            
            boolean partial = scan != null && scan.status() == Scan.ScanStatus.PARTIAL;
            progressTitle.setText(partial ? "Análise parcial" : "Análise concluída");
            progressMessage.setText("Fornecedores que falharam não invalidam os resultados dos restantes.");
            cardLayout.show(cardPanel, "results");
            loadResults();
        }));
    }

    private void finishWithError(Map<String, CTProgressRow> rows, String message) {
        running = false;
        if (scanAnimation != null) scanAnimation.stop();
        progressTitle.setText("Não foi possível iniciar a análise");
        progressMessage.setText(message == null || message.isBlank() ? "Verifique a configuração e tente novamente."
            : message);
        for (CTProgressRow row : rows.values()) {
            row.hideProgress();
            row.setStatus("Falhou", CTBadge.Variant.CRITICAL);
            row.setDetail("Nenhuma resposta obtida.");
        }
        startButton.setEnabled(true);
    }

    private void loadProviderResults(Scan scan, Map<String, CTProgressRow> rows) {
        if (scan == null || scanUC == null) return;
        
        for (Map.Entry<String, CTProgressRow> entry : rows.entrySet()) {
            String providerId = entry.getKey();
            CTProgressRow row = entry.getValue();
            
            try {
                Optional<com.cybertrace.core.domain.ScanResult> scanResultOpt = scanUC.getScanResult(scan.id(), providerId);
                if (scanResultOpt.isPresent()) {
                    com.cybertrace.core.domain.ScanResult sr = scanResultOpt.get();
                    switch (sr.status()) {
                        case COMPLETED -> {
                            row.hideProgress();
                            row.setStatus("Concluído", CTBadge.Variant.SUCCESS);
                            int findingCount = 0;
                            try {
                                if (sr.findingsJson() != null && !sr.findingsJson().isBlank()) {
                                    var findings = new com.fasterxml.jackson.databind.ObjectMapper().readValue(sr.findingsJson(),
                                        new com.fasterxml.jackson.core.type.TypeReference<List<com.cybertrace.integration.provider.ProviderClient.ProviderFinding>>() {});
                                    findingCount = findings.size();
                                }
                            } catch (Exception ignored) {}
                            row.setDetail(findingCount + " finding(s) encontrado(s)");
                        }
                        case FAILED -> {
                            row.hideProgress();
                            row.setStatus("Falhou", CTBadge.Variant.CRITICAL);
                            row.setDetail(sr.error() != null ? sr.error() : "Erro desconhecido");
                        }
                        case QUOTA_EXCEEDED -> {
                            row.hideProgress();
                            row.setStatus("Quota excedida", CTBadge.Variant.WARNING);
                            row.setDetail("Limite de consultas atingido");
                        }
                        case RUNNING, PENDING -> {
                            row.setStatus("Em andamento", CTBadge.Variant.MEDIUM);
                            row.setDetail("A aguardar resultado...");
                        }
                        default -> {
                            row.hideProgress();
                            row.setStatus("Desconhecido", CTBadge.Variant.NEUTRAL);
                            row.setDetail("Estado não reconhecido");
                        }
                    }
                } else {
                    row.hideProgress();
                    row.setStatus("Sem resultado", CTBadge.Variant.NEUTRAL);
                    row.setDetail("Nenhum resultado registrado");
                }
            } catch (Exception ex) {
                row.hideProgress();
                row.setStatus("Erro", CTBadge.Variant.CRITICAL);
                row.setDetail("Erro ao carregar resultado: " + ex.getMessage());
            }
        }
        
        // Update overall status message based on results
        long completed = rows.values().stream().filter(r -> "Concluído".equals(r.getStatusText())).count();
        long failed = rows.values().stream().filter(r -> "Falhou".equals(r.getStatusText())).count();
        long quota = rows.values().stream().filter(r -> "Quota excedida".equals(r.getStatusText())).count();
        
        if (failed > 0 && completed == 0) {
            progressTitle.setText("Análise falhou");
            progressMessage.setText("Todos os fornecedores falharam. Verifique as configurações.");
        } else if (failed > 0) {
            progressTitle.setText("Análise parcial");
            progressMessage.setText(String.format("%d concluído(s), %d falhou(ram), %d com quota excedida.", completed, failed, quota));
        } else {
            progressTitle.setText("Análise concluída");
            progressMessage.setText("Todos os fornecedores responderam com sucesso.");
        }
    }

    private void loadResults() {
        if (matchedAsset == null || findingUC == null) {
            findingsModel.setRowCount(0);
            resultCount.setText("—");
            findingsContainer.showEmpty();
            return;
        }
        try {
            List<Finding> findings = findingUC.getFindingsByAsset(matchedAsset.id());
            resultCount.setText(String.valueOf(findings.size()));
            findingsModel.setRowCount(0);
            for (Finding finding : findings.stream()
                .sorted(Comparator.comparingInt(f -> severityOrder(f.severity())))
                .limit(20).toList()) {
                findingsModel.addRow(new Object[]{severityLabel(finding.severity()), finding.title(),
                    statusLabel(finding.status())});
            }
            if (findings.isEmpty()) findingsContainer.showEmpty();
            else findingsContainer.showTable();
        } catch (RuntimeException ex) {
            findingsContainer.showError();
        }
    }

    private static List<String> lines(String value, List<String> fallback) {
        if (value == null || value.isBlank()) return fallback;
        return Arrays.stream(value.split("\\R")).map(String::trim).filter(s -> !s.isBlank()).toList();
    }

    private static boolean sameTarget(String registered, String input) {
        if (registered == null || input == null) return false;
        String a = registered.strip().toLowerCase(Locale.ROOT).replaceAll("/+$", "");
        String b = input.strip().toLowerCase(Locale.ROOT).replaceAll("/+$", "");
        if (a.equals(b)) return true;
        try {
            java.net.URI left = java.net.URI.create(a);
            java.net.URI right = java.net.URI.create(b);
            return left.getHost() != null && left.getHost().equalsIgnoreCase(right.getHost());
        } catch (RuntimeException ex) {
            return false;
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

    private static String severityLabel(Finding.Severity severity) {
        return switch (severity) {
            case CRITICAL -> "Crítica";
            case HIGH -> "Alta";
            case MEDIUM -> "Média";
            case LOW -> "Baixa";
            case INFO -> "Info";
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

    private String providerName(String id) {
        return switch (id) {
            case "vulnradar" -> "VulnRadar";
            case "shodan" -> "Shodan";
            case "guardr" -> "Guardr";
            default -> id;
        };
    }

    private JPanel buildRail() {
        CTCard rail = new CTCard("Resumo");
        rail.setContentLayout(new BoxLayout(rail.getContentPanel(), BoxLayout.Y_AXIS));
        rail.getContentPanel().setBorder(BorderFactory.createEmptyBorder(
            CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4));
        JLabel title = Ui.label("Resumo da análise", CTTypography.headingSm(), CTColors.TEXT_PRIMARY);
        JLabel subtitle = Ui.muted("Configure a análise à esquerda");
        rail.addContent(title);
        rail.addContent(Box.createVerticalStrut(CTSpacing.SPACE_1));
        rail.addContent(subtitle);
        rail.addContent(Box.createVerticalStrut(CTSpacing.SPACE_4));
        rail.addContent(providersSummary);
        rail.addContent(Box.createVerticalStrut(CTSpacing.SPACE_4));
        JLabel immutable = Ui.muted("Análise passiva. Sem scanner local.");
        immutable.setAlignmentX(Component.LEFT_ALIGNMENT);
        rail.addContent(immutable);
        rail.setPreferredSize(new Dimension(300, 300));
        return rail;
    }

    private static final class ResponsiveSplit extends JPanel {
        private final Component main;
        private final Component side;
        private boolean stacked;

        ResponsiveSplit(Component main, Component side) {
            this.main = main;
            this.side = side;
            setOpaque(false);
            addComponentListener(new ComponentAdapter() {
                @Override public void componentResized(ComponentEvent e) { relayout(); }
            });
            relayout();
        }

        private void relayout() {
            boolean shouldStack = getWidth() > 0 && getWidth() < 980;
            if (shouldStack == stacked && getComponentCount() == 2) return;
            stacked = shouldStack;
            removeAll();
            if (stacked) {
                setLayout(new GridBagLayout());
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.gridx = 0;
                gbc.weightx = 1;
                gbc.fill = GridBagConstraints.BOTH;
                gbc.gridy = 0;
                gbc.weighty = 1;
                add(main, gbc);
                gbc.gridy = 1;
                gbc.weighty = 0;
                gbc.insets = new Insets(CTSpacing.SPACE_4, 0, 0, 0);
                add(side, gbc);
            } else {
                setLayout(new BorderLayout(CTSpacing.SPACE_5, 0));
                add(main, BorderLayout.CENTER);
                add(side, BorderLayout.EAST);
            }
            revalidate();
            repaint();
        }
    }
}