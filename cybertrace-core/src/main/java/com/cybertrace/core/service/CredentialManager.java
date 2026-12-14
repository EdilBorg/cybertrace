package com.cybertrace.core.service;

public interface CredentialManager {
    void store(String providerId, String apiKey);
    String retrieve(String providerId);
    void delete(String providerId);
    boolean exists(String providerId);
    void rotateMasterPassword(char[] oldPassword, char[] newPassword);
}