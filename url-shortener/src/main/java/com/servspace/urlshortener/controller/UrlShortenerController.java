package com.servspace.urlshortener.controller;

import com.servspace.urlshortener.model.UrlMapping;
import com.servspace.urlshortener.service.UrlShortenerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@RestController
public class UrlShortenerController {

    private final UrlShortenerService service;

    // In a real deployment this would come from config (e.g. your real domain).
    private static final String BASE_URL = "http://localhost:8080/";

    public UrlShortenerController(UrlShortenerService service) {
        this.service = service;
    }

    /** Creates a short code for a long URL. */
    @PostMapping("/api/shorten")
    public ResponseEntity<Map<String, Object>> shorten(@Valid @RequestBody ShortenRequest request) {
        UrlMapping mapping = service.shorten(request.getLongUrl());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "shortCode", mapping.getShortCode(),
                "shortUrl", BASE_URL + mapping.getShortCode(),
                "longUrl", mapping.getLongUrl()
        ));
    }

    /** Pure API expansion — returns the long URL as JSON, does not redirect. Still counts as a visit. */
    @GetMapping("/api/expand/{shortCode}")
    public ResponseEntity<Map<String, String>> expand(@PathVariable String shortCode) {
        String longUrl = service.resolve(shortCode);
        service.recordVisit(shortCode);
        return ResponseEntity.ok(Map.of("shortCode", shortCode, "longUrl", longUrl));
    }

    /** Browser-friendly endpoint: hitting the short link in a browser actually redirects you. */
    @GetMapping("/{shortCode:[a-zA-Z0-9]{7}}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        String longUrl = service.resolve(shortCode);
        service.recordVisit(shortCode);
        return ResponseEntity.status(HttpStatus.FOUND) // 302
                .location(URI.create(longUrl))
                .build();
    }

    /** Visit tracking. */
    @GetMapping("/api/stats/{shortCode}")
    public ResponseEntity<Map<String, Object>> stats(@PathVariable String shortCode) {
        UrlMapping mapping = service.getStats(shortCode);
        return ResponseEntity.ok(Map.of(
                "shortCode", mapping.getShortCode(),
                "longUrl", mapping.getLongUrl(),
                "visitCount", mapping.getVisitCount(),
                "createdAt", mapping.getCreatedAt().toString()
        ));
    }

    @GetMapping("/actuator/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
