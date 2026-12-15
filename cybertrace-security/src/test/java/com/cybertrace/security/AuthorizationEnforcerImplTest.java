package com.cybertrace.security;

import com.cybertrace.core.domain.Asset;
import com.cybertrace.core.domain.Authorization;
import com.cybertrace.core.domain.ScanScope;
import com.cybertrace.core.port.AuthorizationRepository;
import com.cybertrace.core.service.AuthorizationEnforcer;
import com.cybertrace.core.service.TargetValidator;
import com.cybertrace.core.exception.AuthorizationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthorizationEnforcerImplTest {

    @Mock
    private AuthorizationRepository authRepo;
    @Mock
    private TargetValidatorImpl targetValidator;
    @Mock
    private ScopeValidatorImpl scopeValidator;
    @Mock
    private Asset asset;
    @Mock
    private Authorization auth;

    private AuthorizationEnforcer enforcer;

    @BeforeEach
    void setUp() {
        enforcer = new AuthorizationEnforcerImpl(authRepo, targetValidator, scopeValidator);
    }

    @Test
    void enforceCanScan_withValidAuthorization_succeeds() {
        when(authRepo.findByAssetId("asset-1")).thenReturn(Optional.of(auth));
        when(auth.isExpired()).thenReturn(false);
        when(asset.id()).thenReturn("asset-1");
        when(asset.value()).thenReturn("https://example.com");
        when(targetValidator.validate("https://example.com")).thenReturn(new com.cybertrace.core.service.TargetValidator.ValidationResult(true, null, null));
        when(scopeValidator.covers(any(), eq("https://example.com"))).thenReturn(true);

        assertDoesNotThrow(() -> enforcer.enforceCanScan(asset, new AuthorizationEnforcer.ScanRequest("https://example.com", false, ScanScope.defaultScope(), true)));
    }

    @Test
    void enforceCanScan_withNoAuthorization_throwsException() {
        when(authRepo.findByAssetId("asset-1")).thenReturn(Optional.empty());
        when(asset.id()).thenReturn("asset-1");
        when(asset.value()).thenReturn("https://example.com");

        AuthorizationException exception = assertThrows(AuthorizationException.class, () ->
            enforcer.enforceCanScan(asset, new AuthorizationEnforcer.ScanRequest("https://example.com", false, ScanScope.defaultScope(), true))
        );
        assertEquals(AuthorizationException.Code.NO_AUTHORIZATION, exception.code);
    }

    @Test
    void enforceCanScan_withExpiredAuthorization_throwsException() {
        when(authRepo.findByAssetId("asset-1")).thenReturn(Optional.of(auth));
        when(auth.isExpired()).thenReturn(true);
        when(asset.id()).thenReturn("asset-1");
        when(asset.value()).thenReturn("https://example.com");

        AuthorizationException exception = assertThrows(AuthorizationException.class, () ->
            enforcer.enforceCanScan(asset, new AuthorizationEnforcer.ScanRequest("https://example.com", false, ScanScope.defaultScope(), true))
        );
        assertEquals(AuthorizationException.Code.AUTHORIZATION_EXPIRED, exception.code);
    }

    @Test
    void enforceCanScan_withInvalidTarget_throwsException() {
        when(authRepo.findByAssetId("asset-1")).thenReturn(Optional.of(auth));
        when(auth.isExpired()).thenReturn(false);
        when(asset.id()).thenReturn("asset-1");
        when(asset.value()).thenReturn("http://example.com");
        when(targetValidator.validate("http://example.com")).thenReturn(new com.cybertrace.core.service.TargetValidator.ValidationResult(false, "INSECURE_SCHEME", "Only HTTPS scheme is allowed"));

        AuthorizationException exception = assertThrows(AuthorizationException.class, () ->
            enforcer.enforceCanScan(asset, new AuthorizationEnforcer.ScanRequest("http://example.com", false, ScanScope.defaultScope(), true))
        );
        assertEquals(AuthorizationException.Code.OUT_OF_SCOPE, exception.code);
    }

    @Test
    void enforceCanScan_withTargetOutOfScope_throwsException() {
        when(authRepo.findByAssetId("asset-1")).thenReturn(Optional.of(auth));
        when(auth.isExpired()).thenReturn(false);
        when(asset.id()).thenReturn("asset-1");
        when(asset.value()).thenReturn("https://example.com");
        when(targetValidator.validate("https://example.com")).thenReturn(new com.cybertrace.core.service.TargetValidator.ValidationResult(true, null, null));
        when(scopeValidator.covers(any(), eq("https://example.com"))).thenReturn(false);

        AuthorizationException exception = assertThrows(AuthorizationException.class, () ->
            enforcer.enforceCanScan(asset, new AuthorizationEnforcer.ScanRequest("https://example.com", false, ScanScope.defaultScope(), true))
        );
        assertEquals(AuthorizationException.Code.OUT_OF_SCOPE, exception.code);
    }

    @Test
    void enforceCanScan_withActiveScanNotAuthorized_throwsException() {
        when(authRepo.findByAssetId("asset-1")).thenReturn(Optional.of(auth));
        when(auth.isExpired()).thenReturn(false);
        when(auth.activeScanAllowed()).thenReturn(false);
        when(asset.id()).thenReturn("asset-1");
        when(asset.value()).thenReturn("https://example.com");
        when(targetValidator.validate("https://example.com")).thenReturn(new com.cybertrace.core.service.TargetValidator.ValidationResult(true, null, null));
        when(scopeValidator.covers(any(), eq("https://example.com"))).thenReturn(true);

        AuthorizationException exception = assertThrows(AuthorizationException.class, () ->
            enforcer.enforceCanScan(asset, new AuthorizationEnforcer.ScanRequest("https://example.com", true, ScanScope.defaultScope(), false))
        );
        assertEquals(AuthorizationException.Code.ACTIVE_SCAN_NOT_AUTHORIZED, exception.code);
    }

    @Test
    void enforceCanScan_withActiveScanNotConfirmed_throwsException() {
        when(authRepo.findByAssetId("asset-1")).thenReturn(Optional.of(auth));
        when(auth.isExpired()).thenReturn(false);
        when(auth.activeScanAllowed()).thenReturn(true);
        when(auth.activeScanConfirmedBy()).thenReturn(null);
        when(asset.id()).thenReturn("asset-1");
        when(asset.value()).thenReturn("https://example.com");
        when(targetValidator.validate("https://example.com")).thenReturn(new com.cybertrace.core.service.TargetValidator.ValidationResult(true, null, null));
        when(scopeValidator.covers(any(), eq("https://example.com"))).thenReturn(true);

        AuthorizationException exception = assertThrows(AuthorizationException.class, () ->
            enforcer.enforceCanScan(asset, new AuthorizationEnforcer.ScanRequest("https://example.com", true, ScanScope.defaultScope(), false))
        );
        assertEquals(AuthorizationException.Code.ACTIVE_SCAN_NOT_CONFIRMED, exception.code);
    }
}
