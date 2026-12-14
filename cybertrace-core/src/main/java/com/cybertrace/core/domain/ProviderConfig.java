package com.cybertrace.core.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record ProviderConfig(
    String providerId,
    boolean enabled,
    String apiKeyEncrypted,
    List<String> defaultScanners,
    int quotaLimit,
    int quotaWindowSeconds
) {
    @JsonCreator
    public ProviderConfig(
        @JsonProperty("providerId") String providerId,
        @JsonProperty("enabled") boolean enabled,
        @JsonProperty("apiKeyEncrypted") String apiKeyEncrypted,
        @JsonProperty("defaultScanners") List<String> defaultScanners,
        @JsonProperty("quotaLimit") int quotaLimit,
        @JsonProperty("quotaWindowSeconds") int quotaWindowSeconds
    ) {
        this.providerId = providerId;
        this.enabled = enabled;
        this.apiKeyEncrypted = apiKeyEncrypted;
        this.defaultScanners = defaultScanners != null ? List.copyOf(defaultScanners) : List.of();
        this.quotaLimit = Math.max(0, quotaLimit);
        this.quotaWindowSeconds = Math.max(0, quotaWindowSeconds);
    }

    public ProviderConfig withApiKeyEncrypted(String encryptedKey) {
        return new ProviderConfig(providerId, enabled, encryptedKey, defaultScanners, quotaLimit, quotaWindowSeconds);
    }

    public ProviderConfig withEnabled(boolean enabled) {
        return new ProviderConfig(providerId, enabled, apiKeyEncrypted, defaultScanners, quotaLimit, quotaWindowSeconds);
    }
}