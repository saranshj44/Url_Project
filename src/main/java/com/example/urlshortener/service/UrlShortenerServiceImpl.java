package com.example.urlshortener.service;

import com.example.urlshortener.dto.UrlShortenRequest;
import com.example.urlshortener.dto.UrlShortenResponse;
import com.example.urlshortener.entity.UrlMapping;
import com.example.urlshortener.exception.AliasConflictException;
import com.example.urlshortener.exception.InvalidUrlException;
import com.example.urlshortener.exception.UrlNotFoundException;
import com.example.urlshortener.repository.UrlMappingRepository;
import com.example.urlshortener.util.HashGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
public class UrlShortenerServiceImpl implements UrlShortenerService {

    private final UrlMappingRepository repository;
    private final HashGenerator hashGenerator;
    private final String baseUrl;

    public UrlShortenerServiceImpl(
            UrlMappingRepository repository,
            HashGenerator hashGenerator,
            @Value("${app.base-url:http://localhost:8080/}") String baseUrl) {
        this.repository = repository;
        this.hashGenerator = hashGenerator;
        // Normalize base URL to end with a slash
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
    }

    @Override
    @Transactional
    public UrlShortenResponse shortenUrl(UrlShortenRequest request) {
        String originalUrl = request.getUrl();
        if (originalUrl == null || originalUrl.isBlank()) {
            throw new InvalidUrlException("URL cannot be empty");
        }

        String customAlias = request.getCustomAlias();
        if (customAlias != null && !customAlias.isBlank()) {
            customAlias = customAlias.trim();
            log.info("Processing shorten request with custom alias: {} for URL: {}", customAlias, originalUrl);
            
            Optional<UrlMapping> existingMapping = repository.findByShortCode(customAlias);
            if (existingMapping.isPresent()) {
                UrlMapping mapping = existingMapping.get();
                if (mapping.getOriginalUrl().equals(originalUrl)) {
                    log.info("Found existing mapping matching the custom alias and original URL");
                    return buildResponse(mapping.getShortCode());
                } else {
                    log.warn("Custom alias conflict: {} is already mapped to a different URL", customAlias);
                    throw new AliasConflictException("Alias '" + customAlias + "' is already in use.");
                }
            }

            UrlMapping newMapping = UrlMapping.builder()
                    .originalUrl(originalUrl)
                    .shortCode(customAlias)
                    .customAlias(true)
                    .build();
            UrlMapping saved = repository.save(newMapping);
            log.info("Successfully created custom alias mapping: {} -> {}", customAlias, originalUrl);
            return buildResponse(saved.getShortCode());
        }

        // Check for duplicate URL (idempotency)
        log.info("Processing shorten request for URL: {}", originalUrl);
        Optional<UrlMapping> existingMapping = repository.findByOriginalUrl(originalUrl);
        if (existingMapping.isPresent()) {
            UrlMapping mapping = existingMapping.get();
            log.info("Found duplicate original URL. Returning existing short code: {}", mapping.getShortCode());
            return buildResponse(mapping.getShortCode());
        }

        // Create a temporary unique short code to insert first and get the database-generated ID
        String tempShortCode = "temp_" + java.util.UUID.randomUUID().toString().substring(0, 5);
        UrlMapping newMapping = UrlMapping.builder()
                .originalUrl(originalUrl)
                .shortCode(tempShortCode)
                .customAlias(false)
                .build();

        UrlMapping saved = repository.saveAndFlush(newMapping);

        // Generate actual short code using the generated ID and update
        String shortCode = hashGenerator.generate(saved.getId());
        saved.setShortCode(shortCode);

        UrlMapping updated = repository.save(saved);
        log.info("Successfully created short code mapping: {} -> {}", updated.getShortCode(), originalUrl);
        return buildResponse(updated.getShortCode());
    }

    @Override
    @Transactional(readOnly = true)
    public String getOriginalUrl(String shortCode) {
        if (shortCode == null || shortCode.isBlank()) {
            throw new InvalidUrlException("Short code cannot be empty");
        }
        log.debug("Looking up original URL for short code: {}", shortCode);
        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("Short code '" + shortCode + "' not found"));
        return mapping.getOriginalUrl();
    }

    private UrlShortenResponse buildResponse(String shortCode) {
        return UrlShortenResponse.builder()
                .shortCode(shortCode)
                .shortUrl(baseUrl + shortCode)
                .build();
    }
}
