package com.cybertrace.application.usecase;

import com.cybertrace.core.domain.Authorization;
import com.cybertrace.core.domain.ScanScope;
import com.cybertrace.core.port.AuthorizationRepository;
import com.cybertrace.core.exception.ValidationException;

import java.util.List;
import java.util.Optional;

public class AuthorizationUseCases {
    private final AuthorizationRepository repository;

    public AuthorizationUseCases(AuthorizationRepository repository) {
        this.repository = repository;
    }

    public Authorization createAuthorization(
        String assetId, String authorizedBy, Authorization.AuthType authType,
        String reference, String evidencePath, ScanScope scope, long expiresAt
    ) {
        // Check if authorization already exists for this asset
        if (repository.findByAssetId(assetId).isPresent()) {
            throw new ValidationException("Authorization already exists for this asset");
        }
        return repository.save(Authorization.create(assetId, authorizedBy, authType, reference, evidencePath, scope, expiresAt));
    }

    public Optional<Authorization> getAuthorization(String assetId) {
        return repository.findByAssetId(assetId);
    }

    public Authorization updateAuthorization(String id, String authorizedBy, Authorization.AuthType authType,
                                            String reference, String evidencePath, ScanScope scope, long expiresAt) {
        return repository.findById(id)
            .map(auth -> repository.save(auth.withActiveScanAllowed(auth.activeScanAllowed(), auth.activeScanConfirmedBy())))
            .orElseThrow(() -> new ValidationException("Authorization not found: " + id));
    }

    public void confirmActiveScan(String assetId, String confirmedBy) {
        repository.findByAssetId(assetId)
            .map(auth -> repository.save(auth.withActiveScanAllowed(true, confirmedBy)))
            .orElseThrow(() -> new ValidationException("Authorization not found for asset: " + assetId));
    }

    public void revokeActiveScan(String assetId) {
        repository.findByAssetId(assetId)
            .map(auth -> repository.save(new com.cybertrace.core.domain.Authorization(
                auth.id(), auth.assetId(), auth.authorizedBy(), auth.authType(),
                auth.reference(), auth.evidencePath(), auth.scopeJson(),
                auth.confirmedAt(), auth.expiresAt(), false, null, null
            )))
            .orElseThrow(() -> new ValidationException("Authorization not found for asset: " + assetId));
    }

    public List<Authorization> listAll() {
        return repository.findAll();
    }
}