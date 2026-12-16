package com.cybertrace.application.usecase;

import com.cybertrace.core.domain.ProviderConfig;
import com.cybertrace.core.port.ProviderRepository;
import com.cybertrace.core.port.CredentialStore;
import com.cybertrace.integration.provider.ProviderClient;
import com.cybertrace.integration.provider.ProviderRegistry;
import com.cybertrace.core.exception.CredentialException;
import com.cybertrace.core.exception.ValidationException;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class SettingsUseCases {
    private final ProviderRepository providerRepo;
    private final CredentialStore credentialStore;
    private final ProviderRegistry providerRegistry;
    private final Map<String, ProviderClient> providerClients;

    public SettingsUseCases(ProviderRepository providerRepo, CredentialStore credentialStore,
                            ProviderRegistry providerRegistry, Map<String, ProviderClient> providerClients) {
        this.providerRepo = providerRepo;
        this.credentialStore = credentialStore;
        this.providerRegistry = providerRegistry;
        this.providerClients = providerClients;
    }

    public Optional<ProviderConfig> getProviderConfig(String providerId) {
        return providerRepo.findById(providerId);
    }

    public List<ProviderConfig> listProviderConfigs() {
        return providerRepo.findAll();
    }

    public void updateProviderConfig(String providerId, ProviderConfig config) {
        if (config.apiKeyEncrypted() != null && !config.apiKeyEncrypted().isBlank() && !"[ENCRYPTED]".equals(config.apiKeyEncrypted())) {
            // Store the API key securely
            credentialStore.store(providerId, config.apiKeyEncrypted());
            // Create new config without the plaintext key
            config = config.withApiKeyEncrypted("[ENCRYPTED]");
        }
        providerRepo.save(config);

        // Register provider if enabled and has API key
        if (config.enabled()) {
            String apiKey = credentialStore.retrieve(providerId);
            if (apiKey != null && !apiKey.isBlank()) {
                ProviderClient client = providerClients.get(providerId);
                if (client != null && !providerRegistry.isRegistered(providerId)) {
                    providerRegistry.register(client);
                }
            }
        }
    }

    public void deleteProviderConfig(String providerId) {
        credentialStore.delete(providerId);
        providerRepo.deleteById(providerId);
    }

    public CompletableFuture<ProviderClient.ProviderTestResult> testProviderConnection(String providerId) {
        Optional<ProviderConfig> configOpt = providerRepo.findById(providerId);
        if (configOpt.isEmpty()) {
            return CompletableFuture.completedFuture(
                new ProviderClient.ProviderTestResult(false, "Provider not configured", 0)
            );
        }

        ProviderConfig config = configOpt.get();
        String apiKey = credentialStore.retrieve(providerId);
        if (apiKey == null || apiKey.isBlank()) {
            return CompletableFuture.completedFuture(
                new ProviderClient.ProviderTestResult(false, "No API key stored", 0)
            );
        }

        // Create config with decrypted key for testing
        ProviderConfig testConfig = config.withApiKeyEncrypted(apiKey);
        // Try to get client from registry first, then from providerClients map
        ProviderClient client = providerRegistry.get(providerId);
        if (client == null) {
            client = providerClients.get(providerId);
        }
        if (client == null) {
            return CompletableFuture.completedFuture(
                new ProviderClient.ProviderTestResult(false, "Provider client not available", 0)
            );
        }

        return client.testConnection(testConfig);
    }

    public void enableProvider(String providerId) {
        providerRepo.findById(providerId)
            .ifPresent(config -> {
                String apiKey = credentialStore.retrieve(providerId);
                if (apiKey != null && !apiKey.isBlank()) {
                    ProviderClient client = providerRegistry.get(providerId);
                    if (client == null) {
                        client = providerClients.get(providerId);
                    }
                    if (client != null && !providerRegistry.isRegistered(providerId)) {
                        providerRegistry.register(client);
                    }
                }
                providerRepo.save(config.withEnabled(true));
            });
    }

    public void disableProvider(String providerId) {
        providerRepo.findById(providerId)
            .ifPresent(config -> {
                if (providerRegistry.isRegistered(providerId)) {
                    providerRegistry.unregister(providerId);
                }
                providerRepo.save(config.withEnabled(false));
            });
    }

    public record AppSettings(
        String language,
        String theme,
        String density,
        boolean sidebarExpanded,
        int connectTimeoutSeconds,
        int readTimeoutSeconds,
        int maxRedirects,
        String userAgent
    ) {}
}