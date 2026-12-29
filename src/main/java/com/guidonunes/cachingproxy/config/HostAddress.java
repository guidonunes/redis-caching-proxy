package com.guidonunes.cachingproxy.config;

import java.net.URI;
import java.net.URISyntaxException;

public final class HostAddress {
    private HostAddress() {}

    static String validate(String host, String label) {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }

        String authority = host.contains(":")  && !host.startsWith("[")
                ? "[" + host + "]"
                : host;

        String invalidMessage = label + " must be a hostname or IP address";

        URI uri;
        try {
            uri = new URI("//" + authority);
        } catch (URISyntaxException error) {
            throw new IllegalArgumentException(invalidMessage);
        }

        if (!authority.equals(uri.getHost())) {
            throw new IllegalArgumentException(invalidMessage);
        }

        return authority.startsWith("[")
                ? authority.substring(1, authority.length() -1)
                : authority;
    }
}
