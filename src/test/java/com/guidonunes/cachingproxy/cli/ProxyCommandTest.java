package com.guidonunes.cachingproxy.cli;

import com.guidonunes.cachingproxy.config.Origin;
import com.guidonunes.cachingproxy.config.ProxyConfig;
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
        new CommandLine(command).parseArgs("--origin",  ORIGIN_URL);

        assertEquals(new ProxyConfig(3000, 60, ORIGIN), command.toConfig());
    }

    @Test
    void usesExplicitPortAndTtl() {
        ProxyCommand command = new ProxyCommand();
        new CommandLine(command).parseArgs("--port", "8080","--ttl","120", "--origin", ORIGIN_URL);

        assertEquals(new ProxyConfig(8080, 120, ORIGIN), command.toConfig());
    }

    @ParameterizedTest
    @CsvSource({
            "--port, 65536, Port must be between",
            "--ttl, 0, TTL must be between",
            "--ttl, abc, --ttl"
    })
    void reportsInvalidOptions(String option, String value, String expectedError) {
        StringWriter errors = new StringWriter();
        CommandLine cli = new CommandLine(new ProxyCommand())
                .setErr(new PrintWriter(errors));

        assertEquals(2, cli.execute("--origin", ORIGIN_URL, option, value));
        assertTrue(errors.toString().contains(expectedError), errors::toString);

    }
}
