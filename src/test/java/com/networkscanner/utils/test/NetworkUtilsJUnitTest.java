
package com.networkscanner.utils.test;

import com.networkscanner.utils.NetworkUtils;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;

import static org.junit.jupiter.api.Assertions.*;

class NetworkUtilsJUnitTest {

    @Test
    void shouldResolveLocalhost() throws Exception {

        InetAddress address = NetworkUtils.resolveHost("127.0.0.1");

        assertEquals("127.0.0.1", address.getHostAddress());
    }

    @Test
    void shouldResolveHostWithWhitespace() throws Exception {

        InetAddress address = NetworkUtils.resolveHost("  127.0.0.1  ");

        assertEquals("127.0.0.1", address.getHostAddress());
    }

    @Test
    void shouldRejectNullHost() {

        assertThrows(
                IllegalArgumentException.class,
                () -> NetworkUtils.resolveHost(null)
        );
    }

    @Test
    void shouldRejectEmptyHost() {

        assertThrows(
                IllegalArgumentException.class,
                () -> NetworkUtils.resolveHost("")
        );
    }

    @Test
    void shouldRejectWhitespaceHost() {

        assertThrows(
                IllegalArgumentException.class,
                () -> NetworkUtils.resolveHost("   ")
        );
    }

    @Test
    void shouldRejectUnknownHost() {

        assertThrows(
                java.net.UnknownHostException.class,
                () -> NetworkUtils.resolveHost("invalid-host-name.invalid")
        );
    }

    @Test
    void shouldReturnLocalIpAddress() throws Exception {

        String address = NetworkUtils.getLocalIPAddress();

        assertNotNull(address);
        assertFalse(address.isBlank());
        assertTrue(address.contains("."));
    }
}
