
package com.networkscanner.scanner;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ServiceDetectorJUnitTest {

    @Test
    void shouldDetectFtpPorts() {

        assertEquals("FTP", ServiceDetector.getServiceName(20));
        assertEquals("FTP", ServiceDetector.getServiceName(21));
    }

    @Test
    void shouldDetectSshAndTelnet() {

        assertEquals("SSH", ServiceDetector.getServiceName(22));
        assertEquals("Telnet", ServiceDetector.getServiceName(23));
    }

    @Test
    void shouldDetectMailServices() {

        assertEquals("SMTP", ServiceDetector.getServiceName(25));
        assertEquals("POP3", ServiceDetector.getServiceName(110));
        assertEquals("IMAP", ServiceDetector.getServiceName(143));
    }

    @Test
    void shouldDetectDnsAndWebServices() {

        assertEquals("DNS", ServiceDetector.getServiceName(53));
        assertEquals("HTTP", ServiceDetector.getServiceName(80));
        assertEquals("HTTPS", ServiceDetector.getServiceName(443));
        assertEquals("HTTP Alternate", ServiceDetector.getServiceName(8080));
    }

    @Test
    void shouldDetectDatabaseServices() {

        assertEquals("MySQL", ServiceDetector.getServiceName(3306));
        assertEquals("PostgreSQL", ServiceDetector.getServiceName(5432));
    }

    @Test
    void shouldDetectRemoteDesktopService() {

        assertEquals("RDP", ServiceDetector.getServiceName(3389));
    }

    @Test
    void shouldReturnUnknownForUnmappedPorts() {

        assertEquals("Unknown", ServiceDetector.getServiceName(9999));
        assertEquals("Unknown", ServiceDetector.getServiceName(12345));
    }
}

