package com.example.urlshortener.service;

import com.example.urlshortener.dto.UrlShortenRequest;
import com.example.urlshortener.dto.UrlShortenResponse;

public interface UrlShortenerService {
    UrlShortenResponse shortenUrl(UrlShortenRequest request);
    String getOriginalUrl(String shortCode);
}
