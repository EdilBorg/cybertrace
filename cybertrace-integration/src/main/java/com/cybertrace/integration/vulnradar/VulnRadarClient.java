package com.cybertrace.integration.vulnradar;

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

public class VulnRadarClient implements ProviderClient {
    private static final String BASE_URL = "https://vulnradar.dev/api/v3/";
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final HttpClient httpClient;

    public VulnRadarClient() {
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();
    }

    @Override
    public String providerId() {
        return "vulnradar";
    }

    @Override
    public String providerName() {
        return "VulnRadar";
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
                // Use a read-only account info endpoint for connection testing
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "account"))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .GET()
                    .timeout(Duration.ofSeconds(10))
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 401) {
                    return new ProviderClient.ProviderTestResult(false, "Invalid API key", 0);
                } else if (response.statusCode() == 429) {
                    return new ProviderClient.ProviderTestResult(false, "Rate limited", 0);
                } else if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    var account = MAPPER.readValue(response.body(), AccountInfo.class);
                    return new ProviderClient.ProviderTestResult(true, "Connected: " + account.plan(), account.quota().remaining());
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
                List<String> scanners = getScannersForProfile(profile, config);

                String requestBody = MAPPER.writeValueAsString(new ScanRequest(url, scanners));

                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "scan"))
                    .header("Authorization", "Bearer " + apiKey)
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
                    scanResponse.scanId(),
                    ProviderClient.ScanStatus.PENDING,
                    List.of(),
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
        return CompletableFuture.supplyAsync(() -> {
            try {
                String apiKey = getApiKey(config);
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "scan/status/" + providerScanId))
                    .header("Authorization", "Bearer " + apiKey)
                    .GET()
                    .timeout(Duration.ofSeconds(30))
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 404) {
                    return new ProviderClient.ProviderScanStatus(ProviderClient.ScanStatus.FAILED, "Scan not found", 0);
                } else if (response.statusCode() == 429) {
                    return new ProviderClient.ProviderScanStatus(ProviderClient.ScanStatus.QUOTA_EXCEEDED, "Rate limited", 0);
                } else if (response.statusCode() >= 400) {
                    return new ProviderClient.ProviderScanStatus(ProviderClient.ScanStatus.FAILED, "HTTP " + response.statusCode(), 0);
                }

                StatusResponse statusResponse;
                try {
                    statusResponse = MAPPER.readValue(response.body(), StatusResponse.class);
                } catch (IOException e) {
                    throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Failed to parse response: " + e.getMessage(), e));
                }
                ProviderClient.ScanStatus status = mapStatus(statusResponse.status());
                int progress = calculateProgress(statusResponse);

                return new ProviderClient.ProviderScanStatus(status, statusResponse.message(), progress);
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Network error: " + e.getMessage(), e));
            } catch (Exception e) {
                if (e instanceof RuntimeException && e.getCause() instanceof ProviderException) {
                    throw e;
                }
                throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Poll status failed: " + e.getMessage(), e));
            }
        });
    }

    @Override
    public ProviderClient.ProviderScanResult getResult(ProviderConfig config, String providerScanId) {
        try {
            String apiKey = getApiKey(config);
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "scan/" + providerScanId))
                .header("Authorization", "Bearer " + apiKey)
                .GET()
                .timeout(Duration.ofSeconds(30))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 400) {
                throw new RuntimeException(new ProviderException(ProviderException.Code.PROVIDER_ERROR, "HTTP " + response.statusCode()));
            }

            ScanResultResponse resultResponse;
            try {
                resultResponse = MAPPER.readValue(response.body(), ScanResultResponse.class);
            } catch (IOException e) {
                throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Failed to parse response: " + e.getMessage(), e));
            }
            List<ProviderClient.ProviderFinding> findings = mapFindings(resultResponse.findings());

            return new ProviderClient.ProviderScanResult(
                providerScanId,
                ProviderClient.ScanStatus.COMPLETED,
                findings,
                null,
                Duration.ofMillis(resultResponse.duration())
            );
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Network error: " + e.getMessage(), e));
        } catch (Exception e) {
            throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Failed to get result: " + e.getMessage(), e));
        }
    }

    @Override
    public void cancelScan(ProviderConfig config, String providerScanId) {
        try {
            String apiKey = getApiKey(config);
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "scan/" + providerScanId))
                .header("Authorization", "Bearer " + apiKey)
                .DELETE()
                .timeout(Duration.ofSeconds(30))
                .build();

            httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            // Ignore cancel errors
        }
    }

    private String getApiKey(ProviderConfig config) {
        // In real implementation, this would decrypt the key using CredentialManager
        // For now, return the encrypted value directly (will be replaced with real decryption)
        return config.apiKeyEncrypted();
    }

    private List<String> getScannersForProfile(ScanProfile profile, ProviderConfig config) {
        List<String> scanners = config.defaultScanners();
        if (scanners == null || scanners.isEmpty()) {
            scanners = switch (profile) {
                case QUICK -> List.of("headers", "tls", "cookies");
                case STANDARD -> List.of("headers", "ssl", "tls", "content", "cookies", "config", "info-disclosure", "dns");
                case DEEP -> List.of("headers", "ssl", "tls", "content", "cookies", "config", "info-disclosure", "dns",
                    "email", "api", "code", "secrets", "ai-code", "client-side", "supply-chain", "host-validation", "reputation");
            };
        }
        return scanners;
    }

    private ProviderClient.ScanStatus mapStatus(String vulnRadarStatus) {
        return switch (vulnRadarStatus.toLowerCase()) {
            case "pending", "queued" -> ProviderClient.ScanStatus.PENDING;
            case "running", "scanning" -> ProviderClient.ScanStatus.RUNNING;
            case "completed", "finished" -> ProviderClient.ScanStatus.COMPLETED;
            case "failed", "error" -> ProviderClient.ScanStatus.FAILED;
            case "quota_exceeded" -> ProviderClient.ScanStatus.QUOTA_EXCEEDED;
            case "cancelled" -> ProviderClient.ScanStatus.CANCELLED;
            default -> ProviderClient.ScanStatus.RUNNING;
        };
    }

    private int calculateProgress(StatusResponse status) {
        // VulnRadar doesn't provide progress percentage, estimate based on status
        return switch (status.status().toLowerCase()) {
            case "pending", "queued" -> 0;
            case "running", "scanning" -> 50;
            case "completed", "finished" -> 100;
            case "failed", "error" -> 100;
            default -> 0;
        };
    }

    private List<ProviderClient.ProviderFinding> mapFindings(List<VulnRadarFinding> findings) {
        return findings.stream().map(f -> new ProviderClient.ProviderFinding(
            f.id(),
            f.title(),
            f.description(),
            mapSeverity(f.severity()),
            mapConfidence(f.confidence()),
            f.category(),
            f.cweId(),
            f.cvssVector(),
            f.evidence(),
            f.fixSteps(),
            f.references()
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

    private com.cybertrace.core.domain.Finding.Confidence mapConfidence(String confidence) {
        return switch (confidence.toLowerCase()) {
            case "high" -> com.cybertrace.core.domain.Finding.Confidence.HIGH;
            case "medium" -> com.cybertrace.core.domain.Finding.Confidence.MEDIUM;
            case "low" -> com.cybertrace.core.domain.Finding.Confidence.LOW;
            default -> com.cybertrace.core.domain.Finding.Confidence.FALSE_POSITIVE;
        };
    }

    // Request/Response DTOs
    private record ScanRequest(String url, List<String> scanners) {}
    private record ScanResponse(String scanId) {}
    private record StatusResponse(String status, String message) {}
    private record ScanResultResponse(long duration, List<VulnRadarFinding> findings) {}
    private record VulnRadarFinding(
        String id, String title, String description, String severity, String confidence,
        String category, String cweId, String cvssVector, String evidence,
        List<String> fixSteps, List<String> references
    ) {}

    // Account info DTOs for connection testing
    private record AccountInfo(String plan, QuotaInfo quota) {}
    private record QuotaInfo(int used, int remaining, int limit) {}
}