package com.guidonunes.cachingproxy;

import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.RedisClient;

public class RedisPing {

    public static void main(String[] args) {
        DefaultJedisClientConfig clientConfig = DefaultJedisClientConfig.builder()
                .connectionTimeoutMillis(500)
                .socketTimeoutMillis(500)
                .build();

        try (RedisClient client = RedisClient.builder()
                .hostAndPort("127.0.0.1", 6379)
                .clientConfig(clientConfig)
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
