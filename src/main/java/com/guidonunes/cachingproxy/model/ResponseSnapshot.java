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

    public ResponseSnapshot {
        if (schemaVersion != CURRENT_SCHEMA_VERSION) {
            throw new IllegalArgumentException("Unsupported snapshot schema version: " + schemaVersion);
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
