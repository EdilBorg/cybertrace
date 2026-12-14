package com.cybertrace.ui.controller;

import com.cybertrace.ui.main.MainFrame;
import com.cybertrace.application.usecase.*;
import com.cybertrace.ui.view.*;

public class NavigationController {
    private final ProjectUseCases projectUC;
    private final AssetUseCases assetUC;
    private final AuthorizationUseCases authUC;
    private final ScanUseCases scanUC;
    private final FindingUseCases findingUC;
    private final HistoryUseCases historyUC;
    private final ReportUseCases reportUC;
    private final SettingsUseCases settingsUC;
    private final MainFrame mainFrame;

    public NavigationController(
        ProjectUseCases projectUC, AssetUseCases assetUC, AuthorizationUseCases authUC,
        ScanUseCases scanUC, FindingUseCases findingUC, HistoryUseCases historyUC,
        ReportUseCases reportUC, SettingsUseCases settingsUC,
        MainFrame mainFrame
    ) {
        this.projectUC = projectUC;
        this.assetUC = assetUC;
        this.authUC = authUC;
        this.scanUC = scanUC;
        this.findingUC = findingUC;
        this.historyUC = historyUC;
        this.reportUC = reportUC;
        this.settingsUC = settingsUC;
        this.mainFrame = mainFrame;
    }

    public void navigateTo(String section) {
        mainFrame.showView(section);
        loadSectionData(section);
    }

    private void loadSectionData(String section) {
        switch (section) {
            case "dashboard" -> {
                DashboardView view = (DashboardView) getView("dashboard");
                if (view != null) view.load();
            }
            case "sites" -> {
                SitesView view = (SitesView) getView("sites");
                if (view != null) view.load();
            }
            case "vulnerabilities" -> {
                VulnerabilitiesView view = (VulnerabilitiesView) getView("vulnerabilities");
                if (view != null) view.load();
            }
            case "history" -> {
                HistoryView view = (HistoryView) getView("history");
                if (view != null) view.load();
            }
            case "reports" -> {
                ReportsView view = (ReportsView) getView("reports");
                if (view != null) view.load();
            }
            case "settings" -> {
                SettingsView view = (SettingsView) getView("settings");
                if (view != null) view.load();
            }
            case "analyze" -> {
                AnalyzeSiteView view = (AnalyzeSiteView) getView("analyze");
                if (view != null) view.reset();
            }
        }
    }

    private JPanel getView(String section) {
        // This would need access to MainFrame's views map
        // For now, return null - in real implementation, MainFrame would expose a getter
        return null;
    }

    // Getters for use cases
    public ProjectUseCases getProjectUC() { return projectUC; }
    public AssetUseCases getAssetUC() { return assetUC; }
    public AuthorizationUseCases getAuthUC() { return authUC; }
    public ScanUseCases getScanUC() { return scanUC; }
    public FindingUseCases getFindingUC() { return findingUC; }
    public HistoryUseCases getHistoryUC() { return historyUC; }
    public ReportUseCases getReportUC() { return reportUC; }
    public SettingsUseCases getSettingsUC() { return settingsUC; }
}