package com.cybertrace.ui.main;

import com.cybertrace.application.usecase.*;
import com.cybertrace.ui.component.CTButton;
import com.cybertrace.ui.component.CTIcon;
import com.cybertrace.ui.component.CTSidebar;
import com.cybertrace.ui.component.CTToast;
import com.cybertrace.ui.controller.NavigationController;
import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTTheme;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.view.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final Map<String, JPanel> views = new LinkedHashMap<>();
    private final Map<String, Section> sections = new LinkedHashMap<>();
    private CTSidebar sidebar;
    private NavigationController navController;
    private JLabel pageTitle;
    private JLabel pageSubtitle;
    private JPanel topBar;
    private CTButton refreshButton;
    private boolean compactLayout;

    public MainFrame(ProjectUseCases projectUC, AssetUseCases assetUC, AuthorizationUseCases authUC,
                     ScanUseCases scanUC, FindingUseCases findingUC, HistoryUseCases historyUC,
                     ReportUseCases reportUC, SettingsUseCases settingsUC,
                     com.cybertrace.core.port.CredentialStore credentialStore) {
        initFrame();
        initSections();
        initSidebar();
        initViews(projectUC, assetUC, authUC, scanUC, findingUC, historyUC, reportUC, settingsUC, credentialStore);
        initTopBar();
        layoutComponents();
        updateResponsiveLayout(getWidth());
        navController = new NavigationController(projectUC, assetUC, authUC, scanUC, findingUC,
            historyUC, reportUC, settingsUC, this);
        bindShortcuts();
        navController.navigateTo("dashboard");
    }

    private record Section(String title, String subtitle) {}

    private void initFrame() {
        setTitle("CyberTrace");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setLayout(new BorderLayout());
        CTTheme.install();
        CTTheme.applyGlobalFont(com.cybertrace.ui.theme.CTTypography.body());
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int width = Math.min(1280, Math.max(900, screen.width - 80));
        int height = Math.min(800, Math.max(600, screen.height - 80));
        setSize(width, height);
        setLocationRelativeTo(null);
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                updateResponsiveLayout(getWidth());
            }
        });
    }

    private void initSections() {
        sections.put("dashboard", new Section("Dashboard", "Visão geral da postura de segurança dos websites autorizados"));
        sections.put("analyze", new Section("Analisar Site", "Configurar uma análise passiva de um website autorizado"));
        sections.put("sites", new Section("Sites", "Inventário de websites e estado das autorizações e análises"));
        sections.put("vulnerabilities", new Section("Vulnerabilidades", "Findings dos fornecedores externos e estado de triagem"));
        sections.put("history", new Section("Histórico", "Operações aos fornecedores e conteúdo sanitizado"));
        sections.put("reports", new Section("Relatórios", "Relatórios gerados a partir das análises autorizadas"));
        sections.put("settings", new Section("Configurações", "Preferências, fornecedores e dados locais"));
    }

    private void initSidebar() {
        sidebar = new CTSidebar(this::handleNavigation);
        sidebar.addGroup("Operação");
        sidebar.addItem("dashboard", "Dashboard", CTIcon.load("dashboard", 18));
        sidebar.addItem("analyze", "Analisar Site", CTIcon.load("analyze", 18));
        sidebar.addGroup("Inventário");
        sidebar.addItem("sites", "Sites", CTIcon.load("globe", 18));
        sidebar.addItem("vulnerabilities", "Vulnerabilidades", CTIcon.load("bug", 18));
        sidebar.addGroup("Evidências");
        sidebar.addItem("history", "Histórico", CTIcon.load("history", 18));
        sidebar.addItem("reports", "Relatórios", CTIcon.load("reports", 18));
        sidebar.addGroup("Sistema");
        sidebar.addItem("settings", "Configurações", CTIcon.load("settings", 18));
    }

    private void initViews(ProjectUseCases projectUC, AssetUseCases assetUC, AuthorizationUseCases authUC,
                           ScanUseCases scanUC, FindingUseCases findingUC, HistoryUseCases historyUC,
                           ReportUseCases reportUC, SettingsUseCases settingsUC,
                           com.cybertrace.core.port.CredentialStore credentialStore) {
        DashboardView dashboard = new DashboardView();
        dashboard.bind(projectUC, assetUC, scanUC, findingUC, historyUC, settingsUC);
        dashboard.setNavigator(this::handleNavigation);
        views.put("dashboard", dashboard);

        AnalyzeSiteView analyze = new AnalyzeSiteView();
        analyze.bind(projectUC, assetUC, scanUC, findingUC, settingsUC, credentialStore);
        analyze.setNavigator(this::handleNavigation);
        views.put("analyze", analyze);

        SitesView sites = new SitesView();
        sites.bind(projectUC, assetUC, authUC, scanUC, findingUC);
        sites.setNavigator(this::handleNavigation);
        views.put("sites", sites);

        VulnerabilitiesView vulnerabilities = new VulnerabilitiesView();
        vulnerabilities.bind(findingUC, assetUC, projectUC);
        vulnerabilities.setNavigator(this::handleNavigation);
        views.put("vulnerabilities", vulnerabilities);

        HistoryView history = new HistoryView();
        history.bind(historyUC);
        history.setNavigator(this::handleNavigation);
        views.put("history", history);

        ReportsView reports = new ReportsView();
        reports.bind(reportUC, projectUC, assetUC);
        views.put("reports", reports);

        SettingsView settings = new SettingsView();
        settings.bind(settingsUC, credentialStore);
        views.put("settings", settings);

        for (Map.Entry<String, JPanel> entry : views.entrySet()) {
            cardPanel.add(entry.getValue(), entry.getKey());
        }
    }

    private void initTopBar() {
        topBar = new JPanel(new BorderLayout());
        topBar.setName("topBar");
        topBar.setBackground(CTColors.BG_PRIMARY);

        pageTitle = new JLabel();
        pageTitle.setName("pageTitle");
        pageTitle.setFont(com.cybertrace.ui.theme.CTTypography.titlePage());
        pageTitle.setForeground(CTColors.TEXT_PRIMARY);
        pageTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        pageSubtitle = new JLabel();
        pageSubtitle.setName("pageSubtitle");
        pageSubtitle.setFont(com.cybertrace.ui.theme.CTTypography.bodySm());
        pageSubtitle.setForeground(CTColors.TEXT_SECONDARY);
        pageSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(pageTitle);
        text.add(Box.createVerticalStrut(CTSpacing.SPACE_1));
        text.add(pageSubtitle);

        JPanel actions = new JPanel(new GridBagLayout());
        actions.setOpaque(false);
        refreshButton = new CTButton("Atualizar", CTIcon.load("refresh", 16, CTColors.TEXT_PRIMARY), CTButton.Variant.SECONDARY);
        refreshButton.setName("refreshButton");
        refreshButton.setToolTipText("Atualizar os dados desta secção");
        refreshButton.addActionListener(e -> refreshCurrentView());
        actions.add(refreshButton);

        FontMetrics titleMetrics = pageTitle.getFontMetrics(pageTitle.getFont());
        FontMetrics subtitleMetrics = pageSubtitle.getFontMetrics(pageSubtitle.getFont());
        int textHeight = titleMetrics.getHeight() + CTSpacing.SPACE_1 + subtitleMetrics.getHeight();
        int topBarHeight = Math.max(CTSpacing.TOP_BAR_HEIGHT, textHeight + 2 * CTSpacing.SPACE_3);
        topBar.setPreferredSize(new Dimension(0, topBarHeight));
        topBar.setMinimumSize(new Dimension(0, topBarHeight));

        topBar.add(text, BorderLayout.CENTER);
        topBar.add(actions, BorderLayout.EAST);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, CTColors.BORDER_SUBTLE),
            BorderFactory.createEmptyBorder(CTSpacing.SPACE_3, CTSpacing.SPACE_6, CTSpacing.SPACE_3, CTSpacing.SPACE_6)
        ));
    }

    private void layoutComponents() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(CTColors.BG_PRIMARY);
        content.add(topBar, BorderLayout.NORTH);
        content.add(cardPanel, BorderLayout.CENTER);
        cardPanel.setBackground(CTColors.BG_PRIMARY);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
    }

    private void bindShortcuts() {
        JRootPane root = getRootPane();
        String[] order = {"dashboard", "analyze", "sites", "vulnerabilities", "history", "reports", "settings"};
        for (int i = 0; i < order.length; i++) {
            final String id = order[i];
            int key = java.awt.event.KeyEvent.VK_1 + i;
            String action = "navigate-" + id;
            root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(key, java.awt.event.InputEvent.CTRL_DOWN_MASK), action);
            root.getActionMap().put(action, new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) {
                    if (navController != null) navController.navigateTo(id);
                }
            });
        }
    }

    public void showView(String viewId) {
        if (!views.containsKey(viewId)) return;
        cardLayout.show(cardPanel, viewId);
        sidebar.selectItem(viewId);
        Section section = sections.get(viewId);
        if (section != null) {
            pageTitle.setText(section.title());
            pageSubtitle.setText(section.subtitle());
        }
        refreshButton.setEnabled(views.get(viewId) instanceof Refreshable);
        setTitle("CyberTrace — " + (section == null ? viewId : section.title()));
    }

    private void refreshCurrentView() {
        JPanel current = views.values().stream()
            .filter(JPanel::isVisible)
            .findFirst()
            .orElse(null);
        if (current instanceof Refreshable refreshable) {
            refreshable.refresh();
        }
    }

    private void handleNavigation(String viewId) {
        if (navController != null) navController.navigateTo(viewId);
    }

    private void updateResponsiveLayout(int width) {
        if (topBar == null || sidebar == null) return;
        boolean compact = width < 1100;
        if (compact != compactLayout) {
            compactLayout = compact;
            sidebar.setCollapsed(compact);
            revalidate();
        }
        pageSubtitle.setVisible(!compact);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, CTColors.BORDER_SUBTLE),
            BorderFactory.createEmptyBorder(CTSpacing.SPACE_3, CTSpacing.SPACE_6, CTSpacing.SPACE_3, CTSpacing.SPACE_6)
        ));
        topBar.revalidate();
    }

    public JPanel getView(String viewId) { return views.get(viewId); }

    public void showToast(String message, CTToast.Type type) {
        CTToast.show(this, message, type);
    }

    public void showToast(String message, CTToast.Type type, String actionText, java.awt.event.ActionListener action) {
        CTToast.show(this, message, type, actionText, action);
    }

    public NavigationController getNavController() { return navController; }
    public CTSidebar getSidebar() { return sidebar; }
}
