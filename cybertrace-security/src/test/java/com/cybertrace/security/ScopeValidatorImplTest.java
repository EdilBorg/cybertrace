package com.cybertrace.security;

import com.cybertrace.core.domain.ScanScope;
import com.cybertrace.core.service.ScopeValidator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScopeValidatorImplTest {

    private final ScopeValidator validator = new ScopeValidatorImpl();

    @Test
    void covers_withDefaultScope_returnsTrue() {
        ScanScope scope = ScanScope.defaultScope();
        assertTrue(validator.covers(scope, "/"));
        assertTrue(validator.covers(scope, "/path"));
        assertTrue(validator.covers(scope, "/any/path"));
    }

    @Test
    void covers_withAllowedPaths_matchesPrefix() {
        ScanScope scope = new ScanScope(List.of("/api", "/admin"), List.of(), 3, true, 10);
        assertTrue(validator.covers(scope, "/api/users"));
        assertTrue(validator.covers(scope, "/admin/settings"));
        assertFalse(validator.covers(scope, "/public"));
    }

    @Test
    void covers_withExcludedPaths_excludesMatching() {
        ScanScope scope = new ScanScope(List.of("/"), List.of("/admin/.*"), 3, true, 10);
        assertTrue(validator.covers(scope, "/public"));
        assertFalse(validator.covers(scope, "/admin/users"));
        assertFalse(validator.covers(scope, "/admin/settings"));
    }

    @Test
    void covers_withAllowedAndExcluded_combinesRules() {
        ScanScope scope = new ScanScope(List.of("/api"), List.of("/api/internal/.*"), 3, true, 10);
        assertTrue(validator.covers(scope, "/api/users"));
        assertTrue(validator.covers(scope, "/api/public"));
        assertFalse(validator.covers(scope, "/api/internal/secret"));
        assertFalse(validator.covers(scope, "/other"));
    }

    @Test
    void covers_withNullPath_returnsFalse() {
        ScanScope scope = ScanScope.defaultScope();
        assertFalse(validator.covers(scope, null));
    }

    @Test
    void covers_withEmptyAllowedPaths_allowsAll() {
        ScanScope scope = new ScanScope(List.of(), List.of(), 3, true, 10);
        assertTrue(validator.covers(scope, "/any/path"));
    }
}
