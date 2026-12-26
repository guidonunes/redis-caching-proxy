package com.guidonunes.cachingproxy.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.guidonunes.cachingproxy.model.ResponseSnapshot;
import static java.nio.charset.StandardCharsets.UTF_8;
import redis.clients.jedis.Response;

public final class ResponseCodec {
    private static final int MAX_ENCODED_BYTES = 3 * 1024 * 1024;

    private final JsonMapper mapper = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(SerializationFeature.WRITE_DURATIONS_AS_TIMESTAMPS)
            .build();

    public String encode(ResponseSnapshot snapshot) throws JsonProcessingException {
        String json = mapper.writeValueAsString(snapshot);
        checkEncodedSize(json);
        return json;
    }

    public ResponseSnapshot decode(String json) throws JsonProcessingException {
        checkEncodedSize(json);
        return mapper.readValue(json, ResponseSnapshot.class);
    }


    private static void checkEncodedSize(String json) {
        if(json == null || json.length() > MAX_ENCODED_BYTES
        || json.getBytes(UTF_8).length > MAX_ENCODED_BYTES) {
            throw new IllegalArgumentException(
                    "Encoded snapshot must be present and fit within " + MAX_ENCODED_BYTES + " bytes");
        }
    }
}
