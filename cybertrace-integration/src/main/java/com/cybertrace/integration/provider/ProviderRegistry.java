package com.cybertrace.integration.provider;

import com.cybertrace.core.domain.ProviderConfig;
import com.cybertrace.core.port.ProviderRepository;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class ProviderRegistry {
    private final Map<String, ProviderClient> clients = new ConcurrentHashMap<>();

    public void register(ProviderClient client) {
        clients.put(client.providerId(), client);
    }

    public void unregister(String providerId) {
        clients.remove(providerId);
    }

    public ProviderClient get(String providerId) {
        return clients.get(providerId);
    }

    public List<ProviderClient> getAllEnabled(ProviderRepository providerRepo) {
        return providerRepo.findEnabled().stream()
            .map(ProviderConfig::providerId)
            .map(clients::get)
            .filter(java.util.Objects::nonNull)
            .collect(Collectors.toList());
    }

    public List<ProviderClient> getAllRegistered() {
        return clients.values().stream().toList();
    }

    public boolean isRegistered(String providerId) {
        return clients.containsKey(providerId);
    }
}