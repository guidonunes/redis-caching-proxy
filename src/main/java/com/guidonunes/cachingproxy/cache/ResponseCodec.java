package com.guidonunes.cachingproxy.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.guidonunes.cachingproxy.model.ResponseSnapshot;
import redis.clients.jedis.Response;

public final class ResponseCodec {
    private final JsonMapper mapper = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(SerializationFeature.WRITE_DURATIONS_AS_TIMESTAMPS)
            .build();

    public String encode(ResponseSnapshot snapshot) throws JsonProcessingException {
        return mapper.writeValueAsString(snapshot);
    }

    public ResponseSnapshot decode(String json) throws JsonProcessingException {
        return mapper.readValue(json, ResponseSnapshot.class);
    }
}
