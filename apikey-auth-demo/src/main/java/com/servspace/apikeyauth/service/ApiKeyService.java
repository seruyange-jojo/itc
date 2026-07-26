package com.servspace.apikeyauth.service;

import com.servspace.apikeyauth.model.ApiKey;
import com.servspace.apikeyauth.repository.ApiKeyRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public ApiKeyService(ApiKeyRepository apiKeyRepository) {
        this.apiKeyRepository = apiKeyRepository;
    }

    /**
     * Returns true only if the given raw key hashes to an active, known key.
     * Constant-time-ish in practice because the comparison happens on fixed-length
     * hex strings and the real cost (DB round trip) dominates timing anyway.
     */
    public boolean isValid(String rawKey) {
        if (rawKey == null || rawKey.isBlank()) {
            return false;
        }
        String hashed = hash(rawKey);
        return apiKeyRepository.findByHashedKeyAndActiveTrue(hashed).isPresent();
    }

    /** Generates a new random API key, e.g. "sk_live_9f3a1c...". Show this to the caller ONCE. */
    public String generateRawKey() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return "sk_live_" + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** Creates and persists a new key record, returning the raw key to hand back to the caller. */
    public String createKey(String label) {
        String rawKey = generateRawKey();
        ApiKey entity = new ApiKey(label, hash(rawKey));
        apiKeyRepository.save(entity);
        return rawKey;
    }

    public String hash(String rawKey) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(rawKey.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed to be available on every JVM; this can't actually happen.
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
