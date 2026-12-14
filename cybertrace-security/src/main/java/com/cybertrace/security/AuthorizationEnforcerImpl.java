package com.cybertrace.security;

import com.cybertrace.core.domain.Asset;
import com.cybertrace.core.domain.Authorization;
import com.cybertrace.core.port.AuthorizationRepository;
import com.cybertrace.core.service.AuthorizationEnforcer;
import com.cybertrace.core.exception.AuthorizationException;
import com.cybertrace.core.exception.ValidationException;

public class AuthorizationEnforcerImpl implements AuthorizationEnforcer {
    private final AuthorizationRepository authRepo;
    private final TargetValidatorImpl targetValidator;
    private final ScopeValidatorImpl scopeValidator;

    public AuthorizationEnforcerImpl(AuthorizationRepository authRepo,
                                     TargetValidatorImpl targetValidator,
                                     ScopeValidatorImpl scopeValidator) {
        this.authRepo = authRepo;
        this.targetValidator = targetValidator;
        this.scopeValidator = scopeValidator;
    }

    @Override
    public void enforceCanScan(Asset asset, ScanRequest request) throws AuthorizationException {
        // 1. Check authorization exists
        Authorization auth = authRepo.findByAssetId(asset.id())
            .orElseThrow(() -> new AuthorizationException(AuthorizationException.Code.NO_AUTHORIZATION,
                "No authorization found for asset: " + asset.value()));

        // 2. Check authorization not expired
        if (auth.isExpired()) {
            throw new AuthorizationException(AuthorizationException.Code.AUTHORIZATION_EXPIRED,
                "Authorization expired on " + java.time.Instant.ofEpochMilli(auth.expiresAt()));
        }

        // 3. Validate target URL
        var validation = targetValidator.validate(request.targetUrl());
        if (!validation.valid()) {
            throw new AuthorizationException(AuthorizationException.Code.OUT_OF_SCOPE,
                "Invalid target: " + validation.errorMessage());
        }

        // 4. Check scope coverage
        if (!scopeValidator.covers(auth.scope(), request.targetUrl())) {
            throw new AuthorizationException(AuthorizationException.Code.OUT_OF_SCOPE,
                "Target URL is outside authorized scope");
        }

        // 5. Active scan checks
        if (request.activeScan()) {
            if (!auth.activeScanAllowed()) {
                throw new AuthorizationException(AuthorizationException.Code.ACTIVE_SCAN_NOT_AUTHORIZED,
                    "Active scan not authorized for this asset");
            }
            if (auth.activeScanConfirmedBy() == null) {
                throw new AuthorizationException(AuthorizationException.Code.ACTIVE_SCAN_NOT_CONFIRMED,
                    "Active scan requires explicit confirmation");
            }
        }
    }
}