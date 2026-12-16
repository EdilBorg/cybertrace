package com.cybertrace.security;

import com.cybertrace.core.domain.Asset;
import com.cybertrace.core.domain.Authorization;
import com.cybertrace.core.port.AuthorizationRepository;
import com.cybertrace.core.service.AuthorizationEnforcer;
import com.cybertrace.core.service.TargetValidator;
import com.cybertrace.core.exception.AuthorizationException;
import com.cybertrace.core.exception.ValidationException;

import java.util.Optional;

public class AuthorizationEnforcerImpl implements AuthorizationEnforcer {
    private final AuthorizationRepository authRepo;
    private final TargetValidator targetValidator;
    private final ScopeValidatorImpl scopeValidator;

    public AuthorizationEnforcerImpl(AuthorizationRepository authRepo,
                                     TargetValidator targetValidator,
                                     ScopeValidatorImpl scopeValidator) {
        this.authRepo = authRepo;
        this.targetValidator = targetValidator;
        this.scopeValidator = scopeValidator;
    }

    @Override
    public void enforceCanScan(Asset asset, ScanRequest request) throws AuthorizationException {
        // 1. Validate target URL (always required)
        var validation = targetValidator.validate(request.targetUrl());
        if (!validation.valid()) {
            throw new AuthorizationException(AuthorizationException.Code.OUT_OF_SCOPE,
                "Invalid target: " + validation.errorMessage());
        }

        // 2. For active scans, require formal authorization
        if (request.activeScan()) {
            Authorization auth = authRepo.findByAssetId(asset.id())
                .orElseThrow(() -> new AuthorizationException(AuthorizationException.Code.NO_AUTHORIZATION,
                    "No authorization found for asset: " + asset.value()));

            if (auth.isExpired()) {
                throw new AuthorizationException(AuthorizationException.Code.AUTHORIZATION_EXPIRED,
                    "Authorization expired on " + java.time.Instant.ofEpochMilli(auth.expiresAt()));
            }

            if (!scopeValidator.covers(auth.scope(), request.targetUrl())) {
                throw new AuthorizationException(AuthorizationException.Code.OUT_OF_SCOPE,
                    "Target URL is outside authorized scope");
            }

            if (!auth.activeScanAllowed()) {
                throw new AuthorizationException(AuthorizationException.Code.ACTIVE_SCAN_NOT_AUTHORIZED,
                    "Active scan not authorized for this asset");
            }
            if (auth.activeScanConfirmedBy() == null) {
                throw new AuthorizationException(AuthorizationException.Code.ACTIVE_SCAN_NOT_CONFIRMED,
                    "Active scan requires explicit confirmation");
            }
            return;
        }

        // 3. For passive scans, require user attestation
        if (!request.userAttested()) {
            throw new AuthorizationException(AuthorizationException.Code.NO_AUTHORIZATION,
                "User attestation required for passive scan");
        }

        // 4. Check scope if formal authorization exists (for passive scans with existing auth)
        Optional<Authorization> authOpt = authRepo.findByAssetId(asset.id());
        if (authOpt.isPresent()) {
            Authorization auth = authOpt.get();
            if (auth.isExpired()) {
                throw new AuthorizationException(AuthorizationException.Code.AUTHORIZATION_EXPIRED,
                    "Authorization expired on " + java.time.Instant.ofEpochMilli(auth.expiresAt()));
            }
            if (!scopeValidator.covers(auth.scope(), request.targetUrl())) {
                throw new AuthorizationException(AuthorizationException.Code.OUT_OF_SCOPE,
                    "Target URL is outside authorized scope");
            }
        }
    }
}