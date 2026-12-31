package com.guidonunes.cachingproxy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {
    @Test
    void parsesValidOrigin() {
        var parsed = Main.commandLine().parseArgs("--origin", "https://example.com");

        assertEquals("https://example.com", parsed.matchedOptionValue("--origin", ""));
    }


    @Test
    void rejectsMissingOrigin() {
        StringWriter errors = new StringWriter();
        var cli = Main.commandLine().setErr(new PrintWriter(errors));

        assertEquals(2, cli.execute());
        assertTrue(errors.toString().contains("Origin URL is required"), errors::toString);
    }

    @Test
    void rejectsOriginWithPath() {
        StringWriter errors = new StringWriter();
        var cli = Main.commandLine().setErr(new PrintWriter(errors));

        assertEquals(2, cli.execute("--origin", "https://example.com/products"));
        assertTrue(errors.toString().contains("Origin path must be empty or /"), errors::toString);
    }

    @ParameterizedTest
    @CsvSource({
            "--help, Usage: caching-proxy",
            "--version, caching-proxy 0.1.0-SNAPSHOT"
    })
    void printsRequestedInformation(String flag, String expectedText) {
        StringWriter output = new StringWriter();
        var cli = Main.commandLine().setOut(new PrintWriter(output));

        assertEquals(0, cli.execute(flag));
        assertTrue(output.toString().contains(expectedText), output::toString);
    }

    @ParameterizedTest
    @CsvSource({
            "--help, Usage: caching-proxy",
            "--version, caching-proxy 0.1.0-SNAPSHOT"
    })
    void printsRequestedInformationBeforeDispatch(String flag, String expectedText) {
        StringWriter output = new StringWriter();
        StringWriter errors = new StringWriter();
        var cli = Main.commandLine()
                .setOut(new PrintWriter(output))
                .setErr(new PrintWriter(errors));

        assertEquals(0, cli.execute("--clear-cache", "--port", "3000", flag));
        assertTrue(output.toString().contains(expectedText), output::toString);
        assertEquals("", errors.toString());
    }

}