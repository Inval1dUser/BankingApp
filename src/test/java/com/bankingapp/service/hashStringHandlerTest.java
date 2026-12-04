package com.bankingapp.service;

import com.password4j.Hash;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class hashStringHandlerTest {
    HashStringHandler handler = new HashStringHandler();

    @Test
    @Order(3)
    void hashString() {
        /**
         * make a string (str)
         * String convertedString = handler.convertToArgon2(string);
         * $argon2<variant>$v=<version>$m=<memory>,t=<iterations>,p=<parallelism>$<salt>$<hash>
         * check the resulting string against the above format
         *
         */
        String string = "thisisateststring";
        String convertedString = handler.convertToArgon2(string);

        // Argon2 strings have no base64 padding, so salt and hash are [A-Za-z0-9+/]
        String format = "\\$argon2(id|i|d)\\$v=\\d+\\$m=\\d+,t=\\d+,p=\\d+\\$[A-Za-z0-9+/]+\\$[A-Za-z0-9+/]+";

        assertAll(
                () -> assertNotNull(convertedString),
                () -> assertNotEquals(string, convertedString),
                () -> assertTrue(convertedString.matches(format), "unexpected format: " + convertedString),
                () -> assertFalse(convertedString.contains(string)),
                // the same input is hashed with a new random salt each time
                () -> assertNotEquals(convertedString, handler.convertToArgon2(string)),
                // and both hashes still verify
                () -> assertTrue(handler.checkHash(string, convertedString)),
                () -> assertFalse(handler.checkHash("anotherString", convertedString))
        );
    }

    @Test
    void hashSsn() {
        String ssn = "111-22-3333";
        String hashed = handler.hashSsn(ssn);

        assertAll(
                // 64 hex characters, and nothing of the SSN is visible
                () -> assertTrue(hashed.matches("[0-9a-f]{64}"), "unexpected format: " + hashed),
                () -> assertFalse(hashed.contains("111")),
                // same SSN always gives the same hash, which is what makes UNIQUE work
                () -> assertEquals(hashed, handler.hashSsn(ssn)),
                () -> assertEquals(hashed, handler.hashSsn("111223333")),
                // a different SSN gives a different hash
                () -> assertNotEquals(hashed, handler.hashSsn("111-22-3334"))
        );
    }

    @Test
    void checkSsn() {
        String hashed = handler.hashSsn("111-22-3333");

        assertAll(
                () -> assertTrue(handler.checkSsn("111-22-3333", hashed)),
                () -> assertTrue(handler.checkSsn("111223333", hashed)),
                () -> assertFalse(handler.checkSsn("111-22-3334", hashed)),
                () -> assertFalse(handler.checkSsn(null, hashed)),
                () -> assertFalse(handler.checkSsn("111-22-3333", null)),
                () -> assertThrows(IllegalArgumentException.class, () -> handler.hashSsn(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> handler.hashSsn(" "))
        );
    }

    @Test
    @Order(1)
    void hashStringReturnsHash() {
        Hash hash = handler.hashString("thisisateststring");

        assertNotNull(hash);
        assertEquals(hash.getResult(), handler.getHashAsString(hash));
    }

    @Test
    @Order(2)
    void checkConversionMethods() {
        String string = "thisisateststring";
        String convertedString = handler.convertToArgon2(string);

        Hash rebuilt = handler.getStringAsHash(convertedString);

        assertAll(
                () -> assertEquals(convertedString, rebuilt.getResult()),
                () -> assertEquals(convertedString, handler.getHashAsString(rebuilt))
        );
    }
}
