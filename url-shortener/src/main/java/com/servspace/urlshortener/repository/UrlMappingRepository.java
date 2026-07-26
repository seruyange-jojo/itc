package com.servspace.urlshortener.repository;

import com.servspace.urlshortener.model.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long> {

    Optional<UrlMapping> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    /**
     * Atomic increment at the database level (UPDATE ... SET visit_count = visit_count + 1)
     * rather than "read the row, add 1 in Java, write it back" — the latter has a race
     * condition if two requests hit the same short code at the same instant.
     */
    @Modifying
    @Transactional
    @Query("UPDATE UrlMapping u SET u.visitCount = u.visitCount + 1 WHERE u.shortCode = :shortCode")
    void incrementVisitCount(@Param("shortCode") String shortCode);
}
