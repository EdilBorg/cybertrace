package com.cybertrace.core.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record Evidence(
    String id,
    @NotBlank String findingId,
    @NotNull EvidenceType type,
    @NotBlank String content,
    String description
) {
    public enum EvidenceType { REQUEST, RESPONSE, HEADER, BODY, SCREENSHOT, CERT, DNS }

    public static Evidence create(String findingId, EvidenceType type, String content, String description) {
        return new Evidence(UUID.randomUUID().toString(), findingId, type, content, description);
    }
}