package com.cybertrace.security;

import com.cybertrace.core.domain.Finding;
import com.cybertrace.core.service.FindingCorrelator;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FindingCorrelatorImplTest {

    private final FindingCorrelator correlator = new FindingCorrelatorImpl();

    @Test
    void correlate_withNoFindings_returnsEmptyMap() {
        Map<String, String> result = correlator.correlate(List.of());
        assertTrue(result.isEmpty());
    }

    @Test
    void correlate_withSingleFinding_returnsEmptyMap() {
        Finding finding = Finding.create("sr-1", "pf-1", "Test Finding", "Description",
            Finding.Severity.HIGH, Finding.Confidence.HIGH, "Web", "CWE-79", null);
        Map<String, String> result = correlator.correlate(List.of(finding));
        assertTrue(result.isEmpty());
    }

    @Test
    void correlate_withDifferentFindings_returnsEmptyMap() {
        Finding finding1 = Finding.create("sr-1", "pf-1", "XSS", "Cross-site scripting",
            Finding.Severity.HIGH, Finding.Confidence.HIGH, "Web", "CWE-79", null);
        Finding finding2 = Finding.create("sr-1", "pf-2", "SQL Injection", "SQL injection vulnerability",
            Finding.Severity.CRITICAL, Finding.Confidence.HIGH, "Database", "CWE-89", null);
        Map<String, String> result = correlator.correlate(List.of(finding1, finding2));
        assertTrue(result.isEmpty());
    }

    @Test
    void correlate_withSimilarFindings_returnsCorrelation() {
        Finding finding1 = Finding.create("sr-1", "pf-1", "XSS in search", "Cross-site scripting in search",
            Finding.Severity.HIGH, Finding.Confidence.HIGH, "Web", "CWE-79", null);
        Finding finding2 = Finding.create("sr-1", "pf-2", "XSS in search", "Cross-site scripting in search field",
            Finding.Severity.HIGH, Finding.Confidence.MEDIUM, "Web", "CWE-79", null);
        Map<String, String> result = correlator.correlate(List.of(finding1, finding2));
        assertEquals(1, result.size());
        assertEquals(finding1.id(), result.get(finding2.id()));
    }

    @Test
    void correlate_picksHighestConfidenceAsPrimary() {
        Finding finding1 = Finding.create("sr-1", "pf-1", "XSS", "Cross-site scripting",
            Finding.Severity.HIGH, Finding.Confidence.MEDIUM, "Web", "CWE-79", null);
        Finding finding2 = Finding.create("sr-1", "pf-2", "XSS", "Cross-site scripting",
            Finding.Severity.HIGH, Finding.Confidence.HIGH, "Web", "CWE-79", null);
        Map<String, String> result = correlator.correlate(List.of(finding1, finding2));
        assertEquals(1, result.size());
        assertEquals(finding2.id(), result.get(finding1.id()));
    }

    @Test
    void correlate_picksHighestSeverityWhenConfidenceEqual() {
        Finding finding1 = Finding.create("sr-1", "pf-1", "XSS", "Cross-site scripting",
            Finding.Severity.MEDIUM, Finding.Confidence.HIGH, "Web", "CWE-79", null);
        Finding finding2 = Finding.create("sr-1", "pf-2", "XSS", "Cross-site scripting",
            Finding.Severity.HIGH, Finding.Confidence.HIGH, "Web", "CWE-79", null);
        Map<String, String> result = correlator.correlate(List.of(finding1, finding2));
        assertEquals(1, result.size());
        assertEquals(finding2.id(), result.get(finding1.id()));
    }

    @Test
    void correlate_ignoresFalsePositiveFindings() {
        Finding finding1 = Finding.create("sr-1", "pf-1", "XSS", "Cross-site scripting",
            Finding.Severity.HIGH, Finding.Confidence.HIGH, "Web", "CWE-79", null);
        Finding finding2 = Finding.create("sr-1", "pf-2", "XSS", "Cross-site scripting",
            Finding.Severity.HIGH, Finding.Confidence.FALSE_POSITIVE, "Web", "CWE-79", null);
        Map<String, String> result = correlator.correlate(List.of(finding1, finding2));
        assertTrue(result.isEmpty());
    }
}
