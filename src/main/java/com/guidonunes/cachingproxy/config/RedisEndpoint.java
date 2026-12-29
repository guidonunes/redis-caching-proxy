package com.guidonunes.cachingproxy.config;

import java.net.URI;
import java.net.URISyntaxException;

public record RedisEndpoint(
        String host,
        int port
){
    private static final String INVALID_HOST = "Redis host must be a hostname or IP address";

    public RedisEndpoint {
        if (port < 1 || port > 65_535 ) {
            throw new IllegalArgumentException("Redis port must be between 1 and 65535");

        }
        host = HostAddress.validate(host, "Redis host");
    }

    private static String validateHost(String host) {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("Redis host is required");
        }
        String authority = host.contains(":") && !host.startsWith("[")
                ? "[" + host + "]" : host;
        URI uri;
        try {
            uri = new URI("redis://" + authority);
        } catch (URISyntaxException error) {
            throw new IllegalArgumentException(INVALID_HOST);
        }

        if (!authority.equals(uri.getHost())) {
            throw new IllegalArgumentException(INVALID_HOST);
        }

        return authority.startsWith("[")
                ? authority.substring(1, authority.length() -1 )
                : authority;
    }
}
