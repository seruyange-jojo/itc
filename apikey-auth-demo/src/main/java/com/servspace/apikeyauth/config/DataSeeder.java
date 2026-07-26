package com.servspace.apikeyauth.config;

import com.servspace.apikeyauth.model.ApiKey;
import com.servspace.apikeyauth.repository.ApiKeyRepository;
import com.servspace.apikeyauth.service.ApiKeyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * On startup, ensures at least one API key exists so the app is testable immediately.
 *
 * Priority:
 *  1. If env var API_KEY_SEED is set, that raw value is hashed and stored (lets you
 *     control the key from outside the app / a .env file / your deployment secrets).
 *  2. Otherwise, if the table is empty, a random key is generated and printed to the
 *     console ONCE so you can copy it for testing.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final ApiKeyRepository apiKeyRepository;
    private final ApiKeyService apiKeyService;

    public DataSeeder(ApiKeyRepository apiKeyRepository, ApiKeyService apiKeyService) {
        this.apiKeyRepository = apiKeyRepository;
        this.apiKeyService = apiKeyService;
    }

    @Override
    public void run(String... args) {
        String seedFromEnv = System.getenv("API_KEY_SEED");

        if (seedFromEnv != null && !seedFromEnv.isBlank()) {
            String hashed = apiKeyService.hash(seedFromEnv);
            if (apiKeyRepository.findByHashedKeyAndActiveTrue(hashed).isEmpty()) {
                apiKeyRepository.save(new ApiKey("seeded-from-env", hashed));
                log.info("Seeded API key from API_KEY_SEED environment variable.");
            }
            return;
        }

        if (apiKeyRepository.count() == 0) {
            String rawKey = apiKeyService.createKey("demo-key");
            log.info("======================================================================");
            log.info("No API_KEY_SEED env var set. Generated a demo API key for local testing:");
            log.info("  {}", rawKey);
            log.info("Use it as: Authorization: Bearer {}", rawKey);
            log.info("This key will NOT be shown again — it is only stored as a hash.");
            log.info("======================================================================");
        }
    }
}
