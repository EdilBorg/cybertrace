package com.cybertrace.integration.shodan;

import com.cybertrace.core.domain.ProviderConfig;
import com.cybertrace.core.domain.ScanProfile;
import com.cybertrace.core.domain.ScanScope;
import com.cybertrace.integration.provider.ProviderClient;
import com.cybertrace.core.exception.ProviderException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import com.fasterxml.jackson.databind.ObjectMapper;

public class ShodanClient implements ProviderClient {
    private static final String BASE_URL = "https://api.shodan.io";
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final HttpClient httpClient;
    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();

    public ShodanClient() {
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    }

    @Override
    public String providerId() {
        return "shodan";
    }

    @Override
    public String providerName() {
        return "Shodan";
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
                    .uri(URI.create(BASE_URL + "/api-info?key=" + apiKey))
                    .GET()
                    .timeout(Duration.ofSeconds(10))
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 401) {
                    return new ProviderClient.ProviderTestResult(false, "Invalid API key", 0);
                } else if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    // Parse response for query credits
                    var info = MAPPER.readValue(response.body(), ShodanInfo.class);
                    return new ProviderClient.ProviderTestResult(true, "Connected", info.queryCredits());
                } else {
                    return new ProviderClient.ProviderTestResult(false, "HTTP " + response.statusCode(), 0);
                }
            } catch (Exception e) {
                return new ProviderClient.ProviderTestResult(false, "Connection failed: " + e.getMessage(), 0);
            }
        });
    }

    @Override
    public CompletableFuture<ProviderClient.ProviderScanResult> startScan(ProviderConfig config, String url, ScanScope scope, ScanProfile profile) {
        // Shodan doesn't do "scans" in the same way - it looks up host information
        // We'll extract the host/IP from the URL and do a host lookup
        return CompletableFuture.supplyAsync(() -> {
            try {
                String host = extractHost(url);
                String apiKey = getApiKey(config);

                // Resolve hostname to IP if needed
                String targetIp = resolveToIp(host);

                // Check cache first (24h TTL)
                CacheEntry cached = cache.get(targetIp);
                if (cached != null && !cached.isExpired()) {
                    return buildScanResultFromCache(cached);
                }

                // Query Shodan host info
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/shodan/host/" + targetIp + "?key=" + apiKey))
                    .GET()
                    .timeout(Duration.ofSeconds(30))
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 404) {
                    // Host not in Shodan database
                    return new ProviderClient.ProviderScanResult(
                        "shodan-" + targetIp,
                        ProviderClient.ScanStatus.COMPLETED,
                        List.of(),
                        null,
                        Duration.ZERO
                    );
                } else if (response.statusCode() == 401) {
                    throw new ProviderException(ProviderException.Code.UNAUTHORIZED, "Invalid API key");
                } else if (response.statusCode() == 429) {
                    throw new ProviderException(ProviderException.Code.QUOTA_EXCEEDED, "Rate limited");
                } else if (response.statusCode() >= 400) {
                    throw new ProviderException(ProviderException.Code.PROVIDER_ERROR, "HTTP " + response.statusCode());
                }

                ShodanHostResponse hostResponse = MAPPER.readValue(response.body(), ShodanHostResponse.class);
                cache.put(targetIp, new CacheEntry(hostResponse, System.currentTimeMillis() + Duration.ofHours(24).toMillis()));

                return buildScanResult(hostResponse);
            } catch (Exception e) {
                if (e instanceof ProviderException) throw e;
                throw new ProviderException(ProviderException.Code.NETWORK_ERROR, "Shodan lookup failed: " + e.getMessage(), e);
            }
        });
    }

    @Override
    public CompletableFuture<ProviderClient.ProviderScanStatus> pollStatus(ProviderConfig config, String providerScanId) {
        // Shodan lookups are synchronous, so status is always COMPLETED or FAILED
        return CompletableFuture.completedFuture(
            new ProviderClient.ProviderScanStatus(
                ProviderClient.ScanStatus.COMPLETED,
                "Shodan lookup completed",
                100
            )
        );
    }

    @Override
    public ProviderClient.ProviderScanResult getResult(ProviderConfig config, String providerScanId) {
        // For Shodan, the scanId is the IP address
        return startScan(config, "", null, ScanProfile.STANDARD).join();
    }

    @Override
    public void cancelScan(ProviderConfig config, String providerScanId) {
        // No-op for Shodan
    }

    private String getApiKey(ProviderConfig config) {
        return config.apiKeyEncrypted();
    }

    private String extractHost(String url) {
        try {
            return new java.net.URI(url).getHost();
        } catch (Exception e) {
            return url;
        }
    }

    private String resolveToIp(String host) {
        try {
            java.net.InetAddress[] addresses = java.net.InetAddress.getAllByName(host);
            if (addresses.length > 0) {
                return addresses[0].getHostAddress();
            }
        } catch (Exception e) {
            // Ignore
        }
        return host;
    }

    private ProviderClient.ProviderScanResult buildScanResultFromCache(CacheEntry cached) {
        return buildScanResult(cached.response());
    }

    private ProviderClient.ProviderScanResult buildScanResult(ShodanHostResponse response) {
        List<ProviderClient.ProviderFinding> findings = response.data().stream().flatMap(data -> {
            // Create findings from Shodan data (informational, not vulnerabilities)
            return data.port().map(port -> {
                String title = "Open Port: " + port + " (" + data.product().orElse("unknown") + ")";
                String description = "Service: " + data.product().orElse("unknown") +
                    " | Version: " + data.version().orElse("unknown") +
                    " | Transport: " + data.transport().orElse("tcp");

                return new ProviderClient.ProviderFinding(
                    "shodan-port-" + port,
                    title,
                    description,
                    com.cybertrace.core.domain.Finding.Severity.INFO,
                    com.cybertrace.core.domain.Finding.Confidence.HIGH,
                    "Infrastructure",
                    null,
                    null,
                    "Port: " + port + ", Service: " + data.product().orElse("unknown"),
                    List.of("Review if this port should be publicly accessible"),
                    List.of("https://www.shodan.io/host/" + response.ipStr())
                );
            }).stream();
        }).toList();

        return new ProviderClient.ProviderScanResult(
            "shodan-" + response.ipStr(),
            ProviderClient.ScanStatus.COMPLETED,
            findings,
            null,
            Duration.ZERO
        );
    }

    // DTOs
    private record ShodanInfo(int queryCredits, int scanCredits) {}
    private record ShodanHostResponse(String ipStr, List<ShodanHostData> data) {}
    private record ShodanHostData(
        Integer port,
        String transport,
        String product,
        String version,
        String org,
        String isp,
        String countryCode,
        List<String> hostnames,
        List<VulnInfo> vulns
    ) {
        java.util.Optional<Integer> port() { return java.util.Optional.ofNullable(port); }
        java.util.Optional<String> product() { return java.util.Optional.ofNullable(product); }
        java.util.Optional<String> version() { return java.util.Optional.ofNullable(version); }
        java.util.Optional<String> transport() { return java.util.Optional.ofNullable(transport); }
    }
    private record VulnInfo(String cve, String summary, Double cvss) {}

    private record CacheEntry(ShodanHostResponse response, long expiresAt) {
        boolean isExpired() { return System.currentTimeMillis() > expiresAt; }
    }
}