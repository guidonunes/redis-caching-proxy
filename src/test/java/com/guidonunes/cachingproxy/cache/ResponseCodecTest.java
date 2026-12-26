package com.guidonunes.cachingproxy.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.guidonunes.cachingproxy.model.ResponseSnapshot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import static java.nio.charset.StandardCharsets.UTF_8;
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

    @Test
    void enforcesDecodedBodySizeLimit() throws JsonProcessingException {
        var codec = new ResponseCodec();
        var base64 = Base64.getEncoder();
        int limit = 2 * 1024 * 1024;
        String json = """
            {
              "schemaVersion": 1,
              "status": 200,
              "headers": {"content-type": ["application/octet-stream"]},
              "body": "%s",
              "correctedInitialAge": "PT0S",
              "receivedAt": "2026-05-27T12:00:00Z",
              "freshnessDeadline": "2026-05-27T12:01:00Z"
            }
            """;

        byte[] atLimit = new byte[limit];
        atLimit[limit - 1] = (byte) 0xFF;
        var decoded = codec.decode(json.formatted(base64.encodeToString(atLimit)));
        assertArrayEquals(atLimit, decoded.body());

        String oversized = json.formatted(base64.encodeToString(new byte[limit + 1]));
        var error = assertThrows(JsonProcessingException.class, () -> codec.decode(oversized));
        assertInstanceOf(IllegalArgumentException.class, error.getCause());
    }

    @Test
    void enforcesEncodedSnapshotSizeLimit() throws JsonProcessingException {
        var codec = new ResponseCodec();
        var receivedAt = Instant.EPOCH;
        int limit = 3 * 1024 * 1024;

        var original = new ResponseSnapshot(
                ResponseSnapshot.CURRENT_SCHEMA_VERSION,
                200,
                Map.of("x-example", List.of("é")),
                new byte[0],
                Duration.ZERO,
                receivedAt,
                receivedAt.plusSeconds(60)
        );

        String json = codec.encode(original);
        String atLimit = json + " ".repeat(limit - json.getBytes(UTF_8).length);
        assertEquals(original, codec.decode(atLimit));
        assertThrows(IllegalArgumentException.class, () -> codec.decode(atLimit + " "));

        var oversized = new ResponseSnapshot(
                ResponseSnapshot.CURRENT_SCHEMA_VERSION,
                200,
                Map.of("x-example", List.of("é".repeat(2 * 1024 * 1024))),
                new byte[0],
                Duration.ZERO,
                receivedAt,
                receivedAt.plusSeconds(60)
        );

        assertThrows(IllegalArgumentException.class, () -> codec.encode(oversized));
    }

    @Test
    void rejectsMalformedSnapshotJson() throws JsonProcessingException {
        var codec = new ResponseCodec();
        String json = """
                {
                "schemaVersion": 1,
                "status": 200,
                "headers": {},
                "body": "AAEC",
                "correctedInitialAge": "PT0S",
                "receivedAt": "2026-05-27T12:00:00Z",
                "freshnessDeadline": "2026-05-27T12:01:00Z"
                }
                """;
        assertEquals(1, codec.decode(json).schemaVersion());
        assertThrows(IllegalArgumentException.class, () -> codec.decode("null"));
        assertThrows(JsonProcessingException.class, () -> codec.decode(json + "{}"));
        assertThrows(JsonProcessingException.class, () -> codec.decode(
                json.replace("\"schemaVersion\": 1", "\"schemaVersion\": 1, \"schemaVersion\": 1")));
        assertThrows(JsonProcessingException.class, () -> codec.decode(
                json.replace("\"schemaVersion\": 1", "\"schemaVersion\": \"1\"")));
        assertThrows(JsonProcessingException.class, () -> codec.decode(
                json.replace("\"schemaVersion\": 1", "\"schemaVersion\": 1.5")));

    }

}

