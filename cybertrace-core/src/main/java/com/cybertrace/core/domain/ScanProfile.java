package com.cybertrace.core.domain;

public enum ScanProfile {
    QUICK("Rápido", "Headers, TLS, Cookies"),
    STANDARD("Padrão", "Todos os scanners passivos + Shodan host"),
    DEEP("Profundo", "Todos os scanners passivos + AI code, Secrets, Supply chain");

    private final String displayName;
    private final String description;

    ScanProfile(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String displayName() { return displayName; }
    public String description() { return description; }
}