package com.cybertrace.ui.view;

import com.cybertrace.ui.component.*;
import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AnalyzeSiteView extends JPanel {
    private final CTTextField urlField;
    private final JComboBox<String> profileCombo;
    private final JCheckBox vulnRadarCheck;
    private final JCheckBox shodanCheck;
    private final JCheckBox guardrCheck;
    private final CTButton startButton;
    private final CTButton cancelButton;
    private final JPanel progressPanel;
    private final JProgressBar vulnRadarProgress;
    private final JProgressBar shodanProgress;
    private final JProgressBar guardrProgress;
    private final JPanel resultsPanel;
    private final JPanel formPanel;

    public AnalyzeSiteView() {
        setLayout(new BorderLayout());
        setBackground(com.cybertrace.ui.theme.CTColors.BG_PRIMARY);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6));

        // Form panel
        formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);
        formPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, CTSpacing.SPACE_6, 0));

        // URL field
        JLabel urlLabel = new JLabel("URL do Website *");
        urlLabel.setFont(com.cybertrace.ui.theme.CTTypography.label());
        urlLabel.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        urlLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        urlField = new CTTextField("https://exemplo.com");
        urlField.getTextField().setPreferredSize(new Dimension(500, 36));
        urlField.getTextField().addActionListener(e -> validateUrl());

        JPanel urlRow = new JPanel(new BorderLayout(8, 0));
        urlRow.setOpaque(false);
        urlRow.add(urlField, BorderLayout.CENTER);

        JPanel urlPanel = new JPanel();
        urlPanel.setLayout(new BoxLayout(urlPanel, BoxLayout.Y_AXIS));
        urlPanel.setOpaque(false);
        urlPanel.add(urlLabel);
        urlPanel.add(Box.createVerticalStrut(CTSpacing.SPACE_1));
        urlPanel.add(urlRow);
        formPanel.add(urlPanel);

        // Authorization status
        CTCard authCard = new CTCard("Autorização");
        authCard.setContentLayout(new BoxLayout(authCard.getContentPanel(), BoxLayout.Y_AXIS));
        authCard.addContent(new JLabel("⚠ Nenhuma autorização registada para este website"));
        authCard.addContent(Box.createVerticalStrut(8));
        CTButton manageAuthButton = new CTButton("Gerir Autorização", CTButton.Variant.SECONDARY);
        authCard.addContent(manageAuthButton);
        formPanel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        formPanel.add(authCard);

        // Scope
        CTCard scopeCard = new CTCard("Scope da Análise");
        scopeCard.setContentLayout(new BoxLayout(scopeCard.getContentPanel(), BoxLayout.Y_AXIS));

        JPanel pathsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pathsPanel.setOpaque(false);
        CTTextField allowedPaths = new CTTextField("Paths permitidos (um por linha)");
        pathsPanel.add(new JLabel("Permitidos:"));
        pathsPanel.add(allowedPaths);

        JPanel excludedPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        excludedPanel.setOpaque(false);
        CTTextField excludedPaths = new CTTextField("Paths excluídos (regex)");
        excludedPanel.add(new JLabel("Excluídos:"));
        excludedPanel.add(excludedPaths);

        scopeCard.addContent(pathsPanel);
        scopeCard.addContent(Box.createVerticalStrut(8));
        scopeCard.addContent(excludedPanel);

        JPanel scopeOptions = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        scopeOptions.setOpaque(false);
        JSpinner depthSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
        depthSpinner.setFont(com.cybertrace.ui.theme.CTTypography.body());
        JCheckBox followRedirects = new JCheckBox("Seguir redirects");
        followRedirects.setSelected(true);
        followRedirects.setOpaque(false);
        followRedirects.setFont(com.cybertrace.ui.theme.CTTypography.body());
        JSpinner maxRedirects = new JSpinner(new SpinnerNumberModel(10, 1, 20, 1));
        scopeOptions.add(new JLabel("Profundidade max:"));
        scopeOptions.add(depthSpinner);
        scopeOptions.add(followRedirects);
        scopeOptions.add(new JLabel("Max redirects:"));
        scopeOptions.add(maxRedirects);

        scopeCard.addContent(Box.createVerticalStrut(8));
        scopeCard.addContent(scopeOptions);
        formPanel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        formPanel.add(scopeCard);

        // Providers
        CTCard providersCard = new CTCard("Fornecedores de Análise");
        providersCard.setContentLayout(new BoxLayout(providersCard.getContentPanel(), BoxLayout.Y_AXIS));

        vulnRadarCheck = new JCheckBox("VulnRadar (Passive: headers, TLS, content, DNS, cookies, secrets, AI code, etc.)");
        vulnRadarCheck.setSelected(true);
        vulnRadarCheck.setOpaque(false);
        vulnRadarCheck.setFont(com.cybertrace.ui.theme.CTTypography.body());
        providersCard.addContent(vulnRadarCheck);

        shodanCheck = new JCheckBox("Shodan (Infraestrutura: portas, certificados, CVEs, geolocalização)");
        shodanCheck.setSelected(true);
        shodanCheck.setOpaque(false);
        shodanCheck.setFont(com.cybertrace.ui.theme.CTTypography.body());
        providersCard.addContent(shodanCheck);

        guardrCheck = new JCheckBox("Guardr (Headers, TLS, DNS, Cookies, Exposure) — Pendente validação");
        guardrCheck.setSelected(false);
        guardrCheck.setEnabled(false);
        guardrCheck.setOpaque(false);
        guardrCheck.setFont(com.cybertrace.ui.theme.CTTypography.body());
        providersCard.addContent(guardrCheck);

        formPanel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        formPanel.add(providersCard);

        // Profile
        CTCard profileCard = new CTCard("Perfil de Análise");
        profileCard.setContentLayout(new BoxLayout(profileCard.getContentPanel(), BoxLayout.Y_AXIS));

        profileCombo = new JComboBox<>(new String[]{"Rápido", "Padrão", "Profundo"});
        profileCombo.setFont(com.cybertrace.ui.theme.CTTypography.body());
        profileCombo.setBackground(com.cybertrace.ui.theme.CTColors.BG_CARD);
        profileCombo.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        profileCombo.setSelectedIndex(1); // Padrão default

        JPanel profileRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        profileRow.setOpaque(false);
        profileRow.add(new JLabel("Perfil:"));
        profileRow.add(profileCombo);
        profileCard.addContent(profileRow);
        formPanel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        formPanel.add(profileCard);

        // Active scan warning
        JPanel activeScanWarning = new JPanel(new BorderLayout());
        activeScanWarning.setOpaque(false);
        activeScanWarning.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, com.cybertrace.ui.theme.CTColors.BORDER_SUBTLE),
            javax.swing.BorderFactory.createEmptyBorder(CTSpacing.SPACE_3, 0, CTSpacing.SPACE_3, 0)
        ));
        JLabel warningLabel = new JLabel("⚠ Análise ativa (SQLi, XSS, CMDi) desativada. Requer confirmação explícita e autorização separada.");
        warningLabel.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        warningLabel.setForeground(com.cybertrace.ui.theme.CTColors.STATUS_WARNING);
        activeScanWarning.add(warningLabel, BorderLayout.WEST);
        CTButton configureActive = new CTButton("Configurar análise ativa", CTButton.Variant.GHOST);
        activeScanWarning.add(configureActive, BorderLayout.EAST);
        formPanel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        formPanel.add(activeScanWarning);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, CTSpacing.SPACE_2, 0));
        buttonPanel.setOpaque(false);
        cancelButton = new CTButton("Cancelar", CTButton.Variant.SECONDARY);
        cancelButton.addActionListener(e -> reset());
        startButton = new CTButton("Iniciar Análise", CTButton.Variant.PRIMARY);
        startButton.addActionListener(e -> startScan());

        buttonPanel.add(cancelButton);
        buttonPanel.add(startButton);

        // Left panel (form)
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(formPanel);
        leftPanel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        leftPanel.add(buttonPanel);

        // Right panel (progress/results)
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(400, 0));

        // Progress panel
        progressPanel = new JPanel();
        progressPanel.setLayout(new BoxLayout(progressPanel, BoxLayout.Y_AXIS));
        progressPanel.setOpaque(false);
        progressPanel.setVisible(false);

        CTCard progressCard = new CTCard("Progresso da Análise");
        progressCard.setContentLayout(new BoxLayout(progressCard.getContentPanel(), BoxLayout.Y_AXIS));

        vulnRadarProgress = new JProgressBar();
        vulnRadarProgress.setStringPainted(true);
        vulnRadarProgress.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        shodanProgress = new JProgressBar();
        shodanProgress.setStringPainted(true);
        shodanProgress.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        guardrProgress = new JProgressBar();
        guardrProgress.setStringPainted(true);
        guardrProgress.setFont(com.cybertrace.ui.theme.CTTypography.caption());

        progressCard.addContent(createProviderProgress("VulnRadar", vulnRadarProgress));
        progressCard.addContent(Box.createVerticalStrut(8));
        progressCard.addContent(createProviderProgress("Shodan", shodanProgress));
        progressCard.addContent(Box.createVerticalStrut(8));
        progressCard.addContent(createProviderProgress("Guardr", guardrProgress));

        progressPanel.add(progressCard);

        // Results panel
        resultsPanel = new JPanel();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setOpaque(false);
        resultsPanel.setVisible(false);

        rightPanel.add(progressPanel);
        rightPanel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        rightPanel.add(resultsPanel);

        // Main split
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(leftPanel), rightPanel);
        splitPane.setDividerLocation(600);
        splitPane.setBorder(null);
        splitPane.setDividerSize(1);
        splitPane.setBackground(com.cybertrace.ui.theme.CTColors.BG_PRIMARY);

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createProviderProgress(String name, JProgressBar progressBar) {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setOpaque(false);
        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(com.cybertrace.ui.theme.CTTypography.caption());
        nameLabel.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_SECONDARY);
        nameLabel.setPreferredSize(new Dimension(80, 20));
        panel.add(nameLabel, BorderLayout.WEST);
        panel.add(progressBar, BorderLayout.CENTER);
        return panel;
    }

    private void validateUrl() {
        String url = urlField.getText();
        // Real-time validation would go here
    }

    private void startScan() {
        String url = urlField.getText();
        if (url == null || url.isBlank()) {
            urlField.setError("URL é obrigatória");
            return;
        }

        urlField.clearError();
        formPanel.setVisible(false);
        progressPanel.setVisible(true);
        progressPanel.revalidate();
        progressPanel.repaint();

        // Reset progress bars
        vulnRadarProgress.setValue(0);
        vulnRadarProgress.setString("Aguardando...");
        shodanProgress.setValue(0);
        shodanProgress.setString("Aguardando...");
        guardrProgress.setValue(0);
        guardrProgress.setString("Aguardando...");

        // Start scan via controller
        // This would be called via NavigationController
    }

    public void reset() {
        formPanel.setVisible(true);
        progressPanel.setVisible(false);
        resultsPanel.setVisible(false);
        urlField.setText("");
        urlField.clearError();
        vulnRadarCheck.setSelected(true);
        shodanCheck.setSelected(true);
        guardrCheck.setSelected(false);
        profileCombo.setSelectedIndex(1);
    }
}