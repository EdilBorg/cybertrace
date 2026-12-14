package com.cybertrace.core.port;

import com.cybertrace.core.domain.Authorization;

import java.util.Optional;

public interface AuthorizationRepository {
    Authorization save(Authorization authorization);
    Optional<Authorization> findById(String id);
    Optional<Authorization> findByAssetId(String assetId);
    List<Authorization> findAll();
    void deleteById(String id);
    void deleteByAssetId(String assetId);
}