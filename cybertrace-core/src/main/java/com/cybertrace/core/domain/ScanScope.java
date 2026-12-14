package com.cybertrace.core.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.regex.Pattern;

public record ScanScope(
    List<String> allowedPaths,
    List<String> excludedPaths,
    int maxDepth,
    boolean followRedirects,
    int maxRedirects
) {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final ScanScope DEFAULT = new ScanScope(
        List.of("/"), List.of(), 3, true, 10
    );

    public static ScanScope defaultScope() {
        return DEFAULT;
    }

    @JsonCreator
    public ScanScope(
        @JsonProperty("allowedPaths") List<String> allowedPaths,
        @JsonProperty("excludedPaths") List<String> excludedPaths,
        @JsonProperty("maxDepth") int maxDepth,
        @JsonProperty("followRedirects") boolean followRedirects,
        @JsonProperty("maxRedirects") int maxRedirects
    ) {
        this.allowedPaths = allowedPaths != null ? List.copyOf(allowedPaths) : List.of("/");
        this.excludedPaths = excludedPaths != null ? List.copyOf(excludedPaths) : List.of();
        this.maxDepth = Math.max(1, Math.min(maxDepth, 10));
        this.followRedirects = followRedirects;
        this.maxRedirects = Math.max(1, Math.min(maxRedirects, 20));
    }

    public String toJson() {
        try {
            return MAPPER.writeValueAsString(this);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize ScanScope", e);
        }
    }

    public static ScanScope fromJson(String json) {
        try {
            return MAPPER.readValue(json, new TypeReference<ScanScope>() {});
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid ScanScope JSON: " + e.getMessage(), e);
        }
    }

    public boolean covers(String path) {
        if (path == null) return false;
        if (allowedPaths.isEmpty() || allowedPaths.contains("/")) return true;
        return allowedPaths.stream().anyMatch(p -> path.startsWith(p))
            && excludedPaths.stream().noneMatch(p -> Pattern.matches(p, path));
    }
}