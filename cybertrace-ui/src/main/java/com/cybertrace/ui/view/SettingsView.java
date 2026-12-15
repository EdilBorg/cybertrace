package com.cybertrace.ui.view;

import com.cybertrace.ui.component.*;
import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SettingsView extends JPanel {
    private final CTTabbedPane tabbedPane;

    public SettingsView() {
        setLayout(new BorderLayout());
        setBackground(com.cybertrace.ui.theme.CTColors.BG_PRIMARY);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6));

        tabbedPane = new CTTabbedPane();

        // Tab: Fornecedores
        tabbedPane.addTab("Fornecedores", com.cybertrace.ui.component.CTIcon.load("key"), createProvidersTab());

        // Tab: Análise
        tabbedPane.addTab("Análise", com.cybertrace.ui.component.CTIcon.load("analyze"), createAnalysisTab());

        // Tab: Interface
        tabbedPane.addTab("Interface", com.cybertrace.ui.component.CTIcon.load("settings"), createInterfaceTab());

        // Tab: Avançado
        tabbedPane.addTab("Avançado", com.cybertrace.ui.component.CTIcon.load("database"), createAdvancedTab());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createProvidersTab() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4));

        // VulnRadar
        CTCard vrCard = new CTCard("VulnRadar");
        vrCard.setLayout(new BorderLayout());

        JPanel vrHeader = new JPanel(new BorderLayout());
        vrHeader.setOpaque(false);
        JLabel vrTitle = new JLabel("VulnRadar");
        vrTitle.setFont(com.cybertrace.ui.theme.CTTypography.headingMd());
        vrTitle.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        vrHeader.add(vrTitle, BorderLayout.WEST);

        JCheckBox vrEnabled = new JCheckBox("Ativado");
        vrEnabled.setSelected(true);
        vrEnabled.setOpaque(false);
        vrEnabled.setFont(com.cybertrace.ui.theme.CTTypography.body());
        vrHeader.add(vrEnabled, BorderLayout.EAST);

        vrCard.add(vrHeader, BorderLayout.NORTH);

        JPanel vrContent = new JPanel();
        vrContent.setLayout(new BoxLayout(vrContent, BoxLayout.Y_AXIS));
        vrContent.setOpaque(false);

        CTTextField vrKey = new CTTextField("API Key");
        vrKey.getTextField().setPreferredSize(new Dimension(400, 36));
        vrContent.add(vrKey);
        vrContent.add(Box.createVerticalStrut(8));

        JPanel vrStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        vrStatus.setOpaque(false);
        CTBadge vrConnected = CTBadge.success("Conectado");
        JLabel vrPlan = new JLabel("Plano: Free");
        vrPlan.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        vrPlan.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        JLabel vrQuota = new JLabel("Quota: 23/25 scans");
        vrQuota.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        vrQuota.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        vrStatus.add(vrConnected);
        vrStatus.add(vrPlan);
        vrStatus.add(vrQuota);
        vrContent.add(vrStatus);
        vrContent.add(Box.createVerticalStrut(8));

        CTButton vrTest = new CTButton("Testar Conexão", CTButton.Variant.SECONDARY);
        vrTest.addActionListener(e -> testProvider("vulnradar"));
        vrContent.add(vrTest);
        vrContent.add(Box.createVerticalStrut(8));

        JLabel vrScanners = new JLabel("Scanners padrão: headers, tls, content, cookies, dns...");
        vrScanners.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        vrScanners.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        vrContent.add(vrScanners);

        vrCard.add(vrContent, BorderLayout.CENTER);
        panel.add(vrCard);
        panel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));

        // Shodan
        CTCard shCard = new CTCard("Shodan");
        shCard.setLayout(new BorderLayout());

        JPanel shHeader = new JPanel(new BorderLayout());
        shHeader.setOpaque(false);
        JLabel shTitle = new JLabel("Shodan");
        shTitle.setFont(com.cybertrace.ui.theme.CTTypography.headingMd());
        shTitle.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        shHeader.add(shTitle, BorderLayout.WEST);

        JCheckBox shEnabled = new JCheckBox("Ativado");
        shEnabled.setSelected(true);
        shEnabled.setOpaque(false);
        shEnabled.setFont(com.cybertrace.ui.theme.CTTypography.body());
        shHeader.add(shEnabled, BorderLayout.EAST);

        shCard.add(shHeader, BorderLayout.NORTH);

        JPanel shContent = new JPanel();
        shContent.setLayout(new BoxLayout(shContent, BoxLayout.Y_AXIS));
        shContent.setOpaque(false);

        CTTextField shKey = new CTTextField("API Key");
        shKey.getTextField().setPreferredSize(new Dimension(400, 36));
        shContent.add(shKey);
        shContent.add(Box.createVerticalStrut(8));

        JPanel shStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        shStatus.setOpaque(false);
        CTBadge shConnected = CTBadge.success("Conectado");
        JLabel shPlan = new JLabel("Plano: Membership");
        shPlan.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        shPlan.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        JLabel shQuota = new JLabel("Quota: 87/100 queries");
        shQuota.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        shQuota.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        shStatus.add(shConnected);
        shStatus.add(shPlan);
        shStatus.add(shQuota);
        shContent.add(shStatus);
        shContent.add(Box.createVerticalStrut(8));

        CTButton shTest = new CTButton("Testar Conexão", CTButton.Variant.SECONDARY);
        shTest.addActionListener(e -> testProvider("shodan"));
        shContent.add(shTest);
        shContent.add(Box.createVerticalStrut(8));

        JLabel shMode = new JLabel("Modo: BYOK — Utilizador fornece chave");
        shMode.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        shMode.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        shContent.add(shMode);

        shCard.add(shContent, BorderLayout.CENTER);
        panel.add(shCard);
        panel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));

        // Guardr
        CTCard grCard = new CTCard("Guardr");
        grCard.setLayout(new BorderLayout());

        JPanel grHeader = new JPanel(new BorderLayout());
        grHeader.setOpaque(false);
        JLabel grTitle = new JLabel("Guardr");
        grTitle.setFont(com.cybertrace.ui.theme.CTTypography.headingMd());
        grTitle.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        grHeader.add(grTitle, BorderLayout.WEST);

        JCheckBox grEnabled = new JCheckBox("Ativado");
        grEnabled.setSelected(false);
        grEnabled.setOpaque(false);
        grEnabled.setFont(com.cybertrace.ui.theme.CTTypography.body());
        grHeader.add(grEnabled, BorderLayout.EAST);

        grCard.add(grHeader, BorderLayout.NORTH);

        JPanel grContent = new JPanel();
        grContent.setLayout(new BoxLayout(grContent, BoxLayout.Y_AXIS));
        grContent.setOpaque(false);

        JLabel grWarning = new JLabel("⚠ Integração pendente de validação dos termos de uso");
        grWarning.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        grWarning.setForeground(com.cybertrace.ui.theme.CTColors.STATUS_WARNING);
        grContent.add(grWarning);
        grContent.add(Box.createVerticalStrut(8));

        CTTextField grKey = new CTTextField("API Key");
        grKey.getTextField().setPreferredSize(new Dimension(400, 36));
        grContent.add(grKey);
        grContent.add(Box.createVerticalStrut(8));

        JPanel grStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        grStatus.setOpaque(false);
        CTBadge grDisabled = CTBadge.neutral("Termos não validados para uso comercial");
        grStatus.add(grDisabled);
        grContent.add(grStatus);
        grContent.add(Box.createVerticalStrut(8));

        CTButton grValidate = new CTButton("Validar Termos", CTButton.Variant.PRIMARY);
        grValidate.addActionListener(e -> validateGuardrTerms());
        grContent.add(grValidate);
        grContent.add(Box.createVerticalStrut(8));

        CTButton grDoc = new CTButton("Documentação", CTButton.Variant.SECONDARY);
        grDoc.addActionListener(e -> openGuardrDocs());
        grContent.add(grDoc);

        grCard.add(grContent, BorderLayout.CENTER);
        panel.add(grCard);

        return panel;
    }

    private JPanel createAnalysisTab() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4));

        CTCard defaultsCard = new CTCard("Perfil Padrão");
        defaultsCard.setContentLayout(new BoxLayout(defaultsCard.getContentPanel(), BoxLayout.Y_AXIS));

        JComboBox<String> defaultProfile = new JComboBox<>(new String[]{"Rápido", "Padrão", "Profundo"});
        defaultProfile.setFont(com.cybertrace.ui.theme.CTTypography.body());
        defaultProfile.setBackground(com.cybertrace.ui.theme.CTColors.BG_CARD);
        defaultProfile.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        defaultsCard.addContent(createLabeledField("Perfil por defecto:", defaultProfile));

        JSpinner connectTimeout = new JSpinner(new SpinnerNumberModel(30, 5, 120, 5));
        connectTimeout.setFont(com.cybertrace.ui.theme.CTTypography.body());
        defaultsCard.addContent(createLabeledField("Timeout de conexão (s):", connectTimeout));

        JSpinner readTimeout = new JSpinner(new SpinnerNumberModel(60, 10, 300, 10));
        readTimeout.setFont(com.cybertrace.ui.theme.CTTypography.body());
        defaultsCard.addContent(createLabeledField("Timeout de leitura (s):", readTimeout));

        JSpinner maxRedirects = new JSpinner(new SpinnerNumberModel(10, 1, 50, 1));
        maxRedirects.setFont(com.cybertrace.ui.theme.CTTypography.body());
        defaultsCard.addContent(createLabeledField("Max redirects:", maxRedirects));

        CTTextField userAgent = new CTTextField("User-Agent");
        userAgent.getTextField().setText("CyberTrace/1.0 (+https://github.com/EdilBorg/cybertrace)");
        defaultsCard.addContent(createLabeledField("User-Agent:", userAgent));

        panel.add(defaultsCard);
        panel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));

        CTCard behaviorCard = new CTCard("Comportamento");
        behaviorCard.setContentLayout(new BoxLayout(behaviorCard.getContentPanel(), BoxLayout.Y_AXIS));

        JCheckBox strictSsl = new JCheckBox("Validar SSL estrito");
        strictSsl.setSelected(true);
        strictSsl.setOpaque(false);
        strictSsl.setFont(com.cybertrace.ui.theme.CTTypography.body());
        behaviorCard.addContent(strictSsl);

        JCheckBox followRedirects = new JCheckBox("Seguir redirects (com revalidação DNS)");
        followRedirects.setSelected(true);
        followRedirects.setOpaque(false);
        followRedirects.setFont(com.cybertrace.ui.theme.CTTypography.body());
        behaviorCard.addContent(followRedirects);

        JCheckBox blockPrivate = new JCheckBox("Bloquear IPs privados em redirects");
        blockPrivate.setSelected(true);
        blockPrivate.setOpaque(false);
        blockPrivate.setFont(com.cybertrace.ui.theme.CTTypography.body());
        behaviorCard.addContent(blockPrivate);

        JCheckBox dnsRebinding = new JCheckBox("Proteção DNS rebinding (TTL 60s)");
        dnsRebinding.setSelected(true);
        dnsRebinding.setOpaque(false);
        dnsRebinding.setFont(com.cybertrace.ui.theme.CTTypography.body());
        behaviorCard.addContent(dnsRebinding);

        JCheckBox activeDefault = new JCheckBox("Análise ativa por defecto (requer confirmação)");
        activeDefault.setSelected(false);
        activeDefault.setOpaque(false);
        activeDefault.setFont(com.cybertrace.ui.theme.CTTypography.body());
        behaviorCard.addContent(activeDefault);

        panel.add(behaviorCard);

        return panel;
    }

    private JPanel createInterfaceTab() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4));

        CTCard langCard = new CTCard("Idioma");
        langCard.setContentLayout(new BoxLayout(langCard.getContentPanel(), BoxLayout.Y_AXIS));

        JComboBox<String> language = new JComboBox<>(new String[]{"Português (Portugal)", "Português (Brasil)", "English"});
        language.setFont(com.cybertrace.ui.theme.CTTypography.body());
        language.setBackground(com.cybertrace.ui.theme.CTColors.BG_CARD);
        language.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        langCard.addContent(createLabeledField("Idioma:", language));

        JLabel langNote = new JLabel("* Requer reinício da aplicação");
        langNote.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        langNote.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_MUTED);
        langCard.addContent(langNote);

        panel.add(langCard);
        panel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));

        CTCard themeCard = new CTCard("Tema");
        themeCard.setContentLayout(new BoxLayout(themeCard.getContentPanel(), BoxLayout.Y_AXIS));

        JComboBox<String> theme = new JComboBox<>(new String[]{"Escuro (Padrão)", "Claro", "Sistema"});
        theme.setFont(com.cybertrace.ui.theme.CTTypography.body());
        theme.setBackground(com.cybertrace.ui.theme.CTColors.BG_CARD);
        theme.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        themeCard.addContent(createLabeledField("Tema:", theme));

        panel.add(themeCard);
        panel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));

        CTCard densityCard = new CTCard("Densidade");
        densityCard.setContentLayout(new BoxLayout(densityCard.getContentPanel(), BoxLayout.Y_AXIS));

        JComboBox<String> density = new JComboBox<>(new String[]{"Compacta", "Confortável", "Espaçosa"});
        density.setFont(com.cybertrace.ui.theme.CTTypography.body());
        density.setBackground(com.cybertrace.ui.theme.CTColors.BG_CARD);
        density.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        densityCard.addContent(createLabeledField("Densidade:", density));

        JLabel densityNote = new JLabel("Altura linha tabela: 32px / 40px / 48px");
        densityNote.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        densityNote.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        densityCard.addContent(densityNote);

        panel.add(densityCard);
        panel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));

        CTCard sidebarCard = new CTCard("Sidebar");
        sidebarCard.setContentLayout(new BoxLayout(sidebarCard.getContentPanel(), BoxLayout.Y_AXIS));

        JCheckBox sidebarExpanded = new JCheckBox("Iniciar expandida");
        sidebarExpanded.setSelected(true);
        sidebarExpanded.setOpaque(false);
        sidebarExpanded.setFont(com.cybertrace.ui.theme.CTTypography.body());
        sidebarCard.addContent(sidebarExpanded);

        JCheckBox sidebarTooltips = new JCheckBox("Mostrar tooltips no modo colapsado");
        sidebarTooltips.setSelected(true);
        sidebarTooltips.setOpaque(false);
        sidebarTooltips.setFont(com.cybertrace.ui.theme.CTTypography.body());
        sidebarCard.addContent(sidebarTooltips);

        panel.add(sidebarCard);

        return panel;
    }

    private JPanel createAdvancedTab() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4));

        CTCard dataCard = new CTCard("Dados");
        dataCard.setContentLayout(new BoxLayout(dataCard.getContentPanel(), BoxLayout.Y_AXIS));

        CTTextField dataDir = new CTTextField("Diretório de dados");
        dataDir.getTextField().setText(System.getProperty("user.home") + "/.cybertrace");
        dataDir.getTextField().setEditable(false);
        dataCard.addContent(createLabeledField("Diretório de dados:", dataDir));

        JLabel dbSize = new JLabel("Tamanho BD: 12.4 MB");
        dbSize.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        dbSize.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        dataCard.addContent(dbSize);

        JLabel lastBackup = new JLabel("Último backup: Nunca");
        lastBackup.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        lastBackup.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        dataCard.addContent(lastBackup);

        JPanel dataButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        dataButtons.setOpaque(false);
        CTButton exportData = new CTButton("Exportar Dados", CTButton.Variant.SECONDARY);
        CTButton importData = new CTButton("Importar Dados", CTButton.Variant.SECONDARY);
        CTButton backupNow = new CTButton("Backup Agora", CTButton.Variant.PRIMARY);
        dataButtons.add(exportData);
        dataButtons.add(importData);
        dataButtons.add(backupNow);
        dataCard.addContent(dataButtons);

        panel.add(dataCard);
        panel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));

        CTCard logsCard = new CTCard("Logs");
        logsCard.setContentLayout(new BoxLayout(logsCard.getContentPanel(), BoxLayout.Y_AXIS));

        JComboBox<String> logLevel = new JComboBox<>(new String[]{"DEBUG", "INFO", "WARN", "ERROR"});
        logLevel.setFont(com.cybertrace.ui.theme.CTTypography.body());
        logLevel.setBackground(com.cybertrace.ui.theme.CTColors.BG_CARD);
        logLevel.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        logsCard.addContent(createLabeledField("Nível:", logLevel));

        JLabel logFile = new JLabel("Ficheiro: ~/.cybertrace/logs/cybertrace.log");
        logFile.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        logFile.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        logsCard.addContent(logFile);

        JCheckBox dailyRotation = new JCheckBox("Rotação diária");
        dailyRotation.setSelected(true);
        dailyRotation.setOpaque(false);
        dailyRotation.setFont(com.cybertrace.ui.theme.CTTypography.body());
        logsCard.addContent(dailyRotation);

        JCheckBox maxFiles = new JCheckBox("Máx 10 ficheiros");
        maxFiles.setSelected(true);
        maxFiles.setOpaque(false);
        maxFiles.setFont(com.cybertrace.ui.theme.CTTypography.body());
        logsCard.addContent(maxFiles);

        JCheckBox maxSize = new JCheckBox("Máx 50 MB");
        maxSize.setSelected(true);
        maxSize.setOpaque(false);
        maxSize.setFont(com.cybertrace.ui.theme.CTTypography.body());
        logsCard.addContent(maxSize);

        JCheckBox securityLog = new JCheckBox("Log de segurança (append-only, HMAC)");
        securityLog.setSelected(true);
        securityLog.setOpaque(false);
        securityLog.setFont(com.cybertrace.ui.theme.CTTypography.body());
        logsCard.addContent(securityLog);

        JPanel logsButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        logsButtons.setOpaque(false);
        CTButton viewLogs = new CTButton("Ver Logs", CTButton.Variant.SECONDARY);
        CTButton clearLogs = new CTButton("Limpar Logs", CTButton.Variant.DANGER);
        logsButtons.add(viewLogs);
        logsButtons.add(clearLogs);
        logsCard.addContent(logsButtons);

        panel.add(logsCard);
        panel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));

        CTCard resetCard = new CTCard("Redefinir");
        resetCard.setContentLayout(new BoxLayout(resetCard.getContentPanel(), BoxLayout.Y_AXIS));

        JLabel resetWarning = new JLabel("⚠ Estas ações são irreversíveis");
        resetWarning.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        resetWarning.setForeground(com.cybertrace.ui.theme.CTColors.STATUS_WARNING);
        resetCard.addContent(resetWarning);

        JPanel resetButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        resetButtons.setOpaque(false);
        CTButton resetSettings = new CTButton("Redefinir Configurações", CTButton.Variant.SECONDARY);
        CTButton clearHistory = new CTButton("Limpar Histórico", CTButton.Variant.DANGER);
        CTButton resetComplete = new CTButton("Reset Completo", CTButton.Variant.DANGER);
        resetButtons.add(resetSettings);
        resetButtons.add(clearHistory);
        resetButtons.add(resetComplete);
        resetCard.addContent(resetButtons);

        panel.add(resetCard);
        panel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));

        CTCard aboutCard = new CTCard("Sobre");
        aboutCard.setContentLayout(new BoxLayout(aboutCard.getContentPanel(), BoxLayout.Y_AXIS));

        JLabel version = new JLabel("CyberTrace v1.0.0-SNAPSHOT");
        version.setFont(com.cybertrace.ui.theme.CTTypography.body());
        aboutCard.addContent(version);

        JLabel tech = new JLabel("Java 21  |  Swing (FlatLaf)  |  SQLite  |  Gradle");
        tech.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        tech.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        aboutCard.addContent(tech);

        JLabel license = new JLabel("Licença: Pendente");
        license.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        license.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        aboutCard.addContent(license);

        JLabel copyright = new JLabel("© 2026 EdilBorg");
        copyright.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        copyright.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        aboutCard.addContent(copyright);

        JPanel aboutButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aboutButtons.setOpaque(false);
        CTButton viewLicenses = new CTButton("Ver Licenças de Terceiros", CTButton.Variant.SECONDARY);
        CTButton checkUpdates = new CTButton("Verificar Atualizações", CTButton.Variant.SECONDARY);
        aboutButtons.add(viewLicenses);
        aboutButtons.add(checkUpdates);
        aboutCard.addContent(aboutButtons);

        panel.add(aboutCard);

        return panel;
    }

    private JPanel createLabeledField(String label, Component field) {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(com.cybertrace.ui.theme.CTTypography.label());
        lbl.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        lbl.setPreferredSize(new Dimension(180, 36));
        panel.add(lbl, BorderLayout.WEST);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void testProvider(String providerId) {
        // Test provider connection
    }

    private void validateGuardrTerms() {
        // Open Guardr terms validation
    }

    private void openGuardrDocs() {
        // Open Guardr documentation
    }
}