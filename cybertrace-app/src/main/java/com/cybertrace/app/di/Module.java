package com.cybertrace.app.di;

import com.cybertrace.application.usecase.*;
import com.cybertrace.application.service.ScanOrchestratorImpl;
import com.cybertrace.application.task.ProviderTask;
import com.cybertrace.core.domain.*;
import com.cybertrace.core.port.*;
import com.cybertrace.core.service.*;
import com.cybertrace.core.exception.*;
import com.cybertrace.integration.provider.*;
import com.cybertrace.integration.vulnradar.VulnRadarClient;
import com.cybertrace.integration.shodan.ShodanClient;
import com.cybertrace.integration.guardr.GuardrClient;
import com.cybertrace.persistence.*;
import com.cybertrace.persistence.repository.*;
import com.cybertrace.reporting.*;
import com.cybertrace.security.*;
import com.cybertrace.ui.controller.NavigationController;
import com.cybertrace.ui.main.MainFrame;

import javax.swing.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public class Module {
    // Config paths
    private final String dbPath;
    private final String keystorePath;
    private final char[] masterPassword;

    // Core services
    public final TargetValidatorImpl targetValidator;
    public final ScopeValidatorImpl scopeValidator;
    public final AuthorizationEnforcer authEnforcer;
    public final FindingCorrelator correlator;
    public final CredentialStore credentialManager;
    public final LogSanitizer logSanitizer;
    public final EventPublisher auditLogger;

    // Persistence
    public final SqliteDatabase database;
    public final ProjectRepository projectRepo;
    public final AssetRepository assetRepo;
    public final AuthorizationRepository authRepo;
    public final ScanRepository scanRepo;
    public final ScanResultRepository scanResultRepo;
    public final FindingRepository findingRepo;
    public final HistoryRepository historyRepo;
    public final ProviderRepository providerRepo;
    public final ReportRepository reportRepo;

    // Integration
    public final ProviderRegistry providerRegistry;
    public final VulnRadarClient vulnRadarClient;
    public final ShodanClient shodanClient;
    public final GuardrClient guardrClient;

    // Application
    public final ExecutorService executor;
    public final ScanOrchestratorImpl scanOrchestrator;

    // Use Cases
    public final ProjectUseCases projectUC;
    public final AssetUseCases assetUC;
    public final AuthorizationUseCases authUC;
    public final ScanUseCases scanUC;
    public final FindingUseCases findingUC;
    public final HistoryUseCases historyUC;
    public final ReportUseCases reportUC;
    public final SettingsUseCases settingsUC;

    // UI
    public final NavigationController navController;
    public final MainFrame mainFrame;

    public Module() {
        // Initialize config paths
        String userHome = System.getProperty("user.home");
        this.dbPath = Paths.get(userHome, ".cybertrace", "cybertrace.db").toString();
        this.keystorePath = Paths.get(userHome, ".cybertrace", "credentials.keystore").toString();
        this.masterPassword = promptForMasterPassword();

        // Initialize persistence
        this.database = new SqliteDatabase(dbPath);
        FlywayConfig.migrate(database.dataSource());

        this.projectRepo = new SqliteProjectRepository(database.dataSource());
        this.assetRepo = new SqliteAssetRepository(database.dataSource());
        this.authRepo = new SqliteAuthorizationRepository(database.dataSource());
        this.scanRepo = new SqliteScanRepository(database.dataSource());
        this.scanResultRepo = new SqliteScanResultRepository(database.dataSource());
        this.findingRepo = new SqliteFindingRepository(database.dataSource());
        this.historyRepo = new SqliteHistoryRepository(database.dataSource());
        this.providerRepo = new SqliteProviderRepository(database.dataSource());
        this.reportRepo = new SqliteReportRepository(database.dataSource());

        // Initialize core services
        this.targetValidator = new TargetValidatorImpl();
        this.scopeValidator = new ScopeValidatorImpl();
        this.authEnforcer = new AuthorizationEnforcerImpl(authRepo, targetValidator, scopeValidator);
        this.correlator = new FindingCorrelatorImpl();
        this.credentialManager = new CredentialManagerImpl(keystorePath, masterPassword);
        this.logSanitizer = new LogSanitizerImpl();
        this.auditLogger = new AuditLoggerImpl(Paths.get(userHome, ".cybertrace", "logs", "security-audit.log"));

        // Initialize integration
        this.providerRegistry = new ProviderRegistry();

        // Note: Provider clients are conditionally registered based on DEC-016, DEC-017
        // They will be registered when user configures API keys
        this.vulnRadarClient = null; // new VulnRadarClient(); // DEC-016
        this.shodanClient = new ShodanClient(); // DEC-006
        this.guardrClient = null; // new GuardrClient(); // DEC-017

        // Register configured providers
        registerConfiguredProviders();

    // Application services
    this.executor = Executors.newCachedThreadPool();
    this.scanOrchestrator = new ScanOrchestratorImpl(
        authEnforcer, scanRepo, assetRepo, providerRegistry, scanResultRepo,
        findingRepo, historyRepo, correlator, auditLogger, executor
    );

        // Use Cases
        this.projectUC = new ProjectUseCases(projectRepo);
        this.assetUC = new AssetUseCases(assetRepo, authRepo);
        this.authUC = new AuthorizationUseCases(authRepo);
        this.scanUC = new ScanUseCases(scanOrchestrator, scanRepo, assetRepo, authEnforcer);
        this.findingUC = new FindingUseCases(findingRepo, scanRepo);
        this.historyUC = new HistoryUseCases(historyRepo);
        this.reportUC = new ReportUseCases(reportRepo, findingRepo, scanRepo, projectRepo, assetRepo,
            new PdfReportGenerator(findingRepo, assetRepo, projectRepo, new HtmlReportGenerator(findingRepo, assetRepo, projectRepo)),
            new HtmlReportGenerator(findingRepo, assetRepo, projectRepo),
            new JsonReportGenerator(findingRepo, assetRepo, projectRepo),
            new SarifReportGenerator(findingRepo, assetRepo, projectRepo)
        );
        this.settingsUC = new SettingsUseCases(providerRepo, credentialManager, providerRegistry);

        // UI
        this.navController = new NavigationController(
            projectUC, assetUC, authUC, scanUC, findingUC, historyUC, reportUC, settingsUC, null
        );

        // MainFrame will be created after navController is set
        this.mainFrame = new MainFrame(
            projectUC, assetUC, authUC, scanUC, findingUC, historyUC, reportUC, settingsUC
        );

        // Update navController with mainFrame reference
        navController.getClass().getDeclaredFields()[0].setAccessible(true); // Hack to set mainFrame
        // In real implementation, use proper setter or constructor injection
    }

    private void registerConfiguredProviders() {
        // Register providers that have API keys configured
        for (ProviderConfig config : providerRepo.findEnabled()) {
            String apiKey = credentialManager.retrieve(config.providerId());
            if (apiKey != null && !apiKey.isBlank()) {
                ProviderConfig configWithKey = config.withApiKeyEncrypted(apiKey);
                switch (config.providerId()) {
                    case "vulnradar" -> providerRegistry.register(vulnRadarClient);
                    case "shodan" -> providerRegistry.register(shodanClient);
                    case "guardr" -> providerRegistry.register(guardrClient);
                }
            }
        }
    }

    private char[] promptForMasterPassword() {
        // In production, show a secure dialog to get master password
        // For now, return empty array (will be set via system property or config)
        String envPass = System.getProperty("cybertrace.master.password");
        return envPass != null ? envPass.toCharArray() : new char[0];
    }

    public void shutdown() {
        executor.shutdown();
        database.close();
    }
}