package com.cybertrace.core.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record Asset(
    String id,
    @NotBlank String projectId,
    @NotNull AssetType type,
    @NotBlank String value,
    String displayName,
    long createdAt,
    long updatedAt
) {
    public enum AssetType { DOMAIN, URL, IP }

    public static Asset create(String projectId, AssetType type, String value, String displayName) {
        long now = System.currentTimeMillis();
        return new Asset(UUID.randomUUID().toString(), projectId, type, requireNonBlank(value), displayName, now, now);
    }

    public Asset withDisplayName(String displayName) {
        return new Asset(id, projectId, type, value, displayName, createdAt, System.currentTimeMillis());
    }

    public Asset withValue(String value) {
        return new Asset(id, projectId, type, requireNonBlank(value), displayName, createdAt, System.currentTimeMillis());
    }

    private static String requireNonBlank(String s) {
        if (s == null || s.isBlank()) {
            throw new com.cybertrace.core.exception.ValidationException("Value cannot be blank");
        }
        return s.strip();
    }
}