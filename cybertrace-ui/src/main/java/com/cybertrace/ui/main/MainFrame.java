package com.cybertrace.ui.main;

import com.cybertrace.ui.component.CTButton;
import com.cybertrace.ui.component.CTSidebar;
import com.cybertrace.ui.component.CTToast;
import com.cybertrace.ui.controller.NavigationController;
import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTheme;
import com.cybertrace.ui.view.*;

import com.cybertrace.application.usecase.*;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class MainFrame extends JFrame {
    private CTSidebar sidebar;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPane = new JPanel(cardLayout);
    private final Map<String, JPanel> views = new HashMap<>();
    private NavigationController navController;

    public MainFrame(
        ProjectUseCases projectUC,
        AssetUseCases assetUC,
        AuthorizationUseCases authUC,
        ScanUseCases scanUC,
        FindingUseCases findingUC,
        HistoryUseCases historyUC,
        ReportUseCases reportUC,
        SettingsUseCases settingsUC
    ) {
        initFrame();
        initSidebar();
        initViews();
        initHeader();
        layoutComponents();

        navController = new NavigationController(
            projectUC, assetUC, authUC, scanUC, findingUC, historyUC, reportUC, settingsUC, this
        );

        navController.navigateTo("dashboard");
    }

    private void initFrame() {
        setTitle("CyberTrace");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setLayout(new BorderLayout());
        CTTheme.install();
        CTTheme.applyCustomColors();
        CTTheme.applyGlobalFont(com.cybertrace.ui.theme.CTTypography.body());
        setLocationRelativeTo(null);
    }

    private void initSidebar() {
        sidebar = new CTSidebar(this::handleNavigation);
        sidebar.addItem("dashboard", "Dashboard", com.cybertrace.ui.component.CTIcon.load("dashboard"));
        sidebar.addItem("analyze", "Analisar Site", com.cybertrace.ui.component.CTIcon.load("analyze"));
        sidebar.addItem("sites", "Sites", com.cybertrace.ui.component.CTIcon.load("sites"));
        sidebar.addItem("vulnerabilities", "Vulnerabilidades", com.cybertrace.ui.component.CTIcon.load("vulnerabilities"));
        sidebar.addItem("history", "Histórico", com.cybertrace.ui.component.CTIcon.load("history"));
        sidebar.addItem("reports", "Relatórios", com.cybertrace.ui.component.CTIcon.load("reports"));
        sidebar.addItem("settings", "Configurações", com.cybertrace.ui.component.CTIcon.load("settings"));
    }

    private void initHeader() {
        // Header handled in layout
    }

    private void initViews() {
        views.put("dashboard", new DashboardView());
        views.put("analyze", new AnalyzeSiteView());
        views.put("sites", new SitesView());
        views.put("vulnerabilities", new VulnerabilitiesView());
        views.put("history", new HistoryView());
        views.put("reports", new ReportsView());
        views.put("settings", new SettingsView());

        for (Map.Entry<String, JPanel> entry : views.entrySet()) {
            contentPane.add(entry.getValue(), entry.getKey());
        }
    }

    private void layoutComponents() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(com.cybertrace.ui.theme.CTColors.BG_SIDEBAR);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, com.cybertrace.ui.theme.CTColors.BORDER_SUBTLE));
        header.setPreferredSize(new Dimension(0, 48));

        JLabel titleLabel = new JLabel("CyberTrace");
        titleLabel.setFont(com.cybertrace.ui.theme.CTTypography.headingMd());
        titleLabel.setForeground(com.cybertrace.ui.theme.CTColors.TEXT_PRIMARY);
        titleLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 0));
        header.add(titleLabel, BorderLayout.WEST);

        // Right side: user menu, theme toggle, etc.
        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        headerRight.setOpaque(false);

        CTButton themeToggle = new CTButton("☀", CTButton.Variant.GHOST);
        themeToggle.setToolTipText("Alternar tema");
        headerRight.add(themeToggle);

        CTButton refreshButton = new CTButton("↻", CTButton.Variant.GHOST);
        refreshButton.setToolTipText("Atualizar");
        headerRight.add(refreshButton);

        header.add(headerRight, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(contentPane, BorderLayout.CENTER);
    }

    public void showView(String viewId) {
        cardLayout.show(contentPane, viewId);
        sidebar.selectItem(viewId);
    }

    private void handleNavigation(String viewId) {
        navController.navigateTo(viewId);
    }

    public void showToast(String message, com.cybertrace.ui.component.CTToast.Type type) {
        CTToast.show(this, message, type);
    }

    public void showToast(String message, com.cybertrace.ui.component.CTToast.Type type, String actionText, java.awt.event.ActionListener action) {
        com.cybertrace.ui.component.CTToast.show(this, message, type, actionText, action);
    }

    public NavigationController getNavController() { return navController; }
}