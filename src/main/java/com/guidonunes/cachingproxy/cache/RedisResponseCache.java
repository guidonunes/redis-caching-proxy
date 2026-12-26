package com.guidonunes.cachingproxy.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.guidonunes.cachingproxy.model.ResponseSnapshot;
import redis.clients.jedis.RedisClient;
import redis.clients.jedis.exceptions.JedisDataException;
import redis.clients.jedis.exceptions.JedisException;
import redis.clients.jedis.params.SetParams;

import java.util.Objects;

public final class RedisResponseCache implements ResponseCache {
    private final RedisClient client;
    private final ResponseCodec codec;

    public RedisResponseCache(RedisClient client, ResponseCodec codec) {
        this.client = Objects.requireNonNull(client, "client must not be null");
        this.codec = Objects.requireNonNull(codec, "codec must not be null");
    }

    @Override
    public LookupResult lookup(String key) {
        String json;
        try {
            json = client.get(key);
        } catch (JedisDataException error) {
            String message = error.getMessage();
            if (message != null && message.startsWith("WRONGTYPE")) {
                return new Absent();
            }
            return new LookupError();
        } catch(JedisException error) {
            return new LookupError();
        }
        if (json == null) {
            return new Absent();
        }
        try {
            return new Hit(codec.decode(json));
        } catch (JsonProcessingException | IllegalArgumentException error) {
            return new Absent();
        }
    }
    @Override
    public boolean put(String key, ResponseSnapshot snapshot, long ttlSeconds) {
        if (ttlSeconds <= 0) {
            throw new IllegalArgumentException("ttlSeconds must be greater than 0");
        }
        Objects.requireNonNull(key, "key must not be null");
        Objects.requireNonNull(snapshot, "snapshot must not be null");

        try {
            String json = codec.encode(snapshot);
            SetParams options = SetParams.setParams().ex(ttlSeconds);
            return "OK".equals(client.set(key, json, options));
        } catch (JsonProcessingException | IllegalArgumentException | JedisException error) {
            return false;
        }

    }
}
