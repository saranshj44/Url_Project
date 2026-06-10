package com.example.urlshortener.controller;

import com.example.urlshortener.dto.UrlShortenRequest;
import com.example.urlshortener.entity.UrlMapping;
import com.example.urlshortener.repository.UrlMappingRepository;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UrlControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UrlMappingRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    @Test
    void shouldCreateShortUrlSuccessfully() throws Exception {
        UrlShortenRequest request = new UrlShortenRequest("https://example.com", null);

        mockMvc.perform(post("/shorten")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shortCode", notNullValue()))
                .andExpect(jsonPath("$.shortUrl", containsString("/")));
    }

    @Test
    void shouldCreateShortUrlWithCustomAlias() throws Exception {
        UrlShortenRequest request = new UrlShortenRequest("https://example.com", "myalias");

        mockMvc.perform(post("/shorten")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shortCode").value("myalias"))
                .andExpect(jsonPath("$.shortUrl", containsString("/myalias")));
    }

    @Test
    void shouldReturnConflictForDuplicateCustomAlias() throws Exception {
        repository.save(UrlMapping.builder()
                .originalUrl("https://different.com")
                .shortCode("conflict")
                .customAlias(true)
                .build());

        UrlShortenRequest request = new UrlShortenRequest("https://example.com", "conflict");

        mockMvc.perform(post("/shorten")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("already in use")));
    }

    @Test
    void shouldRedirectToOriginalUrl() throws Exception {
        UrlMapping mapping = repository.save(UrlMapping.builder()
                .originalUrl("https://example.com")
                .shortCode("xyz123")
                .customAlias(false)
                .build());

        mockMvc.perform(get("/{shortCode}", mapping.getShortCode()))
                .andExpect(status().isMovedPermanently())
                .andExpect(header().string("Location", "https://example.com"));
    }

    @Test
    void shouldReturnNotFoundForNonExistentShortCode() throws Exception {
        mockMvc.perform(get("/{shortCode}", "nonexistent"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("not found")));
    }

    @Test
    void shouldReturnBadRequestForInvalidUrlPattern() throws Exception {
        UrlShortenRequest request = new UrlShortenRequest("invalid-url-no-http", null);

        mockMvc.perform(post("/shorten")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("must start with http:// or https://")));
    }

    @Test
    void shouldHandleRootPath() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("No static resource")));
    }
}
