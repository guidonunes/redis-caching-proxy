package com.guidonunes.cachingproxy.cache;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.RedisClient;
import com.guidonunes.cachingproxy.model.ResponseSnapshot;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;


import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RedisResponseCacheIT {
    private static final int REDIS_PORT = 6379;
    private static final DockerImageName REDIS_IMAGE =
            DockerImageName.parse("redis:8.8.6-trixie");

    @Test
    void roundTripsSnapshotWithPositiveTtl() throws InterruptedException {
        try (GenericContainer<?> redis = newRedisContainer()) {
            redis.start();


            try (RedisClient client = newRedisClient(redis)) {
                ResponseCache cache = new RedisResponseCache(client, new ResponseCodec());
                String key = "caching-proxy:lab:it:round-trip";
                long ttlSeconds = 60;
                Instant receivedAt = Instant.now();

                ResponseSnapshot original = new ResponseSnapshot(
                        ResponseSnapshot.CURRENT_SCHEMA_VERSION,
                        200,
                        Map.of("cache-control", List.of("public, max-age=60", "must-revalidate")),
                        new byte[] {0, 1, (byte) 0xFF},
                        Duration.ZERO,
                        receivedAt,
                        receivedAt.plusSeconds(ttlSeconds)
                );

                assertInstanceOf(ResponseCache.Absent.class, cache.lookup(key));
                assertTrue(cache.put(key, original, ttlSeconds), "Redis should confirm the write");

                long remainingSeconds = client.ttl(key);
                assertTrue(remainingSeconds > 0 && remainingSeconds <= ttlSeconds,
                        () -> "Expected a positive TTL of at most 60 seconds, got " + remainingSeconds);

                ResponseCache.Hit hit = assertInstanceOf(ResponseCache.Hit.class, cache.lookup(key));
                assertEquals(original, hit.snapshot());

                String expiringKey = "caching-proxy:lab:it:expiration";
                assertTrue(cache.put(expiringKey, original, 3), "Redis should confirm the short-lived write");
                assertInstanceOf(ResponseCache.Hit.class, cache.lookup(expiringKey));

                long waitStarted = System.nanoTime();
                long maxWaitNanos = Duration.ofSeconds(8).toNanos();
                ResponseCache.LookupResult result = cache.lookup(expiringKey);

                while (result instanceof ResponseCache.Hit
                        && System.nanoTime() - waitStarted < maxWaitNanos) {
                    Thread.sleep(50);
                    result = cache.lookup(expiringKey);
                }

                assertInstanceOf(ResponseCache.Absent.class, result);
                assertEquals(-2L, client.ttl(expiringKey), "The expired key should be gone from Redis");
            }
        }
    }

    @Test
    void closesClientPoolWhileRedisIsStillRunning() {
        try (GenericContainer<?> redis = newRedisContainer()) {
            redis.start();

            RedisClient client = newRedisClient(redis);
            var pool = client.getPool();

            try (client) {
                assertEquals("PONG", client.ping());
                assertTrue(pool.getNumIdle() > 0, "PING should leave an idle connection");
            }

            assertTrue(pool.isClosed(), "Closing the client should close its pool");
            assertEquals(0, pool.getNumIdle(), "The closed pool should release idle connections");

            try (RedisClient probe = newRedisClient(redis)) {
                assertEquals("PONG", probe.ping());
            }
        }
    }

    @Test
    void reportsReadAndWriteFailuresWhenRedisStops() {
        try (GenericContainer<?> redis = newRedisContainer()) {
            redis.start();

            try (RedisClient client = newRedisClient(redis)) {
                ResponseCache cache = new RedisResponseCache(client, new ResponseCodec());
                String key = "caching-proxy:lab:it:outage";
                Instant receivedAt = Instant.now();

                ResponseSnapshot snapshot = new ResponseSnapshot(
                        ResponseSnapshot.CURRENT_SCHEMA_VERSION,
                        200,
                        Map.of("cache-control", List.of("public, max-age=60")),
                        new byte[] {1, 2, 3},
                        Duration.ZERO,
                        receivedAt,
                        receivedAt.plusSeconds(60)
                );

                assertInstanceOf(ResponseCache.Absent.class, cache.lookup(key));
                assertTrue(cache.put(key, snapshot, 60));
                assertInstanceOf(ResponseCache.Hit.class, cache.lookup(key));

                redis.stop();

                assertInstanceOf(ResponseCache.LookupError.class, cache.lookup(key));
                assertFalse(cache.put(key, snapshot, 60));
            }
        }
    }


    private static GenericContainer<?> newRedisContainer() {
        return new GenericContainer<>(REDIS_IMAGE)
                .withExposedPorts(REDIS_PORT)
                .withStartupTimeout(Duration.ofSeconds(30));
    }

    private static RedisClient newRedisClient(GenericContainer<?> redis) {
        var clientConfig = DefaultJedisClientConfig.builder()
                .connectionTimeoutMillis(500)
                .socketTimeoutMillis(500)
                .build();
        return RedisClient.builder()
                .hostAndPort(redis.getHost(), redis.getMappedPort(REDIS_PORT))
                .clientConfig(clientConfig)
                .build();
    }
}

