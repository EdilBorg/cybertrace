package com.cybertrace.security;

import com.cybertrace.core.service.TargetValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TargetValidatorImplTest {

    private final TargetValidator validator = new TargetValidatorImpl();

    @Test
    void validate_validHttpsUrl_returnsValid() {
        var result = validator.validate("https://example.com");
        assertTrue(result.valid());
        assertNull(result.errorCode());
    }

    @Test
    void validate_validHttpsUrlWithPath_returnsValid() {
        var result = validator.validate("https://example.com/path/to/page");
        assertTrue(result.valid());
    }

    @Test
    void validate_validHttpsUrlWithPort_returnsValid() {
        var result = validator.validate("https://example.com:8443");
        assertTrue(result.valid());
    }

    @Test
    void validate_httpScheme_returnsInvalid() {
        var result = validator.validate("http://example.com");
        assertFalse(result.valid());
        assertEquals("INSECURE_SCHEME", result.errorCode());
    }

    @Test
    void validate_localhost_returnsInvalid() {
        var result = validator.validate("https://localhost");
        assertFalse(result.valid());
        assertEquals("LOCALHOST_BLOCKED", result.errorCode());
    }

    @Test
    void validate_localhostIp_returnsInvalid() {
        var result = validator.validate("https://127.0.0.1");
        assertFalse(result.valid());
        assertEquals("LOCALHOST_BLOCKED", result.errorCode());
    }

    @Test
    void validate_privateIp10_returnsInvalid() {
        var result = validator.validate("https://10.0.0.1");
        assertFalse(result.valid());
        assertEquals("PRIVATE_IP_BLOCKED", result.errorCode());
    }

    @Test
    void validate_privateIp172_returnsInvalid() {
        var result = validator.validate("https://172.16.0.1");
        assertFalse(result.valid());
        assertEquals("PRIVATE_IP_BLOCKED", result.errorCode());
    }

    @Test
    void validate_privateIp192_returnsInvalid() {
        var result = validator.validate("https://192.168.1.1");
        assertFalse(result.valid());
        assertEquals("PRIVATE_IP_BLOCKED", result.errorCode());
    }

    @Test
    void validate_linkLocalIp_returnsInvalid() {
        var result = validator.validate("https://169.254.0.1");
        assertFalse(result.valid());
        assertEquals("LINK_LOCAL_BLOCKED", result.errorCode());
    }

    @Test
    void validate_reservedIp_returnsInvalid() {
        var result = validator.validate("https://0.0.0.1");
        assertFalse(result.valid());
        assertEquals("RESERVED_IP_BLOCKED", result.errorCode());
    }

    @Test
    void validate_multicastIp_returnsInvalid() {
        var result = validator.validate("https://224.0.0.1");
        assertFalse(result.valid());
        assertEquals("RESERVED_IP_BLOCKED", result.errorCode());
    }

    @Test
    void validate_emptyUrl_returnsInvalid() {
        var result = validator.validate("");
        assertFalse(result.valid());
        assertEquals("INVALID_URL", result.errorCode());
    }

    @Test
    void validate_nullUrl_returnsInvalid() {
        var result = validator.validate(null);
        assertFalse(result.valid());
        assertEquals("INVALID_URL", result.errorCode());
    }

    @Test
    void validate_invalidSyntax_returnsInvalid() {
        var result = validator.validate("not a url");
        assertFalse(result.valid());
        assertEquals("INVALID_URL", result.errorCode());
    }

    @Test
    void validate_invalidPort_returnsInvalid() {
        var result = validator.validate("https://example.com:70000");
        assertFalse(result.valid());
        assertEquals("INVALID_PORT", result.errorCode());
    }
}
