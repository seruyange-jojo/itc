package com.servspace.apikeyauth.repository;

import com.servspace.apikeyauth.model.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {

    Optional<ApiKey> findByHashedKeyAndActiveTrue(String hashedKey);
}
