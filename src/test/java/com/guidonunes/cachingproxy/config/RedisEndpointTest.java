package com.guidonunes.cachingproxy.config;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RedisEndpointTest {
    @ParameterizedTest
    @CsvSource({
            "localhost, 6379, localhost",
            "cache.example, 6380, cache.example",
            "127.0.0.1, 1, 127.0.0.1",
            "::1, 65535, ::1",
            "[::1], 6379, ::1"
    })
    void acceptsValidEndpoints(String host, int port, String expectedHost) {
        RedisEndpoint endpoint = new RedisEndpoint(host, port);

        assertEquals(expectedHost, endpoint.host());
        assertEquals(port, endpoint.port());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            " ", "localhost:6379", "redis://localhost",
            "localhost/path", "300.1.1.1", "bad host"
    })
    void rejectsInvalidHosts(String host) {
        assertThrows(IllegalArgumentException.class, () -> new RedisEndpoint(host, 6379));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 65_536})
    void rejectsInvalidPorts(int port) {
        assertThrows(IllegalArgumentException.class, () -> new RedisEndpoint("localhost", port));
    }
}
