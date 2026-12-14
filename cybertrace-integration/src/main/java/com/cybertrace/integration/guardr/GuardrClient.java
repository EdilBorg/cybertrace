package com.cybertrace.integration.guardr;

import com.cybertrace.core.domain.ProviderConfig;
import com.cybertrace.core.domain.ScanProfile;
import com.cybertrace.core.domain.ScanScope;
import com.cybertrace.integration.provider.ProviderClient;
import com.cybertrace.core.exception.ProviderException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.fasterxml.jackson.databind.ObjectMapper;

public class GuardrClient implements ProviderClient {
    private static final String BASE_URL = "https://api.guardr.io/v1/";
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final HttpClient httpClient;

    public GuardrClient() {
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();
    }

    @Override
    public String providerId() {
        return "guardr";
    }

    @Override
    public String providerName() {
        return "Guardr";
    }

    @Override
    public boolean isConfigured(ProviderConfig config) {
        return config.apiKeyEncrypted() != null && !config.apiKeyEncrypted().isBlank();
    }

    @Override
    public CompletableFuture<ProviderClient.ProviderTestResult> testConnection(ProviderConfig config) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String apiKey = getApiKey(config);
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "account"))
                    .header("X-API-Key", apiKey)
                    .GET()
                    .timeout(Duration.ofSeconds(10))
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 401) {
                    return new ProviderClient.ProviderTestResult(false, "Invalid API key", 0);
                } else if (response.statusCode() == 429) {
                    return new ProviderClient.ProviderTestResult(false, "Rate limited", 0);
                } else if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    var account = MAPPER.readValue(response.body(), AccountResponse.class);
                    return new ProviderClient.ProviderTestResult(true, "Connected: " + account.plan(), account.quota().burstPerMinute());
                } else {
                    return new ProviderClient.ProviderTestResult(false, "HTTP " + response.statusCode(), 0);
                }
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Connection failed: " + e.getMessage(), e));
            } catch (Exception e) {
                throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Connection failed: " + e.getMessage(), e));
            }
        });
    }

    @Override
    public CompletableFuture<ProviderClient.ProviderScanResult> startScan(ProviderConfig config, String url, ScanScope scope, ScanProfile profile) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String apiKey = getApiKey(config);
                String domain = extractDomain(url);

                String requestBody = MAPPER.writeValueAsString(new ScanRequest(domain, scope.allowedPaths().isEmpty() ? "/" : scope.allowedPaths().get(0)));

                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "scan"))
                    .header("X-API-Key", apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .timeout(Duration.ofSeconds(60))
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 401) {
                    throw new RuntimeException(new ProviderException(ProviderException.Code.UNAUTHORIZED, "Invalid API key"));
                } else if (response.statusCode() == 429) {
                    throw new RuntimeException(new ProviderException(ProviderException.Code.QUOTA_EXCEEDED, "Quota exceeded"));
                } else if (response.statusCode() >= 400) {
                    throw new RuntimeException(new ProviderException(ProviderException.Code.PROVIDER_ERROR, "HTTP " + response.statusCode()));
                }

                ScanResponse scanResponse;
                try {
                    scanResponse = MAPPER.readValue(response.body(), ScanResponse.class);
                } catch (IOException e) {
                    throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Failed to parse response: " + e.getMessage(), e));
                }
                return new ProviderClient.ProviderScanResult(
                    scanResponse.domain(),
                    ProviderClient.ScanStatus.COMPLETED,
                    mapFindings(scanResponse),
                    null,
                    Duration.ZERO
                );
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Network error: " + e.getMessage(), e));
            } catch (Exception e) {
                if (e instanceof RuntimeException && e.getCause() instanceof ProviderException) {
                    throw e;
                }
                throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Failed to start scan: " + e.getMessage(), e));
            }
        });
    }

    @Override
    public CompletableFuture<ProviderClient.ProviderScanStatus> pollStatus(ProviderConfig config, String providerScanId) {
        // Guardr scans are synchronous in the API
        return CompletableFuture.completedFuture(
            new ProviderClient.ProviderScanStatus(
                ProviderClient.ScanStatus.COMPLETED,
                "Guardr scan completed",
                100
            )
        );
    }

    @Override
    public ProviderClient.ProviderScanResult getResult(ProviderConfig config, String providerScanId) {
        try {
            String apiKey = getApiKey(config);
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "scan/" + providerScanId))
                .header("X-API-Key", apiKey)
                .GET()
                .timeout(Duration.ofSeconds(30))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 404) {
                return new ProviderClient.ProviderScanResult(
                    providerScanId,
                    ProviderClient.ScanStatus.FAILED,
                    List.of(),
                    "Scan not found",
                    Duration.ZERO
                );
            } else if (response.statusCode() >= 400) {
                throw new RuntimeException(new ProviderException(ProviderException.Code.PROVIDER_ERROR, "HTTP " + response.statusCode()));
            }

            ScanResponse scanResponse;
            try {
                scanResponse = MAPPER.readValue(response.body(), ScanResponse.class);
            } catch (IOException e) {
                throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Failed to parse response: " + e.getMessage(), e));
            }
            return new ProviderClient.ProviderScanResult(
                providerScanId,
                ProviderClient.ScanStatus.COMPLETED,
                mapFindings(scanResponse),
                null,
                Duration.ZERO
            );
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Network error: " + e.getMessage(), e));
        } catch (Exception e) {
            throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Failed to get result: " + e.getMessage(), e));
        }
    }

    @Override
    public void cancelScan(ProviderConfig config, String providerScanId) {
        // Guardr doesn't support scan cancellation via API
    }

    private String getApiKey(ProviderConfig config) {
        return config.apiKeyEncrypted();
    }

    private String extractDomain(String url) {
        try {
            return new java.net.URI(url).getHost();
        } catch (Exception e) {
            return url;
        }
    }

    private List<ProviderClient.ProviderFinding> mapFindings(ScanResponse response) {
        return response.issues().stream().map(issue -> new ProviderClient.ProviderFinding(
            "guardr-" + issue.title().toLowerCase().replaceAll("[^a-z0-9]", "-"),
            issue.title(),
            issue.description(),
            mapSeverity(issue.severity()),
            com.cybertrace.core.domain.Finding.Confidence.HIGH,
            issue.category(),
            null,
            null,
            issue.remediation().summary(),
            issue.remediation().snippets().stream().map(s -> s.code()).toList(),
            issue.remediation().references() != null ? issue.remediation().references() : List.of()
        )).toList();
    }

    private com.cybertrace.core.domain.Finding.Severity mapSeverity(String severity) {
        return switch (severity.toLowerCase()) {
            case "critical" -> com.cybertrace.core.domain.Finding.Severity.CRITICAL;
            case "high" -> com.cybertrace.core.domain.Finding.Severity.HIGH;
            case "medium" -> com.cybertrace.core.domain.Finding.Severity.MEDIUM;
            case "low" -> com.cybertrace.core.domain.Finding.Severity.LOW;
            default -> com.cybertrace.core.domain.Finding.Severity.INFO;
        };
    }

    // DTOs
    private record ScanRequest(String domain, String path) {}
    private record ScanResponse(
        String domain,
        String scannedAt,
        String grade,
        int score,
        java.util.Map<String, Integer> categories,
        List<Issue> issues,
        boolean issuesTruncated,
        int totalIssues,
        List<String> secretsFound
    ) {}
    private record Issue(
        String title,
        String severity,
        String category,
        String description,
        Remediation remediation
    ) {}
    private record Remediation(
        String summary,
        String effort,
        List<Snippet> snippets,
        List<String> references
    ) {}
    private record Snippet(String language, String code) {}
    private record AccountResponse(String plan, Quota quota, List<ApiKeyInfo> keys) {}
    private record Quota(int scanWindow, int burstPerMinute) {}
    private record ApiKeyInfo(String keyId, String display, String label, String createdAt, String lastUsedAt, boolean revoked) {}
}