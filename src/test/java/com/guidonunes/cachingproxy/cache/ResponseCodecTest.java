package com.guidonunes.cachingproxy.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.guidonunes.cachingproxy.model.ResponseSnapshot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ResponseCodecTest {
    @Test
    void roundTripResponseSnapshot() throws JsonProcessingException {
        var codec = new ResponseCodec();
        var receivedAt = Instant.parse("2026-05-27T12:00:00Z");
        var original = new ResponseSnapshot(
                ResponseSnapshot.CURRENT_SCHEMA_VERSION,
                200,
                Map.of("cache-control", List.of("public, max-age=60", "must-revalidate")),
                new byte[] {0, 1, 2},
                Duration.ZERO,
                receivedAt,
                receivedAt.plusSeconds(60)
        );

        String json = codec.encode(original);
        ResponseSnapshot decoded = codec.decode(json);

        assertEquals(original, decoded);
    }

    @Test
    void rejectsUnsupportedSchemaVersion() {
        var codec = new ResponseCodec();
        String json = """
            {
              "schemaVersion": 2,
              "status": 200,
              "headers": {"content-type": ["application/octet-stream"]},
              "body": "AAEC",
              "correctedInitialAge": "PT0S",
              "receivedAt": "2026-05-27T12:00:00Z",
              "freshnessDeadline": "2026-05-27T12:01:00Z"
            }
            """;

        var error = assertThrows(JsonProcessingException.class, () -> codec.decode(json));
        assertInstanceOf(IllegalArgumentException.class, error.getCause());
    }

    @ParameterizedTest
    @CsvSource({
            "404, PT0S, 2026-05-27T12:01:00Z",
            "200, -PT1S, 2026-05-27T12:01:00Z",
            "200, PT0S, 2026-05-27T12:00:00Z"
    })
    void rejectsInvalidSnapshotMetadata(int status, String age, String deadline) {
        var codec = new ResponseCodec();
        String json = """
            {
              "schemaVersion": 1,
              "status": %d,
              "headers": {"content-type": ["application/octet-stream"]},
              "body": "AAEC",
              "correctedInitialAge": "%s",
              "receivedAt": "2026-05-27T12:00:00Z",
              "freshnessDeadline": "%s"
            }
            """.formatted(status, age, deadline);

        var error = assertThrows(JsonProcessingException.class, () -> codec.decode(json));
        assertInstanceOf(IllegalArgumentException.class, error.getCause());
    }

}

