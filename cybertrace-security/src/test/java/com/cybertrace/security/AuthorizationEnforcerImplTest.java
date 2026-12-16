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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AuthorizationEnforcerImplTest {

    private AuthorizationRepository authRepo;
    private TargetValidator targetValidator;
    private ScopeValidatorImpl scopeValidator;
    private Asset asset;
    private Authorization auth;
    private AuthorizationEnforcer enforcer;

    @BeforeEach
    void setUp() {
        // Create simple test implementations instead of mocks
        authRepo = new AuthorizationRepository() {
            @Override public Authorization save(Authorization a) { return a; }
            @Override public Optional<Authorization> findById(String id) { return Optional.empty(); }
            @Override public Optional<Authorization> findByAssetId(String assetId) { return Optional.ofNullable(auth); }
            @Override public java.util.List<Authorization> findAll() { return java.util.List.of(); }
            @Override public void deleteById(String id) {}
            @Override public void deleteByAssetId(String assetId) {}
        };

        // Simple test validator that accepts everything
        targetValidator = new TargetValidator() {
            @Override
            public ValidationResult validate(String url) {
                System.out.println("TargetValidator.validate called with: " + url);
                return new ValidationResult(true, null, null);
            }
        };

        scopeValidator = new ScopeValidatorImpl();
        
        asset = new Asset("asset-1", "project-1", Asset.AssetType.URL, "https://example.com", "Example", System.currentTimeMillis(), System.currentTimeMillis());
        auth = new Authorization("auth-1", "asset-1", "John Doe", Authorization.AuthType.WRITTEN, "Contract-123", "/path/to/evidence", ScanScope.defaultScope().toJson(), System.currentTimeMillis(), System.currentTimeMillis() + 86400000, false, null, null);

        enforcer = new AuthorizationEnforcerImpl(authRepo, targetValidator, scopeValidator);
    }

    @Test
    void enforceCanScan_withValidAuthorization_succeeds() {
        assertDoesNotThrow(() -> enforcer.enforceCanScan(asset, new AuthorizationEnforcer.ScanRequest("https://example.com", false, ScanScope.defaultScope(), true)));
    }

    @Test
    void enforceCanScan_withNoAuthorization_butWithAttestation_succeeds() {
        // Per requirements, passive scans only require user attestation, not formal authorization
        Asset assetNoAuth = new Asset("asset-2", "project-1", Asset.AssetType.URL, "https://example.com", "Example", System.currentTimeMillis(), System.currentTimeMillis());
        
        AuthorizationRepository authRepoEmpty = new AuthorizationRepository() {
            @Override public Authorization save(Authorization a) { return a; }
            @Override public Optional<Authorization> findById(String id) { return Optional.empty(); }
            @Override public Optional<Authorization> findByAssetId(String assetId) { return Optional.empty(); }
            @Override public java.util.List<Authorization> findAll() { return java.util.List.of(); }
            @Override public void deleteById(String id) {}
            @Override public void deleteByAssetId(String assetId) {}
        };
        
        AuthorizationEnforcer enforcerEmpty = new AuthorizationEnforcerImpl(authRepoEmpty, targetValidator, scopeValidator);
        
        // Should succeed with just user attestation, no formal authorization required for passive scans
        assertDoesNotThrow(() ->
            enforcerEmpty.enforceCanScan(assetNoAuth, new AuthorizationEnforcer.ScanRequest("https://example.com", false, ScanScope.defaultScope(), true))
        );
    }

    @Test
    void enforceCanScan_withExpiredAuthorization_throwsException() {
        Authorization expiredAuth = new Authorization("auth-2", "asset-1", "John Doe", Authorization.AuthType.WRITTEN, "Contract-123", "/path/to/evidence", ScanScope.defaultScope().toJson(), System.currentTimeMillis() - 86400000, System.currentTimeMillis() - 86400000, false, null, null);
        
        AuthorizationRepository authRepoWithExpired = new AuthorizationRepository() {
            @Override public Authorization save(Authorization a) { return a; }
            @Override public Optional<Authorization> findById(String id) { return Optional.empty(); }
            @Override public Optional<Authorization> findByAssetId(String assetId) { return Optional.of(expiredAuth); }
            @Override public java.util.List<Authorization> findAll() { return java.util.List.of(); }
            @Override public void deleteById(String id) {}
            @Override public void deleteByAssetId(String assetId) {}
        };
        
        AuthorizationEnforcer enforcerWithExpired = new AuthorizationEnforcerImpl(authRepoWithExpired, targetValidator, scopeValidator);
        
        AuthorizationException exception = assertThrows(AuthorizationException.class, () ->
            enforcerWithExpired.enforceCanScan(asset, new AuthorizationEnforcer.ScanRequest("https://example.com", false, ScanScope.defaultScope(), true))
        );
        assertEquals(AuthorizationException.Code.AUTHORIZATION_EXPIRED, exception.code);
    }

    @Test
    void enforceCanScan_withInvalidTarget_throwsException() {
        // Create a validator that rejects HTTP
        TargetValidator rejectingValidator = new TargetValidator() {
            @Override
            public ValidationResult validate(String url) {
                if (url.startsWith("http://")) {
                    return new ValidationResult(false, "INSECURE_SCHEME", "Only HTTPS scheme is allowed");
                }
                return new ValidationResult(true, null, null);
            }
        };
        
        AuthorizationEnforcer enforcerWithRejecting = new AuthorizationEnforcerImpl(authRepo, rejectingValidator, scopeValidator);
        
        AuthorizationException exception = assertThrows(AuthorizationException.class, () ->
            enforcerWithRejecting.enforceCanScan(asset, new AuthorizationEnforcer.ScanRequest("http://example.com", false, ScanScope.defaultScope(), true))
        );
        assertEquals(AuthorizationException.Code.OUT_OF_SCOPE, exception.code);
    }

    @Test
    void enforceCanScan_withTargetOutOfScope_throwsException() {
        ScopeValidatorImpl rejectingScopeValidator = new ScopeValidatorImpl() {
            @Override
            public boolean covers(ScanScope scope, String path) {
                return false;
            }
        };
        
        AuthorizationEnforcer enforcerWithRejectingScope = new AuthorizationEnforcerImpl(authRepo, targetValidator, rejectingScopeValidator);
        
        AuthorizationException exception = assertThrows(AuthorizationException.class, () ->
            enforcerWithRejectingScope.enforceCanScan(asset, new AuthorizationEnforcer.ScanRequest("https://example.com", false, ScanScope.defaultScope(), true))
        );
        assertEquals(AuthorizationException.Code.OUT_OF_SCOPE, exception.code);
    }

    @Test
    void enforceCanScan_withActiveScanNotAuthorized_throwsException() {
        Authorization authNoActive = new Authorization("auth-3", "asset-1", "John Doe", Authorization.AuthType.WRITTEN, "Contract-123", "/path/to/evidence", ScanScope.defaultScope().toJson(), System.currentTimeMillis(), System.currentTimeMillis() + 86400000, false, null, null);
        
        AuthorizationRepository authRepoNoActive = new AuthorizationRepository() {
            @Override public Authorization save(Authorization a) { return a; }
            @Override public Optional<Authorization> findById(String id) { return Optional.empty(); }
            @Override public Optional<Authorization> findByAssetId(String assetId) { return Optional.of(authNoActive); }
            @Override public java.util.List<Authorization> findAll() { return java.util.List.of(); }
            @Override public void deleteById(String id) {}
            @Override public void deleteByAssetId(String assetId) {}
        };
        
        AuthorizationEnforcer enforcerNoActive = new AuthorizationEnforcerImpl(authRepoNoActive, targetValidator, scopeValidator);
        
        AuthorizationException exception = assertThrows(AuthorizationException.class, () ->
            enforcerNoActive.enforceCanScan(asset, new AuthorizationEnforcer.ScanRequest("https://example.com", true, ScanScope.defaultScope(), false))
        );
        assertEquals(AuthorizationException.Code.ACTIVE_SCAN_NOT_AUTHORIZED, exception.code);
    }

    @Test
    void enforceCanScan_withActiveScanNotConfirmed_throwsException() {
        Authorization authNotConfirmed = new Authorization("auth-4", "asset-1", "John Doe", Authorization.AuthType.WRITTEN, "Contract-123", "/path/to/evidence", ScanScope.defaultScope().toJson(), System.currentTimeMillis(), System.currentTimeMillis() + 86400000, true, null, null);
        
        AuthorizationRepository authRepoNotConfirmed = new AuthorizationRepository() {
            @Override public Authorization save(Authorization a) { return a; }
            @Override public Optional<Authorization> findById(String id) { return Optional.empty(); }
            @Override public Optional<Authorization> findByAssetId(String assetId) { return Optional.of(authNotConfirmed); }
            @Override public java.util.List<Authorization> findAll() { return java.util.List.of(); }
            @Override public void deleteById(String id) {}
            @Override public void deleteByAssetId(String assetId) {}
        };
        
        AuthorizationEnforcer enforcerNotConfirmed = new AuthorizationEnforcerImpl(authRepoNotConfirmed, targetValidator, scopeValidator);
        
        AuthorizationException exception = assertThrows(AuthorizationException.class, () ->
            enforcerNotConfirmed.enforceCanScan(asset, new AuthorizationEnforcer.ScanRequest("https://example.com", true, ScanScope.defaultScope(), false))
        );
        assertEquals(AuthorizationException.Code.ACTIVE_SCAN_NOT_CONFIRMED, exception.code);
    }
}