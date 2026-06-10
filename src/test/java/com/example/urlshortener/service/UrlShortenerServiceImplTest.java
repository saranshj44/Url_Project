package com.example.urlshortener.service;

import com.example.urlshortener.dto.UrlShortenRequest;
import com.example.urlshortener.dto.UrlShortenResponse;
import com.example.urlshortener.entity.UrlMapping;
import com.example.urlshortener.exception.AliasConflictException;
import com.example.urlshortener.exception.InvalidUrlException;
import com.example.urlshortener.exception.UrlNotFoundException;
import com.example.urlshortener.repository.UrlMappingRepository;
import com.example.urlshortener.util.HashGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlShortenerServiceImplTest {

    @Mock
    private UrlMappingRepository repository;

    @Mock
    private HashGenerator hashGenerator;

    private UrlShortenerServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UrlShortenerServiceImpl(repository, hashGenerator, "http://localhost:8080/");
    }

    @Test
    void shouldShortenNewUrl() {
        String longUrl = "https://google.com";
        UrlShortenRequest request = new UrlShortenRequest(longUrl, null);
        
        when(repository.findByOriginalUrl(longUrl)).thenReturn(Optional.empty());
        
        UrlMapping initialMapping = UrlMapping.builder()
                .id(1L)
                .originalUrl(longUrl)
                .shortCode("temp_abc12")
                .customAlias(false)
                .build();
        when(repository.saveAndFlush(any(UrlMapping.class))).thenReturn(initialMapping);
        when(hashGenerator.generate(1L)).thenReturn("abc123");
        
        UrlMapping savedMapping = UrlMapping.builder()
                .id(1L)
                .originalUrl(longUrl)
                .shortCode("abc123")
                .customAlias(false)
                .build();
        when(repository.save(any(UrlMapping.class))).thenReturn(savedMapping);

        UrlShortenResponse response = service.shortenUrl(request);

        assertNotNull(response);
        assertEquals("abc123", response.getShortCode());
        assertEquals("http://localhost:8080/abc123", response.getShortUrl());
        verify(repository, times(1)).saveAndFlush(any(UrlMapping.class));
        verify(repository, times(1)).save(any(UrlMapping.class));
    }

    @Test
    void shouldReturnExistingShortCodeForDuplicateUrl() {
        String longUrl = "https://google.com";
        UrlShortenRequest request = new UrlShortenRequest(longUrl, null);
        UrlMapping existingMapping = UrlMapping.builder()
                .id(1L)
                .originalUrl(longUrl)
                .shortCode("abc123")
                .customAlias(false)
                .build();
        
        when(repository.findByOriginalUrl(longUrl)).thenReturn(Optional.of(existingMapping));

        UrlShortenResponse response = service.shortenUrl(request);

        assertNotNull(response);
        assertEquals("abc123", response.getShortCode());
        assertEquals("http://localhost:8080/abc123", response.getShortUrl());
        verify(repository, never()).save(any(UrlMapping.class));
    }

    @Test
    void shouldShortenWithCustomAlias() {
        String longUrl = "https://google.com";
        String alias = "google";
        UrlShortenRequest request = new UrlShortenRequest(longUrl, alias);
        
        when(repository.findByShortCode(alias)).thenReturn(Optional.empty());
        
        UrlMapping savedMapping = UrlMapping.builder()
                .originalUrl(longUrl)
                .shortCode(alias)
                .customAlias(true)
                .build();
        when(repository.save(any(UrlMapping.class))).thenReturn(savedMapping);

        UrlShortenResponse response = service.shortenUrl(request);

        assertNotNull(response);
        assertEquals(alias, response.getShortCode());
        assertEquals("http://localhost:8080/google", response.getShortUrl());
        verify(repository, times(1)).save(any(UrlMapping.class));
    }

    @Test
    void shouldThrowAliasConflictExceptionWhenAliasIsTaken() {
        String longUrl = "https://google.com";
        String alias = "google";
        UrlShortenRequest request = new UrlShortenRequest(longUrl, alias);
        
        UrlMapping existingMapping = UrlMapping.builder()
                .originalUrl("https://yahoo.com")
                .shortCode(alias)
                .customAlias(true)
                .build();
        when(repository.findByShortCode(alias)).thenReturn(Optional.of(existingMapping));

        assertThrows(AliasConflictException.class, () -> service.shortenUrl(request));
    }

    @Test
    void shouldReturnExistingMappingIfAliasAndUrlMatch() {
        String longUrl = "https://google.com";
        String alias = "google";
        UrlShortenRequest request = new UrlShortenRequest(longUrl, alias);
        
        UrlMapping existingMapping = UrlMapping.builder()
                .originalUrl(longUrl)
                .shortCode(alias)
                .customAlias(true)
                .build();
        when(repository.findByShortCode(alias)).thenReturn(Optional.of(existingMapping));

        UrlShortenResponse response = service.shortenUrl(request);

        assertNotNull(response);
        assertEquals(alias, response.getShortCode());
        assertEquals("http://localhost:8080/google", response.getShortUrl());
        verify(repository, never()).save(any(UrlMapping.class));
    }

    @Test
    void shouldThrowInvalidUrlExceptionWhenUrlIsEmpty() {
        UrlShortenRequest request = new UrlShortenRequest("", null);
        assertThrows(InvalidUrlException.class, () -> service.shortenUrl(request));
    }

    @Test
    void shouldGetOriginalUrl() {
        String shortCode = "abc123";
        String originalUrl = "https://google.com";
        UrlMapping mapping = UrlMapping.builder()
                .originalUrl(originalUrl)
                .shortCode(shortCode)
                .build();
        
        when(repository.findByShortCode(shortCode)).thenReturn(Optional.of(mapping));

        String result = service.getOriginalUrl(shortCode);

        assertEquals(originalUrl, result);
    }

    @Test
    void shouldThrowUrlNotFoundExceptionWhenShortCodeDoesNotExist() {
        String shortCode = "notexist";
        when(repository.findByShortCode(shortCode)).thenReturn(Optional.empty());

        assertThrows(UrlNotFoundException.class, () -> service.getOriginalUrl(shortCode));
    }
}
