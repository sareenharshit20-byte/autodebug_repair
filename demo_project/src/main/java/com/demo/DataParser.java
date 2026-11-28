package com.demo;

/**
 * Parses numeric data safely.
 */
public class DataParser {

    /**
     * Parses an integer from string input.
     *
     * <p>Defect: Silently swallows NumberFormatException in an empty catch block.
     */
    public int parseSafe(String input) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            // Empty catch block - silently swallowed!
        }
        return -1;
    }
}

