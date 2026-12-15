package com.cybertrace.core.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public record Scan(
    String id,
    @NotBlank String assetId,
    @NotNull ScanStatus status,
    long startedAt,
    Long completedAt,
    @NotNull List<String> providersRequested,
    @NotNull ScanTrigger trigger,
    @NotNull ScanScope scope,
    @NotNull ScanProfile profile,
    boolean authorizationAttested,
    Long authorizationAttestedAt
) {
    public enum ScanStatus {
        PENDING, RUNNING, COMPLETED, PARTIAL, FAILED, QUOTA_EXCEEDED, CANCELLED, UNAUTHORIZED, OUT_OF_SCOPE;

        public boolean isTerminal() {
            return this == COMPLETED || this == PARTIAL || this == FAILED || this == QUOTA_EXCEEDED || this == CANCELLED || this == UNAUTHORIZED || this == OUT_OF_SCOPE;
        }
    }

    public static Scan create(String assetId, List<String> providers, ScanTrigger trigger, ScanScope scope, ScanProfile profile) {
        return new Scan(
            UUID.randomUUID().toString(),
            assetId,
            ScanStatus.PENDING,
            System.currentTimeMillis(),
            null,
            List.copyOf(providers),
            trigger,
            scope,
            profile,
            false,
            null
        );
    }

    public static Scan createWithAttestation(String assetId, List<String> providers, ScanTrigger trigger, ScanScope scope, ScanProfile profile) {
        return new Scan(
            UUID.randomUUID().toString(),
            assetId,
            ScanStatus.PENDING,
            System.currentTimeMillis(),
            null,
            List.copyOf(providers),
            trigger,
            scope,
            profile,
            true,
            System.currentTimeMillis()
        );
    }

    public Scan withStatus(ScanStatus status) {
        return new Scan(id, assetId, status, startedAt, status.isTerminal() ? System.currentTimeMillis() : null, providersRequested, trigger, scope, profile, authorizationAttested, authorizationAttestedAt);
    }

    public Scan withCompletedAt(long completedAt) {
        return new Scan(id, assetId, status, startedAt, completedAt, providersRequested, trigger, scope, profile, authorizationAttested, authorizationAttestedAt);
    }
}