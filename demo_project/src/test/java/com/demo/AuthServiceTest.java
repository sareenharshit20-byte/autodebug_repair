package com.demo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceTest {

    private final AuthService auth = new AuthService();

    @Test
    @DisplayName("isAdmin should return true for dynamically created string 'ADMIN'")
    void testIsAdmin() {
        // Uses new String to ensure separate object reference (fails under ==, passes under .equals())
        String dynamicRole = new String(new char[]{'A', 'D', 'M', 'I', 'N'});
        assertTrue(auth.isAdmin(dynamicRole), "Admin role must be recognized regardless of string reference identity");
    }

    @Test
    @DisplayName("isAdmin should return false for standard USER role")
    void testIsNotAdmin() {
        assertFalse(auth.isAdmin("USER"));
    }
}

