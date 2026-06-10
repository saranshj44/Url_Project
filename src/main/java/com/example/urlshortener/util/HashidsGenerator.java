package com.example.urlshortener.util;

import org.hashids.Hashids;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class HashidsGenerator implements HashGenerator {

    private final Hashids hashids;

    public HashidsGenerator(
            @Value("${hashids.salt:url-shortener-salt-key-12345}") String salt,
            @Value("${hashids.min-length:6}") int minLength) {
        this.hashids = new Hashids(salt, minLength);
    }

    @Override
    public String generate(Long id) {
        if (id == null || id < 0) {
            throw new IllegalArgumentException("ID must be non-null and non-negative");
        }
        return this.hashids.encode(id);
    }
}
