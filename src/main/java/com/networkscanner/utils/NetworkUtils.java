
package com.networkscanner.utils;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class NetworkUtils {

    public static InetAddress resolveHost(String host)
            throws UnknownHostException {

        if (host == null || host.trim().isEmpty()) {
            throw new IllegalArgumentException("Host cannot be empty.");
        }

        return InetAddress.getByName(host.trim());
    }

    public static String getLocalIPAddress()
            throws UnknownHostException {

        return InetAddress.getLocalHost().getHostAddress();
    }
}
