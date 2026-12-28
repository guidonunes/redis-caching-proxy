package com.guidonunes.cachingproxy.config;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OriginTest {
    @ParameterizedTest
    @CsvSource({
            "http://example.com, 80",
            "https://example.com/, 443",
            "HTTPS://example.com:8443/, 8443",
            "http://[::1]:8080, 8080"
    })
    void acceptsRootUrlsAndDeterminesPort(String url, int expectedPort) {
        assertEquals(expectedPort, Origin.parse(url).effectivePort());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "/products",
            "ftp://example.com",
            "https:/",
            "https://example.com/products",
            "https://example.com?",
            "https://example.com/#",
            "https://user@example.com",
            "https://example.com:0",
            "https://example.com:65536",
            "https://example.com:",
            "https://exa mple.com"
    })
    void rejectsInvalidOrigins(String url) {
        assertThrows(IllegalArgumentException.class, () -> Origin.parse(url));
    }
}