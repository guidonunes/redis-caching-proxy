package com.guidonunes.cachingproxy.config;

public record ProxyConfig (
        int port,
        int ttlSeconds,
        Origin origin,
        RedisEndpoint redisEndpoint,
        String bindAddress
) {
    private static final int MAX_PORT = 65_535;
    private static final int MAX_TTL_SECONDS = 86_400;

    public ProxyConfig {
        if (port < 1 || port > MAX_PORT) {
            throw new IllegalArgumentException("Port must be between 1 and " + MAX_PORT);
        }
        if (ttlSeconds < 1 || ttlSeconds > MAX_TTL_SECONDS) {
            throw new IllegalArgumentException(
                    "TTL must be between 1 and " + MAX_TTL_SECONDS + " seconds");
        }
        if (origin == null) {
            throw new IllegalArgumentException("Origin must be set");
        }
        if (redisEndpoint == null) {
            throw new IllegalArgumentException("Redis endpoint is required");
        }
        bindAddress = HostAddress.validate(bindAddress, "Bind address");
    }
}
