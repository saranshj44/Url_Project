package com.example.urlshortener.controller;

import com.example.urlshortener.dto.UrlShortenRequest;
import com.example.urlshortener.dto.UrlShortenResponse;
import com.example.urlshortener.service.UrlShortenerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "URL Shortener API", description = "Operations for generating shortened URLs and resolving redirects")
public class UrlController {

    private final UrlShortenerService urlShortenerService;

    @PostMapping("/shorten")
    @Operation(summary = "Shorten a URL", description = "Generates a unique short code for the provided long URL. Supports custom alias. If the same URL already has a short code, the existing mapping is returned (idempotency).")
    public ResponseEntity<UrlShortenResponse> shortenUrl(@Valid @RequestBody UrlShortenRequest request) {
        log.info("Received request to shorten URL: {}", request.getUrl());
        UrlShortenResponse response = urlShortenerService.shortenUrl(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{shortCode}")
    @Operation(summary = "Redirect to Original URL", description = "Looks up the original URL from the short code and performs a 301 Moved Permanently HTTP redirect.")
    public ResponseEntity<Void> redirectToOriginalUrl(@PathVariable String shortCode) {
        log.debug("Received request to redirect shortCode: {}", shortCode);
        String originalUrl = urlShortenerService.getOriginalUrl(shortCode);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(originalUrl));
        
        log.info("Redirecting shortCode: {} to originalUrl: {}", shortCode, originalUrl);
        return new ResponseEntity<>(headers, HttpStatus.MOVED_PERMANENTLY);
    }
}
