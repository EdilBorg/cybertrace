package com.cybertrace.core.port;

public interface CredentialStore {
    void store(String providerId, String apiKey);
    String retrieve(String providerId);
    void delete(String providerId);
    boolean exists(String providerId);
    void rotateMasterPassword(char[] oldPassword, char[] newPassword);
}