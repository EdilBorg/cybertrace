package com.cybertrace.ui.view;

import com.cybertrace.application.usecase.*;
import com.cybertrace.core.domain.*;
import com.cybertrace.core.exception.ValidationException;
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
    private final CardLayout stepCards = new CardLayout();
    private final JPanel stepPanel = new JPanel(stepCards);
    private final CTStepper stepper = new CTStepper("Alvo e âmbito", "Confirmação", "Execução", "Resultados");
    private final CTTextField urlField;
    private final JPanel validationList;
    private final JPanel authPanel;
    private final JLabel authStatus;
    private final JLabel authDetail;
    private final CTButton registerAuth;
    private final CTTextField allowedPaths;
    private final CTTextField excludedPaths;
    private final JPanel providersPanel;
    private final JComboBox<ScanProfile> profileCombo;
    private final JLabel summaryUrl;
    private final JLabel summaryAuth;
    private final JLabel summaryScope;
    private final JLabel summaryProviders;
    private final JLabel summaryProfile;
    private JLabel executionTitle;
    private JLabel executionMessage;
    private JPanel progressRows;
    private JPanel resultsPanel;
    private JLabel resultCount;
    private DefaultTableModel findingsModel;
    private CTTableContainer findingsContainer;
    private final JLabel railTitle;
    private final JLabel railSubtitle;
    private final CTButton backButton;
    private final CTButton nextButton;
    private final Map<String, JCheckBox> providerChecks = new LinkedHashMap<>();

    private ProjectUseCases projectUC;
    private AssetUseCases assetUC;
    private AuthorizationUseCases authUC;
    private ScanUseCases scanUC;
    private FindingUseCases findingUC;
    private SettingsUseCases settingsUC;
    private Consumer<String> navigator = section -> {};

    private Asset matchedAsset;
    private Authorization matchedAuthorization;
    private int step;
    private boolean running;
    private Scan lastScan;
    private final List<ProviderConfig> providerConfigs = new ArrayList<>();

    public AnalyzeSiteView() {
        setLayout(new BorderLayout(CTSpacing.SPACE_5, 0));
        setBackground(CTColors.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6));

        urlField = new CTTextField("URL do website");
        urlField.setPlaceholder("https://exemplo.pt");
        validationList = new JPanel();
        validationList.setLayout(new BoxLayout(validationList, BoxLayout.Y_AXIS));
        validationList.setOpaque(false);

        authStatus = Ui.label("Sem website selecionado", CTTypography.headingSm(), CTColors.TEXT_SECONDARY);
        authDetail = Ui.muted("Introduza um URL registado em Sites.");
        authPanel = new JPanel();
        authPanel.setLayout(new BoxLayout(authPanel, BoxLayout.Y_AXIS));
        authPanel.setOpaque(false);
        authPanel.add(authStatus);
        authPanel.add(Box.createVerticalStrut(CTSpacing.SPACE_1));
        authPanel.add(authDetail);
        authPanel.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
        registerAuth = new CTButton("Registar autorização", CTButton.Variant.SECONDARY);
        registerAuth.setButtonSize(CTButton.Size.COMPACT);
        registerAuth.setEnabled(false);
        registerAuth.setToolTipText("Adicione primeiro o website em Sites.");
        registerAuth.addActionListener(e -> openAuthorizationDialog());
        authPanel.add(registerAuth);

        allowedPaths = new CTTextField("Paths permitidos (um por linha)");
        allowedPaths.setPlaceholder("/\n/blog");
        allowedPaths.getTextField().setToolTipText("Um path por linha.");
        excludedPaths = new CTTextField("Paths excluídos (regex)");
        excludedPaths.setPlaceholder("/admin/.*");
        excludedPaths.getTextField().setToolTipText("Uma expressão regular por linha.");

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

        stepPanel.setOpaque(false);
        stepPanel.add(buildTargetStep(), "0");
        stepPanel.add(buildConfirmStep(), "1");
        stepPanel.add(buildExecutionStep(), "2");
        stepPanel.add(buildResultsStep(), "3");

        summaryUrl = summaryValue();
        summaryAuth = summaryValue();
        summaryScope = summaryValue();
        summaryProviders = summaryValue();
        summaryProfile = summaryValue();
        railTitle = Ui.label("Resumo da análise", CTTypography.headingSm(), CTColors.TEXT_PRIMARY);
        railSubtitle = Ui.muted("Sem website selecionado");
        CTCard rail = new CTCard();
        rail.setContentLayout(new BoxLayout(rail.getContentPanel(), BoxLayout.Y_AXIS));
        rail.getContentPanel().setBorder(BorderFactory.createEmptyBorder(
            CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4));
        rail.addContent(railTitle);
        rail.addContent(Box.createVerticalStrut(CTSpacing.SPACE_1));
        rail.addContent(railSubtitle);
        rail.addContent(Box.createVerticalStrut(CTSpacing.SPACE_4));
        rail.addContent(summaryLine("Website", summaryUrl));
        rail.addContent(summaryLine("Autorização", summaryAuth));
        rail.addContent(summaryLine("Âmbito", summaryScope));
        rail.addContent(summaryLine("Fornecedores", summaryProviders));
        rail.addContent(summaryLine("Perfil", summaryProfile));
        rail.addContent(Box.createVerticalStrut(CTSpacing.SPACE_4));
        JLabel immutable = Ui.muted("Análise passiva. Sem scanner local.");
        immutable.setAlignmentX(Component.LEFT_ALIGNMENT);
        rail.addContent(immutable);
        rail.setPreferredSize(new Dimension(300, 420));

        backButton = new CTButton("Voltar", CTButton.Variant.SECONDARY);
        backButton.setEnabled(false);
        backButton.addActionListener(e -> setStep(step - 1));
        nextButton = new CTButton("Continuar", CTButton.Variant.PRIMARY);
        nextButton.addActionListener(e -> {
            if (step == 0) {
                setStep(1);
            } else if (step == 1) {
                startScan();
            }
        });

        JPanel navigation = new JPanel(new BorderLayout());
        navigation.setOpaque(false);
        navigation.setBorder(BorderFactory.createEmptyBorder(BOTTOM_GAP, 0, 0, 0));
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, CTSpacing.SPACE_2, 0));
        right.setOpaque(false);
        right.add(backButton);
        right.add(nextButton);
        navigation.add(right, BorderLayout.EAST);

        JPanel left = new JPanel(new BorderLayout(0, CTSpacing.SPACE_3));
        left.setOpaque(false);
        left.add(stepper, BorderLayout.NORTH);
        left.add(stepPanel, BorderLayout.CENTER);
        left.add(navigation, BorderLayout.SOUTH);

        JPanel content = new ResponsiveSplit(left, rail);
        content.setOpaque(false);

        JScrollPane scroll = Ui.scroll(content);
        scroll.getViewport().setBackground(CTColors.BG_PRIMARY);
        add(scroll, BorderLayout.CENTER);

        urlField.getTextField().addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { updateUrlState(); }
        });
        urlField.addActionListener(e -> updateUrlState());
        profileCombo.addActionListener(e -> updateSummary());
        setStep(0);
        refresh();
    }

    public void bind(ProjectUseCases projectUC, AssetUseCases assetUC, AuthorizationUseCases authUC,
                     ScanUseCases scanUC, FindingUseCases findingUC, SettingsUseCases settingsUC) {
        this.projectUC = projectUC;
        this.assetUC = assetUC;
        this.authUC = authUC;
        this.scanUC = scanUC;
        this.findingUC = findingUC;
        this.settingsUC = settingsUC;
        refresh();
    }

    public void setNavigator(Consumer<String> navigator) {
        this.navigator = navigator == null ? section -> {} : navigator;
    }

    public void onShown() {
        refresh();
    }

    @Override
    public void refresh() {
        loadProviders();
        if (matchedAsset != null) {
            matchAsset(urlField.getText(), false);
        }
        updateSummary();
    }

    private JPanel buildTargetStep() {
        JPanel content = Ui.column();
        CTCard targetCard = card("Website a analisar", "Apenas websites HTTPS com autorização válida.");
        targetCard.setContentLayout(new BoxLayout(targetCard.getContentPanel(), BoxLayout.Y_AXIS));
        targetCard.addContent(urlField);
        targetCard.addContent(Box.createVerticalStrut(CTSpacing.SPACE_3));
        targetCard.addContent(validationList);

        CTCard authCard = card("Autorização", "A verificação é feita antes de qualquer chamada externa.");
        authCard.setContentLayout(new BoxLayout(authCard.getContentPanel(), BoxLayout.Y_AXIS));
        authCard.addContent(authPanel);

        CTCard scopeCard = card("Âmbito da análise",
            "O âmbito efetivo é o registado na autorização. A edição será ativada quando o scan aceitar scope explícito.");
        scopeCard.setContentLayout(new GridBagLayout());
        JPanel scopeFields = new JPanel(new GridLayout(1, 2, CTSpacing.SPACE_4, 0));
        scopeFields.setOpaque(false);
        JPanel allowed = Ui.column();
        allowed.add(Ui.label("Permitidos:", CTTypography.label(), CTColors.TEXT_SECONDARY));
        allowed.add(Box.createVerticalStrut(CTSpacing.SPACE_1));
        allowed.add(allowedPaths);
        JPanel excluded = Ui.column();
        excluded.add(Ui.label("Excluídos:", CTTypography.label(), CTColors.TEXT_SECONDARY));
        excluded.add(Box.createVerticalStrut(CTSpacing.SPACE_1));
        excluded.add(excludedPaths);
        scopeFields.add(allowed);
        scopeFields.add(excluded);
        allowedPaths.setEnabled(false);
        excludedPaths.setEnabled(false);
        allowedPaths.setToolTipText("O scope efetivo é o da autorização registada.");
        excludedPaths.setToolTipText("O scope efetivo é o da autorização registada.");
        scopeCard.addContent(scopeFields);

        content.add(targetCard);
        content.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        content.add(authCard);
        content.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        content.add(scopeCard);
        content.add(Box.createVerticalGlue());
        return wrapScroll(content);
    }

    private JPanel buildConfirmStep() {
        JPanel content = Ui.column();
        CTCard card = card("Confirmar análise", "Revise os fornecedores e o perfil antes de iniciar.");
        card.setContentLayout(new BoxLayout(card.getContentPanel(), BoxLayout.Y_AXIS));
        JLabel providersTitle = Ui.label("Fornecedores", CTTypography.label(), CTColors.TEXT_SECONDARY);
        card.addContent(providersTitle);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_2));
        card.addContent(providersPanel);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_4));
        JLabel profileTitle = Ui.label("Perfil", CTTypography.label(), CTColors.TEXT_SECONDARY);
        card.addContent(profileTitle);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_2));
        card.addContent(profileCombo);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_4));
        JLabel note = Ui.muted("Ao iniciar, confirma que possui autorização para analisar este website. "
            + "A análise é passiva e não executa scanners locais.");
        card.addContent(note);
        content.add(card);
        content.add(Box.createVerticalGlue());
        return wrapScroll(content);
    }

    private JPanel buildExecutionStep() {
        JPanel content = Ui.column();
        CTCard card = card("Execução", "A chamada aos fornecedores pode demorar alguns minutos.");
        card.setContentLayout(new BoxLayout(card.getContentPanel(), BoxLayout.Y_AXIS));
        executionTitle = Ui.label("A preparar análise", CTTypography.headingSm(), CTColors.TEXT_PRIMARY);
        executionMessage = Ui.muted("Aguarde enquanto os fornecedores configurados respondem.");
        card.addContent(executionTitle);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_1));
        card.addContent(executionMessage);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_4));
        progressRows = new JPanel();
        progressRows.setLayout(new BoxLayout(progressRows, BoxLayout.Y_AXIS));
        progressRows.setOpaque(false);
        card.addContent(progressRows);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_4));
        CTButton viewResults = new CTButton("Ver resultados", CTButton.Variant.SECONDARY);
        viewResults.addActionListener(e -> setStep(3));
        card.addContent(viewResults);
        content.add(card);
        content.add(Box.createVerticalGlue());
        return wrapScroll(content);
    }

    private JPanel buildResultsStep() {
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

    private void updateUrlState() {
        matchAsset(urlField.getText(), true);
        updateValidation();
        updateSummary();
    }

    private void matchAsset(String value, boolean showErrors) {
        matchedAsset = null;
        matchedAuthorization = null;
        if (projectUC == null || assetUC == null || value == null || value.isBlank()) {
            updateValidation();
            return;
        }
        try {
            for (Project project : projectUC.list()) {
                for (Asset asset : assetUC.listAssets(project.id())) {
                    if (sameTarget(asset.value(), value)) {
                        matchedAsset = asset;
                        break;
                    }
                }
                if (matchedAsset != null) break;
            }
            if (matchedAsset != null && authUC != null) {
                matchedAuthorization = authUC.getAuthorization(matchedAsset.id()).orElse(null);
            }
        } catch (RuntimeException ex) {
            if (showErrors) urlField.setError("Não foi possível consultar os websites registados.");
        }
        updateValidation();
    }

    private void updateValidation() {
        validationList.removeAll();
        String value = urlField.getText();
        boolean https = value != null && value.toLowerCase(Locale.ROOT).startsWith("https://");
        boolean publicTarget = isValidHttpsUrl(value);
        boolean registered = matchedAsset != null;
        boolean authorized = matchedAuthorization != null && !matchedAuthorization.isExpired();

        validationList.add(check("URL HTTPS válido", https));
        validationList.add(check("Alvo público permitido", publicTarget));
        validationList.add(check("Website registado", registered));
        validationList.add(check("Autorização válida", authorized));

        if (https && !publicTarget) {
            urlField.setError("O alvo deve ser público. Endereços locais ou privados são bloqueados.");
        } else if (https && !registered && value != null && !value.isBlank()) {
            urlField.setError("Website não registado. Adicione-o em Sites antes de analisar.");
        } else {
            urlField.clearError();
        }

        authStatus.setText(authorized ? "Autorização válida" : matchedAuthorization != null ? "Autorização expirada"
            : registered ? "Sem autorização" : "Sem website selecionado");
        authStatus.setForeground(authorized ? CTColors.STATUS_SUCCESS
            : matchedAuthorization != null ? CTColors.STATUS_CRITICAL : CTColors.TEXT_SECONDARY);
        authDetail.setText(matchedAuthorization == null
            ? (registered ? "É necessária uma autorização registada para este website."
                : "Introduza um URL registado em Sites.")
            : "Autorizado por " + matchedAuthorization.authorizedBy() + " · "
                + (matchedAuthorization.expiresAt() == null ? "sem expiração"
                : "expira em " + Ui.DATE_TIME.format(Instant.ofEpochMilli(matchedAuthorization.expiresAt()))));
        registerAuth.setEnabled(registered && matchedAuthorization == null);
        registerAuth.setToolTipText(registered ? null : "Adicione primeiro o website em Sites.");
        nextButton.setEnabled(step != 0 || (https && publicTarget && registered && authorized));
        nextButton.setToolTipText(nextButton.isEnabled() ? null
            : "É necessário um website registado com autorização válida.");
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
        for (String id : List.of("vulnradar", "shodan", "guardr")) {
            ProviderConfig config = byId.get(id);
            boolean hasKey = config != null && config.apiKeyEncrypted() != null
                && !config.apiKeyEncrypted().isBlank() && !"[ENCRYPTED]".equals(config.apiKeyEncrypted());
            boolean encrypted = config != null && "[ENCRYPTED]".equals(config.apiKeyEncrypted());
            boolean available = config != null && config.enabled() && (hasKey || encrypted);
            JCheckBox check = new JCheckBox(providerName(id));
            check.setFont(CTTypography.body());
            check.setForeground(CTColors.TEXT_PRIMARY);
            check.setOpaque(false);
            check.setSelected(available);
            check.setEnabled(available && !"guardr".equals(id));
            check.setToolTipText("guardr".equals(id) ? "Termos de utilização pendentes."
                : available ? null : "Fornecedor não configurado. Configure em Configurações.");
            check.addActionListener(e -> updateSummary());
            providerChecks.put(id, check);
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_1, 0, CTSpacing.SPACE_1, 0));
            row.add(check, BorderLayout.WEST);
            JLabel status = Ui.muted("guardr".equals(id) ? "Termos pendentes"
                : available ? "Configurado" : "Não configurado");
            row.add(status, BorderLayout.EAST);
            providersPanel.add(row);
        }
        providersPanel.revalidate();
        providersPanel.repaint();
        updateSummary();
    }

    private void updateSummary() {
        summaryUrl.setText(matchedAsset == null ? "—" : matchedAsset.value());
        summaryAuth.setText(matchedAuthorization == null ? "Sem autorização"
            : matchedAuthorization.isExpired() ? "Expirada" : "Válida");
        summaryScope.setText(matchedAuthorization == null ? "—" : "Definido na autorização");
        List<String> selected = selectedProviders();
        summaryProviders.setText(selected.isEmpty() ? "—" : String.join(", ", selected.stream()
            .map(this::providerName).toList()));
        summaryProfile.setText(profileCombo.getSelectedItem() instanceof ScanProfile profile
            ? profile.displayName() : "—");
        railSubtitle.setText(matchedAsset == null ? "Sem website selecionado" : matchedAsset.value());
        if (step == 0) {
            updateValidation();
        }
    }

    private List<String> selectedProviders() {
        List<String> providers = new ArrayList<>();
        providerChecks.forEach((id, check) -> {
            if (check.isSelected() && check.isEnabled()) providers.add(id);
        });
        return providers;
    }

    private void setStep(int newStep) {
        step = Math.max(0, Math.min(3, newStep));
        stepCards.show(stepPanel, String.valueOf(step));
        stepper.setCurrentStep(step);
        backButton.setEnabled(step > 0 && step < 3 && !running);
        if (step == 0) {
            nextButton.setText("Continuar");
            nextButton.setEnabled(hasValidSetup());
        } else if (step == 1) {
            nextButton.setText("Iniciar análise");
            nextButton.setEnabled(!selectedProviders().isEmpty() && !running);
        } else if (step == 2) {
            nextButton.setText("Ver resultados");
            nextButton.setEnabled(!running);
        } else {
            nextButton.setText("Nova análise");
            nextButton.setEnabled(true);
        }
        if (step == 3) {
            loadResults();
        }
        updateSummary();
        revalidate();
        repaint();
    }

    private boolean hasValidSetup() {
        return matchedAsset != null && matchedAuthorization != null && !matchedAuthorization.isExpired()
            && isValidHttpsUrl(urlField.getText());
    }

    private void startScan() {
        if (!hasValidSetup() || scanUC == null) return;
        List<String> providers = selectedProviders();
        if (providers.isEmpty()) return;
        ScanProfile profile = profileCombo.getSelectedItem() instanceof ScanProfile selected
            ? selected : ScanProfile.STANDARD;
        running = true;
        setStep(2);
        executionTitle.setText("Análise em execução");
        executionMessage.setText("Aguarde enquanto os fornecedores respondem de forma independente.");
        progressRows.removeAll();
        Map<String, CTProgressRow> rows = new LinkedHashMap<>();
        for (String provider : providers) {
            CTProgressRow row = new CTProgressRow(providerName(provider));
            row.setStatus("Em execução", CTBadge.Variant.MEDIUM);
            row.setDetail("A contactar fornecedor externo…");
            row.setProgress(null);
            rows.put(provider, row);
            progressRows.add(row);
        }
        progressRows.revalidate();
        progressRows.repaint();
        nextButton.setEnabled(false);
        backButton.setEnabled(false);

        CompletableFuture<Scan> future;
        try {
            future = scanUC.startScan(matchedAsset.id(), providers, profile, ScanTrigger.MANUAL);
        } catch (RuntimeException ex) {
            finishWithError(rows, ex.getMessage());
            return;
        }
        future.whenComplete((scan, error) -> SwingUtilities.invokeLater(() -> {
            running = false;
            if (error != null) {
                finishWithError(rows, error.getMessage());
                return;
            }
            lastScan = scan;
            boolean partial = scan != null && scan.status() == Scan.ScanStatus.PARTIAL;
            executionTitle.setText(partial ? "Análise parcial" : "Análise concluída");
            executionMessage.setText("Fornecedores que falharam não invalidam os resultados dos restantes.");
            for (CTProgressRow row : rows.values()) {
                row.hideProgress();
                row.setStatus(partial ? "Parcial" : "Concluído",
                    partial ? CTBadge.Variant.MEDIUM : CTBadge.Variant.SUCCESS);
                row.setDetail("Resposta recebida.");
            }
            nextButton.setEnabled(true);
            backButton.setEnabled(false);
            loadResults();
        }));
    }

    private void finishWithError(Map<String, CTProgressRow> rows, String message) {
        running = false;
        executionTitle.setText("Não foi possível iniciar a análise");
        executionMessage.setText(message == null || message.isBlank() ? "Verifique a configuração e tente novamente."
            : message);
        for (CTProgressRow row : rows.values()) {
            row.hideProgress();
            row.setStatus("Falhou", CTBadge.Variant.CRITICAL);
            row.setDetail("Nenhuma resposta obtida.");
        }
        nextButton.setEnabled(true);
        backButton.setEnabled(true);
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

    private void openAuthorizationDialog() {
        if (matchedAsset == null || authUC == null) return;
        CTModal modal = new CTModal(SwingUtilities.getWindowAncestor(this) instanceof Frame frame ? frame : null,
            "Registar autorização", true);
        modal.setDialogSize(580, 520);
        JPanel form = Ui.column();
        CTTextField authorizer = new CTTextField("Autorizado por");
        authorizer.setPlaceholder("Nome ou organização");
        CTTextField reference = new CTTextField("Referência");
        reference.setPlaceholder("Contrato, ticket ou email");
        JComboBox<Authorization.AuthType> type = new JComboBox<>(Authorization.AuthType.values());
        type.setFont(CTTypography.body());
        type.setBackground(CTColors.BG_CARD);
        type.setForeground(CTColors.TEXT_PRIMARY);
        type.setPreferredSize(new Dimension(300, CTSpacing.INPUT_HEIGHT));
        type.setMaximumSize(new Dimension(Integer.MAX_VALUE, CTSpacing.INPUT_HEIGHT));
        CTTextField expiry = new CTTextField("Expira em (AAAA-MM-DD, opcional)");
        expiry.setPlaceholder("2026-12-31");
        JLabel warning = Ui.muted("Confirme que tem autorização escrita para analisar este website. "
            + "O registo é guardado localmente e fica sujeito a auditoria.");
        form.add(authorizer);
        form.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
        form.add(reference);
        form.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
        form.add(Ui.label("Tipo de autorização", CTTypography.label(), CTColors.TEXT_SECONDARY));
        form.add(type);
        form.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
        form.add(expiry);
        form.add(Box.createVerticalStrut(CTSpacing.SPACE_3));
        form.add(warning);

        CTButton cancel = new CTButton("Cancelar", CTButton.Variant.SECONDARY);
        cancel.addActionListener(e -> modal.dispose());
        CTButton save = new CTButton("Registar", CTButton.Variant.PRIMARY);
        save.addActionListener(e -> {
            if (authorizer.getText().isBlank()) {
                authorizer.setError("Indique quem autorizou a análise.");
                return;
            }
            try {
                long expires = 0;
                if (!expiry.getText().isBlank()) {
                    expires = java.time.LocalDate.parse(expiry.getText())
                        .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
                }
                ScanScope scope = new ScanScope(
                    lines(allowedPaths.getText(), List.of("/")),
                    lines(excludedPaths.getText(), List.of()),
                    3, true, 10);
                authUC.createAuthorization(matchedAsset.id(), authorizer.getText(),
                    (Authorization.AuthType) type.getSelectedItem(), reference.getText(), null, scope, expires);
                modal.dispose();
                matchAsset(urlField.getText(), false);
            } catch (java.time.format.DateTimeParseException ex) {
                expiry.setError("Use o formato AAAA-MM-DD.");
            } catch (ValidationException ex) {
                authorizer.setError(ex.getMessage());
            } catch (RuntimeException ex) {
                authorizer.setError("Não foi possível registar a autorização.");
            }
        });
        modal.addFooterAction(cancel);
        modal.addFooterAction(save);
        modal.setContent(form);
        modal.setVisible(true);
    }

    private static List<String> lines(String value, List<String> fallback) {
        if (value == null || value.isBlank()) return fallback;
        return Arrays.stream(value.split("\\R")).map(String::trim).filter(s -> !s.isBlank()).toList();
    }

    private JLabel summaryValue() {
        JLabel label = Ui.label("—", CTTypography.bodySm(), CTColors.TEXT_PRIMARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JPanel summaryLine(String key, JLabel value) {
        JPanel panel = new JPanel(new BorderLayout(CTSpacing.SPACE_2, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_1, 0, CTSpacing.SPACE_1, 0));
        JLabel label = Ui.label(key, CTTypography.label(), CTColors.TEXT_SECONDARY);
        label.setPreferredSize(new Dimension(90, 20));
        panel.add(label, BorderLayout.WEST);
        panel.add(value, BorderLayout.CENTER);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
        return panel;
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

    private static boolean isValidHttpsUrl(String value) {
        if (value == null) return false;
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

    private static final int BOTTOM_GAP = CTSpacing.SPACE_4;
}
