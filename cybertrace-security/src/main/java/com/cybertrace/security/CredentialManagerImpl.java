package com.cybertrace.security;

import com.cybertrace.core.port.CredentialStore;
import com.cybertrace.core.exception.CredentialException;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

public class CredentialManagerImpl implements CredentialStore {
    private static final String KEYSTORE_PATH_PROP = "cybertrace.keystore.path";
    private static final String KEYSTORE_PASSWORD_PROP = "cybertrace.keystore.password";
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128;
    private static final int PBKDF2_ITERATIONS = 100_000;
    private static final int KEY_LENGTH = 256;
    private static final int NONCE_LENGTH = 12;
    private static final String PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String KEY_ALIAS_PREFIX = "provider:";

    private final java.security.KeyStore keyStore;
    private SecretKey masterKey;
    private final java.nio.file.Path keyStorePath;
    private final java.nio.file.Path saltPath;
    private final char[] keyStorePassword;

    private static final char[] DEFAULT_KEYSTORE_PASSWORD = "cybertrace-keystore-default".toCharArray();

    public CredentialManagerImpl(String keyStorePath, char[] masterPassword) {
        try {
            this.keyStorePath = java.nio.file.Paths.get(keyStorePath).toAbsolutePath().normalize();
            this.saltPath = this.keyStorePath.resolveSibling(this.keyStorePath.getFileName() + ".salt");
            // Use default keystore password if master password is empty (JCEKS requires non-empty password)
            this.keyStorePassword = (masterPassword == null || masterPassword.length == 0) 
                ? DEFAULT_KEYSTORE_PASSWORD.clone() 
                : masterPassword.clone();
            this.keyStore = loadOrCreateKeyStore(this.keyStorePath.toString(), this.keyStorePassword);
            this.masterKey = deriveMasterKey(masterPassword, getOrCreateSalt(this.saltPath.toString()));
        } catch (Exception e) {
            throw new CredentialException(CredentialException.Code.KEYSTORE_ERROR, "Failed to initialize credential manager", e);
        }
    }

    private java.security.KeyStore loadOrCreateKeyStore(String path, char[] password) throws Exception {
        java.security.KeyStore ks = java.security.KeyStore.getInstance("JCEKS");
        java.io.File file = new java.io.File(path);
        file.getParentFile().mkdirs();

        if (file.exists()) {
            try (var fis = new java.io.FileInputStream(file)) {
                ks.load(fis, password);
            }
        } else {
            ks.load(null, password);
            try (var fos = new java.io.FileOutputStream(file)) {
                ks.store(fos, password);
            }
        }
        return ks;
    }

    private byte[] getOrCreateSalt(String saltFilePath) throws Exception {
        java.io.File saltFile = new java.io.File(saltFilePath);
        if (saltFile.exists()) {
            return java.nio.file.Files.readAllBytes(saltFile.toPath());
        }
        byte[] salt = new byte[32];
        new SecureRandom().nextBytes(salt);
        java.nio.file.Files.write(saltFile.toPath(), salt);
        return salt;
    }

    private SecretKey deriveMasterKey(char[] password, byte[] salt) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM);
        KeySpec spec = new PBEKeySpec(password, salt, PBKDF2_ITERATIONS, KEY_LENGTH);
        SecretKey tmp = factory.generateSecret(spec);
        return new SecretKeySpec(tmp.getEncoded(), "AES");
    }

    @Override
    public void store(String providerId, String apiKey) {
        try {
            if (apiKey == null || apiKey.isBlank()) {
                throw new CredentialException(CredentialException.Code.ENCRYPTION_FAILED, "API key cannot be blank");
            }
            byte[] nonce = new byte[NONCE_LENGTH];
            new SecureRandom().nextBytes(nonce);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, nonce);
            cipher.init(Cipher.ENCRYPT_MODE, masterKey, spec);

            byte[] plaintext = apiKey.getBytes(StandardCharsets.UTF_8);
            byte[] ciphertext = cipher.doFinal(plaintext);

            // Combine nonce + ciphertext for storage
            byte[] combined = new byte[NONCE_LENGTH + ciphertext.length];
            System.arraycopy(nonce, 0, combined, 0, NONCE_LENGTH);
            System.arraycopy(ciphertext, 0, combined, NONCE_LENGTH, ciphertext.length);

            String encoded = Base64.getEncoder().encodeToString(combined);
            String alias = KEY_ALIAS_PREFIX + providerId;

            // Store as SecretKeyEntry
            var entry = new java.security.KeyStore.SecretKeyEntry(
                new SecretKeySpec(encoded.getBytes(StandardCharsets.UTF_8), "RAW")
            );
            keyStore.setEntry(alias, entry, new java.security.KeyStore.PasswordProtection(new char[0]));
            saveKeyStore();
        } catch (Exception e) {
            throw new CredentialException(CredentialException.Code.ENCRYPTION_FAILED, "Failed to store credential", e);
        }
    }

    @Override
    public String retrieve(String providerId) {
        try {
            String alias = KEY_ALIAS_PREFIX + providerId;
            if (!keyStore.containsAlias(alias)) {
                throw new CredentialException(CredentialException.Code.KEY_NOT_FOUND, "Credential not found for provider: " + providerId);
            }

            java.security.KeyStore.Entry entry = keyStore.getEntry(alias, new java.security.KeyStore.PasswordProtection(new char[0]));
            if (entry == null) {
                throw new CredentialException(CredentialException.Code.KEY_NOT_FOUND, "Credential entry is null for provider: " + providerId);
            }
            if (!(entry instanceof java.security.KeyStore.SecretKeyEntry)) {
                throw new CredentialException(CredentialException.Code.KEY_NOT_FOUND, "Credential entry is not a SecretKeyEntry for provider: " + providerId);
            }
            var secretEntry = (java.security.KeyStore.SecretKeyEntry) entry;
            String encoded = new String(secretEntry.getSecretKey().getEncoded(), StandardCharsets.UTF_8);
            byte[] combined = Base64.getDecoder().decode(encoded);

            byte[] nonce = new byte[NONCE_LENGTH];
            System.arraycopy(combined, 0, nonce, 0, NONCE_LENGTH);
            byte[] ciphertext = new byte[combined.length - NONCE_LENGTH];
            System.arraycopy(combined, NONCE_LENGTH, ciphertext, 0, ciphertext.length);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, nonce);
            cipher.init(Cipher.DECRYPT_MODE, masterKey, spec);

            byte[] plaintext = cipher.doFinal(ciphertext);
            return new String(plaintext, StandardCharsets.UTF_8);
        } catch (CredentialException e) {
            throw e;
        } catch (Exception e) {
            throw new CredentialException(CredentialException.Code.DECRYPTION_FAILED, "Failed to retrieve credential", e);
        }
    }

    @Override
    public void delete(String providerId) {
        try {
            String alias = KEY_ALIAS_PREFIX + providerId;
            if (keyStore.containsAlias(alias)) {
                keyStore.deleteEntry(alias);
                saveKeyStore();
            }
        } catch (Exception e) {
            throw new CredentialException(CredentialException.Code.KEYSTORE_ERROR, "Failed to delete credential", e);
        }
    }

    @Override
    public boolean exists(String providerId) {
        String alias = KEY_ALIAS_PREFIX + providerId;
        try {
            return keyStore.containsAlias(alias);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void rotateMasterPassword(char[] oldPassword, char[] newPassword) {
        try {
            // Re-derive master key with new password using the stored salt path
            byte[] salt = getOrCreateSalt(saltPath.toString());
            SecretKey newMasterKey = deriveMasterKey(newPassword, salt);

            // Re-encrypt all entries
            java.util.Enumeration<String> aliases = keyStore.aliases();
            while (aliases.hasMoreElements()) {
                String alias = aliases.nextElement();
                if (alias.startsWith(KEY_ALIAS_PREFIX)) {
                    var entry = (java.security.KeyStore.SecretKeyEntry) keyStore.getEntry(alias, new java.security.KeyStore.PasswordProtection(new char[0]));
                    String encoded = new String(entry.getSecretKey().getEncoded(), StandardCharsets.UTF_8);
                    byte[] combined = Base64.getDecoder().decode(encoded);

                    // Decrypt with old key
                    byte[] nonce = new byte[NONCE_LENGTH];
                    System.arraycopy(combined, 0, nonce, 0, NONCE_LENGTH);
                    byte[] ciphertext = new byte[combined.length - NONCE_LENGTH];
                    System.arraycopy(combined, NONCE_LENGTH, ciphertext, 0, ciphertext.length);

                    Cipher cipher = Cipher.getInstance(ALGORITHM);
                    GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, nonce);
                    cipher.init(Cipher.DECRYPT_MODE, masterKey, spec);
                    byte[] plaintext = cipher.doFinal(ciphertext);

                    // Re-encrypt with new key
                    byte[] newNonce = new byte[12];
                    new SecureRandom().nextBytes(newNonce);
                    Cipher newCipher = Cipher.getInstance(ALGORITHM);
                    GCMParameterSpec newSpec = new GCMParameterSpec(128, newNonce);
                    newCipher.init(Cipher.ENCRYPT_MODE, newMasterKey, newSpec);
                    byte[] newCiphertext = newCipher.doFinal(plaintext);

                    byte[] newCombined = new byte[NONCE_LENGTH + newCiphertext.length];
                    System.arraycopy(newNonce, 0, newCombined, 0, NONCE_LENGTH);
                    System.arraycopy(newCiphertext, 0, newCombined, NONCE_LENGTH, newCiphertext.length);
                    String newEncoded = Base64.getEncoder().encodeToString(newCombined);

                    var newEntry = new java.security.KeyStore.SecretKeyEntry(
                        new SecretKeySpec(newEncoded.getBytes(java.nio.charset.StandardCharsets.UTF_8), "RAW")
                    );
                    keyStore.setEntry(alias, newEntry, new java.security.KeyStore.PasswordProtection(new char[0]));
                }
            }

            // Update master key reference
            this.masterKey = newMasterKey;
            saveKeyStore();
        } catch (Exception e) {
            throw new CredentialException(CredentialException.Code.KEYSTORE_ERROR, "Failed to rotate master password", e);
        }
    }

    private void saveKeyStore() {
        try {
            java.io.File file = keyStorePath.toFile();
            file.getParentFile().mkdirs();
            try (var fos = new java.io.FileOutputStream(file)) {
                keyStore.store(fos, keyStorePassword);
            }
        } catch (Exception e) {
            throw new CredentialException(CredentialException.Code.KEYSTORE_ERROR, "Failed to save keystore", e);
        }
    }
}
