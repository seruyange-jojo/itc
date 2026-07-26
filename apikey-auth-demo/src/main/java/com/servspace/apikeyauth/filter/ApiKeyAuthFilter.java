package com.servspace.apikeyauth.filter;

import com.servspace.apikeyauth.service.ApiKeyService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Runs once per request. Looks for "Authorization: Bearer <API_KEY>".
 * - Missing/malformed header  -> 403
 * - Header present but key not valid/active -> 403
 * - Valid key -> request proceeds, and a minimal Authentication is placed
 *   on the SecurityContext so downstream code (and Spring Security's own
 *   authorizeHttpRequests rules) treat the request as authenticated.
 */
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    private static final String HEADER = "Authorization";
    private static final String PREFIX = "Bearer ";

    private final ApiKeyService apiKeyService;
    private final List<String> permitAllPaths;

    public ApiKeyAuthFilter(ApiKeyService apiKeyService, List<String> permitAllPaths) {
        this.apiKeyService = apiKeyService;
        this.permitAllPaths = permitAllPaths;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return permitAllPaths.stream().anyMatch(path::startsWith);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader(HEADER);

        if (header == null || !header.startsWith(PREFIX)) {
            reject(response, "Missing or malformed Authorization header. Expected: Bearer <API_KEY>");
            return;
        }

        String rawKey = header.substring(PREFIX.length()).trim();

        if (!apiKeyService.isValid(rawKey)) {
            reject(response, "Invalid or inactive API key.");
            return;
        }

        // Mark the request authenticated so Spring Security's filter chain lets it through.
        var authentication = new UsernamePasswordAuthenticationToken(
                "api-key-client", null, List.of());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }

    private void reject(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN); // 403
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"error\": \"Forbidden\", \"message\": \"" + message + "\"}");
    }
}
