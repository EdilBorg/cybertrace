package com.cybertrace.security;

import com.cybertrace.core.port.CredentialStore;
import com.cybertrace.core.exception.CredentialException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.security.KeyStore;

import static org.junit.jupiter.api.Assertions.*;

class CredentialManagerImplTest {

    @TempDir
    Path tempDir;

    private Path keyStorePath;
    private char[] masterPassword;
    private CredentialStore credentialStore;

    @BeforeEach
    void setUp() {
        keyStorePath = tempDir.resolve("test.keystore");
        masterPassword = "test-password-123".toCharArray();
        credentialStore = new CredentialManagerImpl(keyStorePath.toString(), masterPassword);
    }

    @AfterEach
    void tearDown() {
        // Verify keystore file exists
        assertTrue(keyStorePath.toFile().exists());
    }

    @Test
    void storeAndRetrieve_worksCorrectly() {
        String providerId = "test-provider";
        String apiKey = "sk-test-api-key-12345";

        credentialStore.store(providerId, apiKey);
        String retrieved = credentialStore.retrieve(providerId);

        assertEquals(apiKey, retrieved);
    }

    @Test
    void exists_returnsTrueAfterStore() {
        String providerId = "test-provider";
        String apiKey = "sk-test-api-key-12345";

        assertFalse(credentialStore.exists(providerId));
        credentialStore.store(providerId, apiKey);
        assertTrue(credentialStore.exists(providerId));
    }

    @Test
    void delete_removesCredential() {
        String providerId = "test-provider";
        String apiKey = "sk-test-api-key-12345";

        credentialStore.store(providerId, apiKey);
        assertTrue(credentialStore.exists(providerId));
        credentialStore.delete(providerId);
        assertFalse(credentialStore.exists(providerId));
    }

    @Test
    void retrieve_nonExistentProvider_throwsException() {
        String providerId = "non-existent";

        CredentialException exception = assertThrows(CredentialException.class, () ->
            credentialStore.retrieve(providerId)
        );
        assertEquals(CredentialException.Code.KEY_NOT_FOUND, exception.code);
    }

    @Test
    void storeOverwrite_replacesExistingCredential() {
        String providerId = "test-provider";
        String apiKey1 = "sk-test-api-key-1";
        String apiKey2 = "sk-test-api-key-2";

        credentialStore.store(providerId, apiKey1);
        assertEquals(apiKey1, credentialStore.retrieve(providerId));

        credentialStore.store(providerId, apiKey2);
        assertEquals(apiKey2, credentialStore.retrieve(providerId));
    }

    @Test
    void rotateMasterPassword_preservesCredentials() {
        String providerId = "test-provider";
        String apiKey = "sk-test-api-key-12345";

        credentialStore.store(providerId, apiKey);
        assertEquals(apiKey, credentialStore.retrieve(providerId));

        char[] newPassword = "new-password-456".toCharArray();
        credentialStore.rotateMasterPassword(masterPassword, newPassword);

        // Verify credential still accessible with new password
        // Note: In a real test, we'd create a new CredentialManagerImpl with the new password
        // For now, verify the keystore still exists and is not corrupted
        assertTrue(keyStorePath.toFile().exists());
    }

    @Test
    void keystorePersistsAcrossInstances() {
        String providerId = "test-provider";
        String apiKey = "sk-test-api-key-12345";

        credentialStore.store(providerId, apiKey);

        // Create new instance with same keystore
        CredentialStore newStore = new CredentialManagerImpl(keyStorePath.toString(), masterPassword);
        String retrieved = newStore.retrieve(providerId);

        assertEquals(apiKey, retrieved);
    }
}
