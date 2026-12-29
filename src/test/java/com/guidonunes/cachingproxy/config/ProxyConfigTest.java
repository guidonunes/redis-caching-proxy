package com.guidonunes.cachingproxy.config;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ProxyConfigTest {

    private static final Origin ORIGIN = Origin.parse("https://example.com");
    private static final RedisEndpoint REDIS = new RedisEndpoint("localhost", 6379);

    @ParameterizedTest
    @CsvSource({"3000, 60", "1, 1", "65535, 86400"})
    void acceptValidSettings(int port, int ttlSeconds) {
        ProxyConfig config = new ProxyConfig(port, ttlSeconds, ORIGIN, REDIS, "127.0.0.1");

        assertEquals(port, config.port());
        assertEquals(ttlSeconds, config.ttlSeconds());
    }

    @ParameterizedTest
    @CsvSource ({"0, 60", "65536, 60", "3000, 0", "3000, 86401"})
    void rejectOutOfRangeSettings(int port, int ttlSeconds) {
        assertThrows(IllegalArgumentException.class, () -> new ProxyConfig(port, ttlSeconds, ORIGIN,REDIS, "127.0.0.1"));
    }
}
