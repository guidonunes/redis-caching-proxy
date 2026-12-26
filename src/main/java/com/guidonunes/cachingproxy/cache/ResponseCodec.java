package com.guidonunes.cachingproxy.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.guidonunes.cachingproxy.model.ResponseSnapshot;
import static java.nio.charset.StandardCharsets.UTF_8;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.MapperFeature;

public final class ResponseCodec {
    private static final int MAX_ENCODED_BYTES = 3 * 1024 * 1024;

    private final JsonMapper mapper = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(SerializationFeature.WRITE_DURATIONS_AS_TIMESTAMPS)
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
            .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
            .build();

    public String encode(ResponseSnapshot snapshot) throws JsonProcessingException {
        String json = mapper.writeValueAsString(snapshot);
        checkEncodedSize(json);
        return json;
    }

    public ResponseSnapshot decode(String json) throws JsonProcessingException {
        checkEncodedSize(json);
        ResponseSnapshot snapshot = mapper.readValue(json, ResponseSnapshot.class);
        if (snapshot == null) {
            throw new IllegalArgumentException("Encoded snapshot must be a JSON object");
        }
        return snapshot;
    }


    private static void checkEncodedSize(String json) {
        if(json == null || json.length() > MAX_ENCODED_BYTES
        || json.getBytes(UTF_8).length > MAX_ENCODED_BYTES) {
            throw new IllegalArgumentException(
                    "Encoded snapshot must be present and fit within " + MAX_ENCODED_BYTES + " bytes");
        }
    }
}
