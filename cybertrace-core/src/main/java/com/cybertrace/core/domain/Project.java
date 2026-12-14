package com.cybertrace.core.domain;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record Project(
    String id,
    @NotBlank String name,
    long createdAt,
    long updatedAt
) {
    public static Project create(String name) {
        long now = System.currentTimeMillis();
        return new Project(UUID.randomUUID().toString(), requireNonBlank(name), now, now);
    }

    public Project withName(String name) {
        return new Project(id, requireNonBlank(name), createdAt, System.currentTimeMillis());
    }

    private static String requireNonBlank(String s) {
        if (s == null || s.isBlank()) {
            throw new com.cybertrace.core.exception.ValidationException("Name cannot be blank");
        }
        return s.strip();
    }
}