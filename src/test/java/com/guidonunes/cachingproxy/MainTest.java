package com.guidonunes.cachingproxy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class MainTest {

    @Test
    void startsWithoutThrowing() {
        assertDoesNotThrow(() -> Main.main(new String[0]));
    }
}