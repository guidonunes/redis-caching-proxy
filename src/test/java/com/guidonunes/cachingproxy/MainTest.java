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
    void runsWithoutArguments() {
        assertEquals(0, Main.commandLine().execute());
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
}