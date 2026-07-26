package com.servspace.urlshortener.service;

import com.servspace.urlshortener.exception.ShortUrlNotFoundException;
import com.servspace.urlshortener.model.UrlMapping;
import com.servspace.urlshortener.repository.UrlMappingRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.net.MalformedURLException;
import java.net.URL;
import java.security.SecureRandom;

@Service
public class UrlShortenerService {

    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 7;
    private static final int MAX_GENERATION_ATTEMPTS = 5;

    private final UrlMappingRepository repository;
    private final SecureRandom random = new SecureRandom();

    public UrlShortenerService(UrlMappingRepository repository) {
        this.repository = repository;
    }

    /**
     * Creates a new short code for the given long URL and persists the mapping.
     * Every call produces a new code, even for a URL that was shortened before —
     * that keeps the model simple and matches how most public shorteners behave.
     */
    public UrlMapping shorten(String longUrl) {
        String normalized = normalize(longUrl);
        String code = generateUniqueCode();
        UrlMapping mapping = new UrlMapping(code, normalized);
        return repository.save(mapping);
    }

    /**
     * Looks up the long URL for a short code. Cached because this is the hot path —
     * every redirect hits it, and the mapping never changes once created, so it's a
     * perfect candidate for caching (unlike visit counts, which do change).
     *
     * Cache name "urlCache" is backed by an in-memory ConcurrentMapCacheManager by
     * default, or by Redis if you set spring.cache.type=redis (see application.properties).
     */
    @Cacheable(value = "urlCache", key = "#shortCode")
    public String resolve(String shortCode) {
        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ShortUrlNotFoundException(shortCode));
        return mapping.getLongUrl();
    }

    /**
     * Increments the visit counter. Deliberately NOT cached and NOT combined with
     * resolve() — visit counts change on every hit, so caching them would mean
     * showing stale numbers. This runs as a direct, atomic DB update instead.
     */
    public void recordVisit(String shortCode) {
        if (!repository.existsByShortCode(shortCode)) {
            throw new ShortUrlNotFoundException(shortCode);
        }
        repository.incrementVisitCount(shortCode);
    }

    public UrlMapping getStats(String shortCode) {
        return repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ShortUrlNotFoundException(shortCode));
    }

    private String generateUniqueCode() {
        for (int attempt = 0; attempt < MAX_GENERATION_ATTEMPTS; attempt++) {
            String candidate = randomCode();
            if (!repository.existsByShortCode(candidate)) {
                return candidate;
            }
        }
        // Astronomically unlikely with 62^7 possibilities, but fail loudly rather
        // than silently return a colliding code if it ever did happen.
        throw new IllegalStateException("Could not generate a unique short code, please retry.");
    }

    private String randomCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }

    private String normalize(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new IllegalArgumentException("URL must not be empty.");
        }
        String candidate = rawUrl.trim();
        if (!candidate.matches("^[a-zA-Z][a-zA-Z0-9+.-]*://.*")) {
            candidate = "https://" + candidate;
        }
        try {
            new URL(candidate); // throws if genuinely malformed
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Not a valid URL: " + rawUrl);
        }
        return candidate;
    }
}
