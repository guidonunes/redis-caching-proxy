package com.guidonunes.cachingproxy.cache;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.RedisClient;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RedisResponseCacheIT {
    private static final int REDIS_PORT = 6379;
    private static final DockerImageName REDIS_IMAGE =
            DockerImageName.parse("redis:8.8.6-trixie");

    @Test
    void connectsToRedisOnMappedPort() {
        try (GenericContainer<?> redis = new GenericContainer<>(REDIS_IMAGE)
                .withExposedPorts(REDIS_PORT)
                .withStartupTimeout(Duration.ofSeconds(30))) {
            redis.start();

            var clientConfig = DefaultJedisClientConfig.builder()
                    .connectionTimeoutMillis(500)
                    .socketTimeoutMillis(500)
                    .build();

            try (RedisClient client = RedisClient.builder()
                    .hostAndPort(redis.getHost(), redis.getMappedPort(REDIS_PORT))
                    .clientConfig(clientConfig)
                    .build()) {
                assertEquals("PONG", client.ping());
            }
        }
    }
}

