package com.cybertrace.security;

import com.cybertrace.core.domain.Finding;
import com.cybertrace.core.service.FindingCorrelator;

import java.util.*;
import java.util.stream.Collectors;

public class FindingCorrelatorImpl implements FindingCorrelator {
    @Override
    public Map<String, String> correlate(List<Finding> findings) {
        Map<String, String> correlations = new HashMap<>();

        // Group findings by normalized key
        Map<String, List<Finding>> groups = findings.stream()
            .filter(f -> f.confidence() != Finding.Confidence.FALSE_POSITIVE)
            .collect(Collectors.groupingBy(this::normalizedKey));

        for (Map.Entry<String, List<Finding>> entry : groups.entrySet()) {
            List<Finding> group = entry.getValue();
            if (group.size() <= 1) continue;

            // Sort by confidence (HIGH first), then by severity (CRITICAL first)
            // Enum ordinals: Confidence(HIGH=0, MEDIUM=1, LOW=2, FALSE_POSITIVE=3)
            // Enum ordinals: Severity(CRITICAL=0, HIGH=1, MEDIUM=2, LOW=3, INFO=4)
            // Natural order puts HIGH/CRITICAL first
            group.sort(Comparator
                .comparing((Finding f) -> f.confidence().ordinal())
                .thenComparing(f -> f.severity().ordinal())
            );

            Finding primary = group.get(0);
            for (int i = 1; i < group.size(); i++) {
                correlations.put(group.get(i).id(), primary.id());
            }
        }

        return correlations;
    }

    private String normalizedKey(Finding finding) {
        StringBuilder key = new StringBuilder();
        key.append(normalizeTitle(finding.title())).append("|");
        key.append(finding.category() != null ? finding.category() : "").append("|");
        if (finding.cweId() != null) {
            key.append("CWE-").append(finding.cweId());
        }
        return key.toString();
    }

    private String normalizeTitle(String title) {
        if (title == null) return "";
        return title.toLowerCase()
            .replaceAll("[^a-z0-9]+", " ")
            .trim()
            .replaceAll("\\s+", " ");
    }
}