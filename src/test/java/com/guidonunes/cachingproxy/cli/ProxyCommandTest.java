package com.guidonunes.cachingproxy.cli;

import com.guidonunes.cachingproxy.config.Origin;
import com.guidonunes.cachingproxy.config.ProxyConfig;
import com.guidonunes.cachingproxy.config.RedisEndpoint;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import picocli.CommandLine;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProxyCommandTest {
    private static final String ORIGIN_URL = "https://example.com";
    private static final Origin ORIGIN = Origin.parse(ORIGIN_URL);

    @Test
    void usesDefaultsWhenOptionsAreOmitted() {
        ProxyCommand command = new ProxyCommand();
        new CommandLine(command).parseArgs("--origin", ORIGIN_URL);

        assertEquals(
                new ProxyConfig(3000, 60, ORIGIN, new RedisEndpoint("localhost", 6379), "127.0.0.1"),
                command.toConfig());
    }

    @Test
    void usesExplicitPortTtlAndRedisEndpoint() {
        ProxyCommand command = new ProxyCommand();
        new CommandLine(command).parseArgs(
                "--origin", ORIGIN_URL,
                "--port", "8080", "--ttl", "120",
                "--redis-host", "cache.example", "--redis-port", "6380", "--bind", "0.0.0.0");

        assertEquals(
                new ProxyConfig(8080, 120, ORIGIN, new RedisEndpoint("cache.example", 6380), "0.0.0.0"),
                command.toConfig());
    }

    @Test
    void reportsCacheClearingUnavailableWithoutOrigin() {
        StringWriter output = new StringWriter();
        StringWriter errors = new StringWriter();
        CommandLine cli = new CommandLine(new ProxyCommand())
                .setOut(new PrintWriter(output))
                .setErr(new PrintWriter(errors));

        assertEquals(1, cli.execute("--clear-cache", "--redis-host", "cache.example",
                "--redis-port", "6380"));
        assertEquals("", output.toString());
        assertTrue(errors.toString().contains("Cache clearing is unavailable"), errors::toString);
    }

    @Test
    void rejectsInvalidRedisPortInClearMode() {
        StringWriter errors = new StringWriter();
        CommandLine cli = new CommandLine(new ProxyCommand())
                .setErr(new PrintWriter(errors));

        assertEquals(2, cli.execute("--clear-cache", "--redis-port", "0"));
        assertTrue(errors.toString().contains("Redis port must be between"), errors::toString);
    }

    @ParameterizedTest
    @CsvSource({
            "--port, 65536, Port must be between",
            "--ttl, 0, TTL must be between",
            "--ttl, abc, --ttl",
            "--redis-host, localhost:6380, Redis host must be a hostname or IP address",
            "--redis-port, 65536, Redis port must be between",
            "--bind, '', Bind address is required",
            "--bind, 127.0.0.1:8080, Bind address must be a hostname or IP address"

    })
    void reportsInvalidOptions(String option, String value, String expectedError) {
        StringWriter errors = new StringWriter();
        CommandLine cli = new CommandLine(new ProxyCommand())
                .setErr(new PrintWriter(errors));

        assertEquals(2, cli.execute("--origin", ORIGIN_URL, option, value));
        assertTrue(errors.toString().contains(expectedError), errors::toString);

    }

    @ParameterizedTest
    @CsvSource({
            "--origin, https://example.com",
            "--port, 3000",
            "--bind, 127.0.0.1",
            "--ttl, 60"
    })
    void rejectsServerOnlyOptionsInClearMode(String option, String value) {
        StringWriter errors = new StringWriter();
        CommandLine cli = new CommandLine(new ProxyCommand())
                .setErr(new PrintWriter(errors));

        assertEquals(2, cli.execute("--clear-cache", option, value));
        assertTrue(errors.toString().contains("--clear-cache cannot be used with " + option),
                errors::toString);
    }

    @ParameterizedTest
    @CsvSource({"1, 1", "65535, 86400"})
    void acceptsNumericBoundaries(int port, int ttlSeconds) {
        ProxyCommand command = new ProxyCommand();
        new CommandLine(command).parseArgs(
                "--origin", ORIGIN_URL,
                "--port", Integer.toString(port),
                "--ttl", Integer.toString(ttlSeconds),
                "--redis-port", Integer.toString(port));

        ProxyConfig config = command.toConfig();

        assertEquals(port, config.port());
        assertEquals(ttlSeconds, config.ttlSeconds());
        assertEquals(port, config.redisEndpoint().port());
    }
}
