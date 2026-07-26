package com.servspace.apikeyauth.controller;

import com.servspace.apikeyauth.service.ApiKeyService;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
public class SecureController {

    private final ApiKeyService apiKeyService;

    public SecureController(ApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    /** Protected by the ApiKeyAuthFilter — reaching this method means the key was valid. */
    @GetMapping("/api/secure/ping")
    public Map<String, Object> ping() {
        return Map.of(
                "message", "You are authenticated with a valid API key.",
                "timestamp", Instant.now().toString()
        );
    }

    /**
     * Also protected by the same filter (by design: only someone who already holds
     * a valid key can mint another one). In a real system you'd gate this further
     * behind an admin role.
     */
    @PostMapping("/api/keys")
    public Map<String, String> createKey(@RequestBody Map<String, String> body) {
        String label = body.getOrDefault("label", "unlabeled-key");
        String rawKey = apiKeyService.createKey(label);
        return Map.of(
                "label", label,
                "apiKey", rawKey,
                "note", "Store this now — it will not be shown again."
        );
    }

    /** Public health check, excluded from the API key filter. */
    @GetMapping("/actuator/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
