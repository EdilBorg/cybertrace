package com.cybertrace.integration.shodan;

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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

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
                } else if (response.statusCode() == 403) {
                    return new ProviderClient.ProviderTestResult(false, "Access forbidden - check subscription permissions", 0);
                } else if (response.statusCode() == 429) {
                    return new ProviderClient.ProviderTestResult(false, "Rate limited", 0);
                } else if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    var info = MAPPER.readValue(response.body(), ShodanInfo.class);
                    return new ProviderClient.ProviderTestResult(true, "Connected", info.queryCredits());
                } else if (response.statusCode() >= 500) {
                    return new ProviderClient.ProviderTestResult(false, "Shodan service unavailable (HTTP " + response.statusCode() + ")", 0);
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
                String host = extractHost(url);
                String apiKey = getApiKey(config);

                String targetIp = resolveToIp(host);

                CacheEntry cached = cache.get(targetIp);
                if (cached != null && !cached.isExpired()) {
                    return buildScanResultFromCache(cached);
                }

                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/shodan/host/" + targetIp + "?key=" + apiKey))
                    .GET()
                    .timeout(Duration.ofSeconds(30))
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 404) {
                    return new ProviderClient.ProviderScanResult(
                        "shodan-" + targetIp,
                        ProviderClient.ScanStatus.COMPLETED,
                        List.of(),
                        null,
                        Duration.ZERO
                    );
                } else if (response.statusCode() == 401) {
                    throw new RuntimeException(new ProviderException(ProviderException.Code.UNAUTHORIZED, "Invalid API key"));
                } else if (response.statusCode() == 403) {
                    throw new RuntimeException(new ProviderException(ProviderException.Code.PROVIDER_ERROR, "Access forbidden - subscription does not include host lookups"));
                } else if (response.statusCode() == 429) {
                    throw new RuntimeException(new ProviderException(ProviderException.Code.QUOTA_EXCEEDED, "Rate limited"));
                } else if (response.statusCode() >= 400) {
                    throw new RuntimeException(new ProviderException(ProviderException.Code.PROVIDER_ERROR, "HTTP " + response.statusCode()));
                }

                ShodanHostResponse hostResponse;
                try {
                    hostResponse = MAPPER.readValue(response.body(), ShodanHostResponse.class);
                } catch (IOException e) {
                    throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Failed to parse response: " + e.getMessage(), e));
                }
                cache.put(targetIp, new CacheEntry(hostResponse, System.currentTimeMillis() + Duration.ofHours(24).toMillis()));

                return buildScanResult(hostResponse);
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Network error: " + e.getMessage(), e));
            } catch (Exception e) {
                if (e instanceof RuntimeException && e.getCause() instanceof ProviderException) {
                    throw e;
                }
                throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Shodan lookup failed: " + e.getMessage(), e));
            }
        });
    }

    @Override
    public CompletableFuture<ProviderClient.ProviderScanStatus> pollStatus(ProviderConfig config, String providerScanId) {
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
        // Shodan is synchronous - the result was already fetched in startScan and cached
        // Extract IP from providerScanId (format: "shodan-<ip>")
        String ip = providerScanId.startsWith("shodan-") ? providerScanId.substring(7) : providerScanId;
        
        CacheEntry cached = cache.get(ip);
        if (cached != null && !cached.isExpired()) {
            return buildScanResultFromCache(cached);
        }
        
        // If not in cache (shouldn't happen for synchronous flow), fetch it
        try {
            String apiKey = getApiKey(config);
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/shodan/host/" + ip + "?key=" + apiKey))
                .GET()
                .timeout(Duration.ofSeconds(30))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 404) {
                return new ProviderClient.ProviderScanResult(
                    providerScanId,
                    ProviderClient.ScanStatus.COMPLETED,
                    List.of(),
                    null,
                    Duration.ZERO
                );
            } else if (response.statusCode() == 401) {
                throw new RuntimeException(new ProviderException(ProviderException.Code.UNAUTHORIZED, "Invalid API key"));
            } else if (response.statusCode() == 403) {
                throw new RuntimeException(new ProviderException(ProviderException.Code.PROVIDER_ERROR, "Access forbidden - subscription does not include host lookups"));
            } else if (response.statusCode() == 429) {
                throw new RuntimeException(new ProviderException(ProviderException.Code.QUOTA_EXCEEDED, "Rate limited"));
            } else if (response.statusCode() >= 400) {
                throw new RuntimeException(new ProviderException(ProviderException.Code.PROVIDER_ERROR, "HTTP " + response.statusCode()));
            }

            ShodanHostResponse hostResponse;
            try {
                hostResponse = MAPPER.readValue(response.body(), ShodanHostResponse.class);
            } catch (IOException e) {
                throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Failed to parse response: " + e.getMessage(), e));
            }
            cache.put(ip, new CacheEntry(hostResponse, System.currentTimeMillis() + Duration.ofHours(24).toMillis()));

            return buildScanResult(hostResponse);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Network error: " + e.getMessage(), e));
        } catch (Exception e) {
            if (e instanceof RuntimeException && e.getCause() instanceof ProviderException) {
                throw e;
            }
            throw new RuntimeException(new ProviderException(ProviderException.Code.NETWORK_ERROR, "Shodan lookup failed: " + e.getMessage(), e));
        }
    }

    @Override
    public void cancelScan(ProviderConfig config, String providerScanId) {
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
        }
        return host;
    }

    private ProviderClient.ProviderScanResult buildScanResultFromCache(CacheEntry cached) {
        return buildScanResult(cached.response());
    }

    private ProviderClient.ProviderScanResult buildScanResult(ShodanHostResponse response) {
        List<ProviderClient.ProviderFinding> findings = new ArrayList<>();
        
        // Port/service findings
        findings.addAll(response.data().stream()
            .filter(data -> data.port() != null)
            .map(data -> new ProviderClient.ProviderFinding(
                "shodan-port-" + data.port(),
                "Open Port: " + data.port() + " (" + Optional.ofNullable(data.product()).orElse("unknown") + ")",
                "Service: " + Optional.ofNullable(data.product()).orElse("unknown") +
                    " | Version: " + Optional.ofNullable(data.version()).orElse("unknown") +
                    " | Transport: " + Optional.ofNullable(data.transport()).orElse("tcp"),
                com.cybertrace.core.domain.Finding.Severity.INFO,
                com.cybertrace.core.domain.Finding.Confidence.HIGH,
                "Infrastructure",
                null,
                null,
                "Port: " + data.port() + ", Service: " + Optional.ofNullable(data.product()).orElse("unknown"),
                List.of("Review if this port should be publicly accessible"),
                List.of("https://www.shodan.io/host/" + response.ipStr())
            ))
            .collect(Collectors.toList()));
        
        // Vulnerability findings from Shodan
        for (ShodanHostData data : response.data()) {
            if (data.vulns() != null) {
                for (VulnInfo vuln : data.vulns()) {
                    String cveId = vuln.cve();
                    String summary = vuln.summary() != null ? vuln.summary() : "No description available";
                    Double cvss = vuln.cvss();
                    
                    com.cybertrace.core.domain.Finding.Severity severity = com.cybertrace.core.domain.Finding.Severity.INFO;
                    if (cvss != null) {
                        if (cvss >= 9.0) severity = com.cybertrace.core.domain.Finding.Severity.CRITICAL;
                        else if (cvss >= 7.0) severity = com.cybertrace.core.domain.Finding.Severity.HIGH;
                        else if (cvss >= 4.0) severity = com.cybertrace.core.domain.Finding.Severity.MEDIUM;
                        else severity = com.cybertrace.core.domain.Finding.Severity.LOW;
                    }
                    
                    findings.add(new ProviderClient.ProviderFinding(
                        "shodan-vuln-" + cveId,
                        "Vulnerability: " + cveId,
                        summary + (data.port() != null ? " (Port: " + data.port() + ")" : ""),
                        severity,
                        com.cybertrace.core.domain.Finding.Confidence.MEDIUM,
                        "Vulnerability",
                        cveId.replace("CVE-", ""),
                        null,
                        "CVE: " + cveId + ", CVSS: " + (cvss != null ? cvss : "N/A") + ", Port: " + (data.port() != null ? data.port() : "N/A"),
                        List.of("Verify if this vulnerability applies to your environment", "Apply vendor patches if available"),
                        List.of("https://nvd.nist.gov/vuln/detail/" + cveId, "https://www.shodan.io/host/" + response.ipStr())
                    ));
                }
            }
        }

        return new ProviderClient.ProviderScanResult(
            "shodan-" + response.ipStr(),
            ProviderClient.ScanStatus.COMPLETED,
            findings,
            null,
            Duration.ZERO
        );
    }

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
    ) {}
    private record VulnInfo(String cve, String summary, Double cvss) {}

    private record CacheEntry(ShodanHostResponse response, long expiresAt) {
        boolean isExpired() { return System.currentTimeMillis() > expiresAt; }
    }
}