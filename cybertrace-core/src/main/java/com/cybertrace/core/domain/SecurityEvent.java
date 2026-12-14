package com.cybertrace.core.domain;

import java.util.Map;
import java.util.UUID;

public record SecurityEvent(
    String id,
    EventType type,
    long timestamp,
    String userId,
    String entityId,
    String entityType,
    Map<String, Object> metadata,
    String hmac
) {
    public enum EventType {
        AUTHORIZATION_CREATED, AUTHORIZATION_EXPIRED,
        SCAN_INITIATED, SCAN_COMPLETED, SCAN_FAILED, SCAN_CANCELLED,
        API_KEY_ADDED, API_KEY_REMOVED, API_KEY_TESTED,
        CONSENT_GIVEN, CONSENT_REVOKED,
        REPORT_GENERATED, DATA_EXPORT, DATA_IMPORT,
        SETTINGS_CHANGED
    }

    public static SecurityEvent create(EventType type, String userId, String entityId, String entityType, Map<String, Object> metadata) {
        return new SecurityEvent(
            UUID.randomUUID().toString(),
            type,
            System.currentTimeMillis(),
            userId,
            entityId,
            entityType,
            metadata,
            null
        );
    }
}