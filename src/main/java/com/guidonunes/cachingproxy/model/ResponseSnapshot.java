package com.guidonunes.cachingproxy.model;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

public record ResponseSnapshot (
        int schemaVersion,
        int status,
        Map<String, List<String>> headers,
        byte[] body,
        Duration correctedInitialAge,
        Instant receivedAt,
        Instant freshnessDeadline
){
    public static final int CURRENT_SCHEMA_VERSION = 1;
    private static final int MAX_BODY_BYTES = 2 * 1024 * 1024;

    public ResponseSnapshot {
        if (schemaVersion != CURRENT_SCHEMA_VERSION) {
            throw new IllegalArgumentException("Unsupported snapshot schema version: " + schemaVersion);
        }
        if (status != 200) {
            throw new IllegalArgumentException("Cached response status must be 200");
        }
        if (correctedInitialAge == null || correctedInitialAge.isNegative()) {
            throw new IllegalArgumentException("Corrected initial age must be present and nonnegative");
        }
        if (receivedAt == null || freshnessDeadline == null
                || !freshnessDeadline.isAfter(receivedAt)) {
            throw new IllegalArgumentException("Freshness deadline must be after receipt time");
        }
        if (body == null || body.length > MAX_BODY_BYTES) {
            throw new IllegalArgumentException(
                    "Cached response body must be present and fit within " + MAX_BODY_BYTES + " bytes");
        }

        Map<String, List<String>> copiedHeaders = new LinkedHashMap<>();
        headers.forEach((name, values) -> copiedHeaders.put(name, List.copyOf(values)));
        headers = Collections.unmodifiableMap(copiedHeaders);
        body = body.clone();
    }


    @Override
    public byte[] body() {
        return body.clone();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ResponseSnapshot that
                && schemaVersion == that.schemaVersion
                && status == that.status
                && headers.equals(that.headers)
                && Arrays.equals(body, that.body)
                && Objects.equals(correctedInitialAge, that.correctedInitialAge)
                && Objects.equals(receivedAt, that.receivedAt)
                && Objects.equals(freshnessDeadline, that.freshnessDeadline);
    }

    @Override
    public int hashCode() {
        int metadataHash = Objects.hash(
                schemaVersion, status, headers, correctedInitialAge, receivedAt, freshnessDeadline);
        return 31 * metadataHash + Arrays.hashCode(body);
    }
}
