
package com.networkscanner.scanner;

import com.networkscanner.utils.InputValidator;

public class ValidationTest {

    public static void main(String[] args) {

        System.out.println("========== INPUT VALIDATION TESTS ==========");

        System.out.println("192.168.1.1: "
                + InputValidator.isValidIPv4("192.168.1.1"));

        System.out.println("256.1.1.1: "
                + InputValidator.isValidIPv4("256.1.1.1"));

        System.out.println("Port 80: "
                + InputValidator.isValidPort(80));

        System.out.println("Port 70000: "
                + InputValidator.isValidPort(70000));

        System.out.println("Timeout 1000: "
                + InputValidator.isValidTimeout(1000));

        System.out.println("Timeout 0: "
                + InputValidator.isValidTimeout(0));

        System.out.println("Threads 4: "
                + InputValidator.isValidThreadCount(4));

        System.out.println("Threads 0: "
                + InputValidator.isValidThreadCount(0));

        System.out.println("============================================");
    }
}
