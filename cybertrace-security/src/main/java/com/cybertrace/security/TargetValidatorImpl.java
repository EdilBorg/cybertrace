package com.cybertrace.security;

import com.cybertrace.core.service.TargetValidator;
import com.cybertrace.core.exception.ValidationException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.regex.Pattern;

public class TargetValidatorImpl implements TargetValidator {
    private static final Pattern IPV4_PATTERN = Pattern.compile(
        "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
    );

    private static final Pattern IPV6_PATTERN = Pattern.compile(
        "^\\[?([0-9a-fA-F:]+)\\]?$"
    );

    @Override
    public TargetValidator.ValidationResult validate(String url) {
        if (url == null || url.isBlank()) {
            return new TargetValidator.ValidationResult(false, "INVALID_URL", "URL cannot be empty");
        }

        String trimmed = url.strip();

        // 1. Parse URL
        URI uri;
        try {
            uri = new URI(trimmed);
        } catch (URISyntaxException e) {
            return new TargetValidator.ValidationResult(false, "INVALID_URL", "Invalid URL syntax: " + e.getMessage());
        }

        // 2. Scheme must be HTTP or HTTPS
        String scheme = uri.getScheme();
        if (scheme == null || (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))) {
            return new TargetValidator.ValidationResult(false, "INVALID_SCHEME", "Only HTTP or HTTPS schemes are allowed");
        }

        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            return new TargetValidator.ValidationResult(false, "INVALID_URL", "Host is required");
        }

        // 3. Validate host format (IPv4, IPv6, or hostname)
        if (!isValidHost(host)) {
            return new TargetValidator.ValidationResult(false, "INVALID_HOST", "Invalid host format");
        }

        // 4. Validate port if specified
        if (uri.getPort() != -1 && (uri.getPort() < 1 || uri.getPort() > 65535)) {
            return new TargetValidator.ValidationResult(false, "INVALID_PORT", "Invalid port number");
        }

        return new TargetValidator.ValidationResult(true, null, null);
    }

    private boolean isValidHost(String host) {
        // Remove IPv6 brackets if present
        String hostToCheck = host;
        if (host.startsWith("[") && host.endsWith("]")) {
            hostToCheck = host.substring(1, host.length() - 1);
        }

        // Check if it's a valid IPv4 address
        if (IPV4_PATTERN.matcher(hostToCheck).matches()) {
            return true;
        }

        // Check if it's a valid IPv6 address (simplified check)
        if (IPV6_PATTERN.matcher(hostToCheck).matches()) {
            return true;
        }

        // Check if it's a valid hostname (simplified RFC 1123)
        return isValidHostname(hostToCheck);
    }

    private boolean isValidHostname(String hostname) {
        if (hostname.length() > 253) {
            return false;
        }

        String[] labels = hostname.split("\\.");
        if (labels.length == 0) {
            return false;
        }

        for (String label : labels) {
            if (label.isEmpty() || label.length() > 63) {
                return false;
            }
            // RFC 1123: labels must start and end with alphanumeric, can contain hyphens in between
            if (!label.matches("^[a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?$")) {
                return false;
            }
        }
        return true;
    }
}