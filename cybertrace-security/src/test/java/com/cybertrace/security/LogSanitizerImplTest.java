package com.cybertrace.security;

import com.cybertrace.core.service.LogSanitizer;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LogSanitizerImplTest {

    private final LogSanitizer sanitizer = new LogSanitizerImpl();

    @Test
    void sanitize_nullInput_returnsNull() {
        assertNull(sanitizer.sanitize(null));
    }

    @Test
    void sanitize_emptyInput_returnsEmpty() {
        assertEquals("", sanitizer.sanitize(""));
    }

    @Test
    void sanitize_authorizationHeader_redactsValue() {
        String input = "Authorization: Bearer abc123";
        String result = sanitizer.sanitize(input);
        assertTrue(result.contains("Authorization"));
        assertTrue(result.contains("***REDACTED***"));
        assertFalse(result.contains("abc123"));
    }

    @Test
    void sanitize_apiKey_redactsValue() {
        String input = "api_key=secret123";
        String result = sanitizer.sanitize(input);
        assertTrue(result.contains("***REDACTED***"));
        assertFalse(result.contains("secret123"));
    }

    @Test
    void sanitize_token_redactsValue() {
        String input = "token=xyz789";
        String result = sanitizer.sanitize(input);
        assertTrue(result.contains("***REDACTED***"));
        assertFalse(result.contains("xyz789"));
    }

    @Test
    void sanitize_secret_redactsValue() {
        String input = "secret=mysecret";
        String result = sanitizer.sanitize(input);
        assertTrue(result.contains("***REDACTED***"));
        assertFalse(result.contains("mysecret"));
    }

    @Test
    void sanitize_password_redactsValue() {
        String input = "password=mypassword";
        String result = sanitizer.sanitize(input);
        assertTrue(result.contains("***REDACTED***"));
        assertFalse(result.contains("mypassword"));
    }

    @Test
    void sanitize_bearerToken_redactsValue() {
        String input = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9";
        String result = sanitizer.sanitize(input);
        assertTrue(result.contains("***REDACTED***"));
        assertFalse(result.contains("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9"));
    }

    @Test
    void sanitize_xApiKey_redactsValue() {
        String input = "X-API-Key: myapikey123";
        String result = sanitizer.sanitize(input);
        assertTrue(result.contains("***REDACTED***"));
        assertFalse(result.contains("myapikey123"));
    }

    @Test
    void sanitize_multipleSecrets_redactsAll() {
        String input = "api_key=key1&secret=secret2&token=token3";
        String result = sanitizer.sanitize(input);
        int count = 0;
        int index = 0;
        while ((index = result.indexOf("***REDACTED***", index)) != -1) {
            count++;
            index += "***REDACTED***".length();
        }
        assertEquals(3, count);
    }

    @Test
    void sanitize_headers_sanitizesSensitiveHeaders() {
        Map<String, String> headers = Map.of(
            "Authorization", "Bearer token123",
            "Content-Type", "application/json",
            "X-API-Key", "apikey123",
            "Cookie", "session=abc123"
        );
        String result = LogSanitizerImpl.sanitizeHeaders(headers);
        assertTrue(result.contains("Authorization=***REDACTED***"));
        assertTrue(result.contains("Content-Type=application/json"));
        assertTrue(result.contains("X-API-Key=***REDACTED***"));
        assertTrue(result.contains("Cookie=***REDACTED***"));
    }

    @Test
    void sanitize_headers_nullInput_returnsEmptyObject() {
        assertEquals("{}", LogSanitizerImpl.sanitizeHeaders(null));
    }

    @Test
    void sanitize_preservesNonSensitiveData() {
        String input = "url=https://example.com&method=GET&status=200";
        String result = sanitizer.sanitize(input);
        assertEquals(input, result);
    }
}
