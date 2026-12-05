
package com.networkscanner.scanner;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NetworkDiscoveryJUnitTest {

    @Test
    void shouldGenerateTwoUsableAddressesFor30Network() {

        List<String> addresses =
                NetworkDiscovery.generateHostAddresses("192.168.1.0/30");

        assertEquals(2, addresses.size());
        assertEquals("192.168.1.1", addresses.get(0));
        assertEquals("192.168.1.2", addresses.get(1));
    }

    @Test
    void shouldGenerate254UsableAddressesFor24Network() {

        List<String> addresses =
                NetworkDiscovery.generateHostAddresses("192.168.1.0/24");

        assertEquals(254, addresses.size());
        assertEquals("192.168.1.1", addresses.get(0));
        assertEquals("192.168.1.254", addresses.get(253));
    }

    @Test
    void shouldRejectNullCidr() {

        assertThrows(
                IllegalArgumentException.class,
                () -> NetworkDiscovery.generateHostAddresses(null)
        );
    }

    @Test
    void shouldRejectInvalidCidrFormat() {

        assertThrows(
                IllegalArgumentException.class,
                () -> NetworkDiscovery.generateHostAddresses("192.168.1.0")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> NetworkDiscovery.generateHostAddresses("192.168.1.0/24/10")
        );
    }

    @Test
    void shouldRejectInvalidIpAddress() {

        assertThrows(
                IllegalArgumentException.class,
                () -> NetworkDiscovery.generateHostAddresses("300.168.1.0/24")
        );
    }

    @Test
    void shouldRejectInvalidPrefix() {

        assertThrows(
                IllegalArgumentException.class,
                () -> NetworkDiscovery.generateHostAddresses("192.168.1.0/40")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> NetworkDiscovery.generateHostAddresses("192.168.1.0/0")
        );
    }

    @Test
    void shouldRejectNetworkLargerThan256Addresses() {

        assertThrows(
                IllegalArgumentException.class,
                () -> NetworkDiscovery.generateHostAddresses("192.168.0.0/16")
        );
    }

    @Test
    void shouldGenerateSingleAddressFor32Prefix() {

        List<String> addresses =
                NetworkDiscovery.generateHostAddresses("127.0.0.1/32");

        assertEquals(1, addresses.size());
        assertEquals("127.0.0.1", addresses.get(0));
    }

    @Test
    void shouldRejectInvalidDiscoveryTimeout() {

        assertThrows(
                IllegalArgumentException.class,
                () -> NetworkDiscovery.discoverHosts("127.0.0.1/32", 0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> NetworkDiscovery.discoverHosts("127.0.0.1/32", 120001)
        );
    }

    @Test
    void shouldDiscoverLocalhost() throws IOException {

        List<String> discovered =
                NetworkDiscovery.discoverHosts("127.0.0.1/32", 1000);

        assertTrue(discovered.contains("127.0.0.1"));
    }
}

