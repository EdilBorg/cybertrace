package com.cybertrace.security;

import com.cybertrace.core.service.LogSanitizer;

import java.util.regex.Pattern;

public class LogSanitizerImpl implements LogSanitizer {
    private static final Pattern[] SENSITIVE_PATTERNS = {
        // Authorization headers (handles "Bearer <token>" format with spaces - match to end of string)
        Pattern.compile("(?i)(authorization)\\s*[:=]\\s*.+"),
        // API keys in various forms (match until &, whitespace, or end)
        Pattern.compile("(?i)(api[_-]?key)\\s*[:=]\\s*[^&\\s\"',]+"),
        Pattern.compile("(?i)(apikey)\\s*[:=]\\s*[^&\\s\"',]+"),
        // Tokens
        Pattern.compile("(?i)(token)\\s*[:=]\\s*[^&\\s\"',]+"),
        Pattern.compile("(?i)(access[_-]?token)\\s*[:=]\\s*[^&\\s\"',]+"),
        Pattern.compile("(?i)(refresh[_-]?token)\\s*[:=]\\s*[^&\\s\"',]+"),
        // Secrets and passwords
        Pattern.compile("(?i)(secret)\\s*[:=]\\s*[^&\\s\"',]+"),
        Pattern.compile("(?i)(password)\\s*[:=]\\s*[^&\\s\"',]+"),
        Pattern.compile("(?i)(client[_-]?secret)\\s*[:=]\\s*[^&\\s\"',]+"),
        // Bearer tokens (standalone)
        Pattern.compile("Bearer\\s+[A-Za-z0-9._\\-]+"),
        // X-API-Key header
        Pattern.compile("(?i)(x[_-]?api[_-]?key)\\s*[:=]\\s*[^&\\s\"',]+"),
        // Generic key=value patterns
        Pattern.compile("(?i)([a-z_]*key[a-z_]*)\\s*[:=]\\s*[^&\\s\"',]+"),
    };

    private static final String REDACTED = "***REDACTED***";

    @Override
    public String sanitize(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        String result = input;
        for (Pattern pattern : SENSITIVE_PATTERNS) {
            result = pattern.matcher(result).replaceAll(m -> {
                String matched = m.group();
                // Find the key part and replace only the value
                int separatorIndex = Math.max(
                    matched.lastIndexOf(':'),
                    matched.lastIndexOf('=')
                );
                if (separatorIndex > 0) {
                    return matched.substring(0, separatorIndex + 1) + " " + REDACTED;
                }
                return REDACTED;
            });
        }
        return result;
    }

    public static String sanitizeHeaders(java.util.Map<String, String> headers) {
        if (headers == null) return "{}";
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (var entry : headers.entrySet()) {
            if (!first) sb.append(", ");
            first = false;
            String key = entry.getKey();
            String value = entry.getValue();
            if (isSensitiveHeader(key)) {
                sb.append(key).append("=").append(REDACTED);
            } else {
                sb.append(key).append("=").append(value);
            }
        }
        sb.append("}");
        return sb.toString();
    }

    private static boolean isSensitiveHeader(String header) {
        String lower = header.toLowerCase();
        return lower.contains("authorization") ||
               lower.contains("api-key") || lower.contains("apikey") ||
               lower.contains("token") ||
               lower.contains("secret") ||
               lower.contains("password") ||
               lower.contains("cookie") ||
               lower.contains("x-api-key");
    }
}