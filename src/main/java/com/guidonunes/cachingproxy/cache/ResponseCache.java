package com.guidonunes.cachingproxy.cache;

import com.guidonunes.cachingproxy.model.ResponseSnapshot;

import java.util.Objects;

public interface ResponseCache {
    LookupResult lookup(String key);
    /**
     * Stores the snapshot for a positive number of seconds.
     * Returns true when the cache confirms the write.
     * Throws IllegalArgumentException if ttlSeconds is zero or negative.
     */
    boolean put(String key, ResponseSnapshot snapshot, long ttlSeconds);

    sealed interface LookupResult permits Hit, Absent, LookupError {
    }

    record Hit(ResponseSnapshot snapshot) implements LookupResult {
        public Hit {
            Objects.requireNonNull(snapshot, "snapshot");
        }
    }

    record Absent() implements LookupResult {
    }

    record LookupError() implements LookupResult {
    }

}
