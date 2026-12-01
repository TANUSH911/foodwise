package com.foodwise.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Password hashing, without Spring or a database. */
class AuthServiceTest {

    @Test
    void hashesAreSaltedAndOnlyMatchTheExactPassword() {
        String first = AuthService.hash("kitchen-42");
        String second = AuthService.hash("kitchen-42");
        assertNotEquals(first, second, "a random salt makes every hash different");
        assertTrue(first.startsWith("pbkdf2-sha256$120000$"));
        assertTrue(AuthService.matches("kitchen-42", first));
        assertTrue(AuthService.matches("kitchen-42", second));
        assertFalse(AuthService.matches("Kitchen-42", first));
        assertFalse(AuthService.matches("kitchen-42", "not-a-hash"));
    }
}
