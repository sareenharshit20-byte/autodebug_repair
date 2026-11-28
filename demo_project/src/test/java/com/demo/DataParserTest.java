package com.demo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DataParserTest {

    private final DataParser parser = new DataParser();

    @Test
    @DisplayName("parseSafe correctly converts valid integer string")
    void testValidNumber() {
        assertEquals(42, parser.parseSafe("42"));
    }

    @Test
    @DisplayName("parseSafe returns -1 for unparseable input without throwing")
    void testInvalidNumber() {
        assertEquals(-1, parser.parseSafe("invalid-input"));
    }
}

