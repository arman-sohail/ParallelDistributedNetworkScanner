
package com.networkscanner.scanner;

import com.networkscanner.utils.InputValidator;

import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

public class NetworkDiscovery {

    private static final int MAX_HOSTS = 256;

    public static List<String> generateHostAddresses(String cidr) {

        if (cidr == null || !cidr.contains("/")) {
            throw new IllegalArgumentException(
                    "Invalid CIDR format. Example: 192.168.1.0/24");
        }

        String[] parts = cidr.split("/", -1);

        if (parts.length != 2 ||
                !InputValidator.isValidIPv4(parts[0]) ||
                !parts[1].matches("\\d{1,2}")) {

            throw new IllegalArgumentException("Invalid network address.");
        }

        int prefix = Integer.parseInt(parts[1]);

        if (prefix < 1 || prefix > 32) {
            throw new IllegalArgumentException(
                    "CIDR prefix must be between 1 and 32.");
        }

        long ip = ipToLong(parts[0]);

        long mask = (0xFFFFFFFFL << (32 - prefix)) & 0xFFFFFFFFL;

        long network = ip & mask;
        long broadcast = network | (~mask & 0xFFFFFFFFL);

        long start = network;
        long end = broadcast;

        if (prefix <= 30) {
            start++;
            end--;
        }

        long totalHosts = end - start + 1;

        if (totalHosts > MAX_HOSTS) {
            throw new IllegalArgumentException(
                    "Network range is too large. Maximum 256 addresses allowed.");
        }

        List<String> addresses = new ArrayList<>();

        for (long current = start; current <= end; current++) {
            addresses.add(longToIp(current));
        }

        return addresses;
    }

    public static List<String> discoverHosts(
            String cidr, int timeoutMillis) throws IOException {

        if (timeoutMillis < 1 || timeoutMillis > 120000) {
            throw new IllegalArgumentException("Invalid timeout value.");
        }

        List<String> addresses = generateHostAddresses(cidr);
        List<String> discoveredHosts = new ArrayList<>();

        for (String address : addresses) {

            InetAddress inetAddress = InetAddress.getByName(address);

            if (inetAddress.isReachable(timeoutMillis)) {
                discoveredHosts.add(address);
            }
        }

        return discoveredHosts;
    }

    private static long ipToLong(String ipAddress) {

        String[] parts = ipAddress.split("\\.");

        long result = 0;

        for (String part : parts) {
            result = (result << 8) | Integer.parseInt(part);
        }

        return result;
    }

    private static String longToIp(long ip) {

        return ((ip >> 24) & 255) + "." +
                ((ip >> 16) & 255) + "." +
                ((ip >> 8) & 255) + "." +
                (ip & 255);
    }
}
