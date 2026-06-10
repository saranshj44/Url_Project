package com.example.urlshortener.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HashidsGeneratorTest {

    private HashidsGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new HashidsGenerator("test-salt", 6);
    }

    @Test
    void shouldGenerateConsistentHashForSameId() {
        String hash1 = generator.generate(1001L);
        String hash2 = generator.generate(1001L);
        
        assertEquals(hash1, hash2);
        assertTrue(hash1.length() >= 6);
    }

    @Test
    void shouldGenerateDifferentHashForDifferentIds() {
        String hash1 = generator.generate(1001L);
        String hash2 = generator.generate(1002L);
        
        assertNotEquals(hash1, hash2);
    }

    @Test
    void shouldThrowExceptionForInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> generator.generate(-1L));
        assertThrows(IllegalArgumentException.class, () -> generator.generate(null));
    }
}
