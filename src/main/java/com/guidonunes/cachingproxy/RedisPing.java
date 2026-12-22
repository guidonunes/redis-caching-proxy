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
            String reply = client.ping();
            System.out.println(reply);
        }
    }
}
