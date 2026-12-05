
package com.networkscanner.scanner;

import java.io.IOException;
import java.util.List;

public class NetworkDiscoveryTest {

    public static void main(String[] args) {

        System.out.println("========== NETWORK DISCOVERY TEST ==========");

        try {

            System.out.println("\nTest 1: Generate /30 network addresses");

            List<String> addresses =
                    NetworkDiscovery.generateHostAddresses("192.168.1.0/30");

            for (String address : addresses) {
                System.out.println(address);
            }

            System.out.println("Total hosts: " + addresses.size());

            System.out.println("\nTest 2: Generate /24 network addresses");

            List<String> network =
                    NetworkDiscovery.generateHostAddresses("192.168.1.0/24");

            System.out.println("Total usable hosts: " + network.size());

            System.out.println("\nTest 3: Invalid CIDR");

            try {
                NetworkDiscovery.generateHostAddresses("192.168.1.0/40");
                System.out.println("Test failed.");
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid CIDR rejected successfully.");
            }

            System.out.println("\nTest 4: Localhost discovery");

            List<String> discovered =
                    NetworkDiscovery.discoverHosts("127.0.0.1/32", 1000);

            System.out.println("Discovered hosts: " + discovered);

        } catch (IllegalArgumentException | IOException e) {

            System.out.println("Test error: " + e.getMessage());
        }

        System.out.println("\n============================================");
    }
}
