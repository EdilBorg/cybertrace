package com.cybertrace.core.port;

import com.cybertrace.core.domain.ProviderConfig;

import java.util.List;
import java.util.Optional;

public interface ProviderRepository {
    ProviderConfig save(ProviderConfig config);
    Optional<ProviderConfig> findById(String providerId);
    List<ProviderConfig> findAll();
    List<ProviderConfig> findEnabled();
    void deleteById(String providerId);
}