
package com.networkscanner.utils;

public class InputValidator {

    public static boolean isValidIPv4(String ipAddress) {

        if (ipAddress == null || ipAddress.isEmpty()) {
            return false;
        }

        String[] parts = ipAddress.split("\\.", -1);

        if (parts.length != 4) {
            return false;
        }

        for (String part : parts) {

            if (part.isEmpty() || !part.matches("\\d{1,3}")) {
                return false;
            }

            int number = Integer.parseInt(part);

            if (number < 0 || number > 255) {
                return false;
            }
        }

        return true;
    }

    public static boolean isValidPort(int port) {
        return port >= 1 && port <= 65535;
    }

    public static boolean isValidTimeout(int timeoutMillis) {
        return timeoutMillis >= 1 && timeoutMillis <= 120000;
    }

    public static boolean isValidThreadCount(int threadCount) {
        return threadCount >= 1 && threadCount <= 256;
    }
}

