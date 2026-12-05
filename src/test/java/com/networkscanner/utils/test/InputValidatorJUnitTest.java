
package com.networkscanner.utils.test;

import com.networkscanner.utils.InputValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InputValidatorJUnitTest {

    @Test
    void shouldAcceptValidIPv4Address() {
        assertTrue(InputValidator.isValidIPv4("192.168.1.1"));
    }

    @Test
    void shouldRejectInvalidIPv4Address() {
        assertFalse(InputValidator.isValidIPv4("300.168.1.1"));
        assertFalse(InputValidator.isValidIPv4("192.168.1"));
        assertFalse(InputValidator.isValidIPv4("invalid"));
    }

    @Test
    void shouldAcceptValidPortNumbers() {
        assertTrue(InputValidator.isValidPort(80));
        assertTrue(InputValidator.isValidPort(443));
        assertTrue(InputValidator.isValidPort(65535));
    }

    @Test
    void shouldRejectInvalidPortNumbers() {
        assertFalse(InputValidator.isValidPort(0));
        assertFalse(InputValidator.isValidPort(65536));
        assertFalse(InputValidator.isValidPort(-1));
    }

    @Test
    void shouldAcceptValidTimeout() {
        assertTrue(InputValidator.isValidTimeout(1000));
        assertTrue(InputValidator.isValidTimeout(120000));
    }

    @Test
    void shouldRejectInvalidTimeout() {
        assertFalse(InputValidator.isValidTimeout(0));
        assertFalse(InputValidator.isValidTimeout(120001));
        assertFalse(InputValidator.isValidTimeout(-100));
    }

    @Test
    void shouldAcceptValidThreadCount() {
        assertTrue(InputValidator.isValidThreadCount(1));
        assertTrue(InputValidator.isValidThreadCount(8));
        assertTrue(InputValidator.isValidThreadCount(256));
    }

    @Test
    void shouldRejectInvalidThreadCount() {
        assertFalse(InputValidator.isValidThreadCount(0));
        assertFalse(InputValidator.isValidThreadCount(257));
        assertFalse(InputValidator.isValidThreadCount(-1));
    }
}
