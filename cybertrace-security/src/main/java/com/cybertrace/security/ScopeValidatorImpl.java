package com.cybertrace.security;

import com.cybertrace.core.domain.ScanScope;
import com.cybertrace.core.service.ScopeValidator;

import java.util.regex.Pattern;

public class ScopeValidatorImpl implements ScopeValidator {
    @Override
    public boolean covers(ScanScope scope, String path) {
        if (path == null) return false;

        // If no allowed paths specified (or only root), allow all
        if (scope.allowedPaths().isEmpty() || scope.allowedPaths().contains("/")) {
            return !isExcluded(scope, path);
        }

        // Check if path matches any allowed path (prefix match)
        boolean allowed = scope.allowedPaths().stream().anyMatch(p -> path.startsWith(p));

        // Check if path matches any excluded path (regex match)
        boolean excluded = isExcluded(scope, path);

        return allowed && !excluded;
    }

    private boolean isExcluded(ScanScope scope, String path) {
        return scope.excludedPaths().stream()
            .map(Pattern::compile)
            .anyMatch(pattern -> pattern.matcher(path).matches());
    }
}