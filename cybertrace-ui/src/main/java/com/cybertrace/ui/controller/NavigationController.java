package com.cybertrace.ui.controller;

import com.cybertrace.application.usecase.*;
import com.cybertrace.ui.main.MainFrame;
import com.cybertrace.ui.view.AnalyzeSiteView;
import com.cybertrace.ui.view.Refreshable;

import javax.swing.*;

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

    public NavigationController(ProjectUseCases projectUC, AssetUseCases assetUC, AuthorizationUseCases authUC,
                                ScanUseCases scanUC, FindingUseCases findingUC, HistoryUseCases historyUC,
                                ReportUseCases reportUC, SettingsUseCases settingsUC,
                                MainFrame mainFrame) {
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
        JPanel view = mainFrame.getView(section);
        if (view instanceof Refreshable refreshable) {
            refreshable.refresh();
        }
        if (view instanceof AnalyzeSiteView analyze && "analyze".equals(section)) {
            analyze.onShown();
        }
    }

    public ProjectUseCases getProjectUC() { return projectUC; }
    public AssetUseCases getAssetUC() { return assetUC; }
    public AuthorizationUseCases getAuthUC() { return authUC; }
    public ScanUseCases getScanUC() { return scanUC; }
    public FindingUseCases getFindingUC() { return findingUC; }
    public HistoryUseCases getHistoryUC() { return historyUC; }
    public ReportUseCases getReportUC() { return reportUC; }
    public SettingsUseCases getSettingsUC() { return settingsUC; }
}
