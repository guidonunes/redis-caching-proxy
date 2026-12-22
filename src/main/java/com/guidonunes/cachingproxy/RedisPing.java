package com.guidonunes.cachingproxy;

import redis.clients.jedis.ConnectionPoolConfig;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.RedisClient;

import java.time.Duration;

public class RedisPing {

    public static void main(String[] args) {
        DefaultJedisClientConfig clientConfig = DefaultJedisClientConfig.builder()
                .connectionTimeoutMillis(500)
                .socketTimeoutMillis(500)
                .build();

        ConnectionPoolConfig poolConfig = new ConnectionPoolConfig();
        poolConfig.setMaxTotal(2);
        poolConfig.setBlockWhenExhausted(true);
        poolConfig.setMaxWait(Duration.ofMillis(250));

        try (RedisClient client = RedisClient.builder()
                .hostAndPort("127.0.0.1", 6379)
                .clientConfig(clientConfig)
                .poolConfig(poolConfig)
                .build()) {
            System.out.println(client.ping());
            long createdAfterFirstPing = client.getPool().getCreatedCount();

            System.out.println(client.ping());
            long createdAfterSecondPing = client.getPool().getCreatedCount();

            System.out.printf("Connections created after each PING = %d, %d%n",
                    createdAfterFirstPing, createdAfterSecondPing);
            System.out.printf("Active = %d, idle = %d%n",
                    client.getPool().getNumActive(), client.getPool().getNumIdle());
        }
    }
}
