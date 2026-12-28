package com.guidonunes.cachingproxy.config;

import java.net.URI;
import java.net.URISyntaxException;

public record Origin(URI uri) {
    public Origin {
        if (uri == null || uri.getHost() == null
                || (!"http".equalsIgnoreCase(uri.getScheme())
                && !"https".equalsIgnoreCase(uri.getScheme()))) {
            throw new IllegalArgumentException("Origin must be an absolute HTTP(S) URL with a host");
        }
        if (uri.getRawUserInfo() != null || uri.getRawQuery() != null
                || uri.getRawFragment() != null) {
            throw new IllegalArgumentException("Origin must omit user info, query, and fragment");
        }

        String path = uri.getRawPath();
        if (!path.isEmpty() && !path.equals("/")) {
            throw new IllegalArgumentException("Origin path must be empty or /");
        }

        int port = uri.getPort();
        if (port == 0 || port > 65_535 || uri.getRawAuthority().endsWith(":")) {
            throw new IllegalArgumentException("Origin port must be between 1 and 65535 when specified");
        }
    }

    public static Origin parse(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Origin URL is required");
        }

        URI uri;
        try {
            uri = new URI(value);
        } catch (URISyntaxException error) {
            throw new IllegalArgumentException("Invalid origin URL syntax");
        }
        return new Origin(uri);
    }

    public int effectivePort() {
        int port = uri.getPort();
        if (port != -1) {
            return port;
        }
        return "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
    }
}
