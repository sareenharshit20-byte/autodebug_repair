package com.autodebug.net;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Objects;

/**
 * Section C Part 2: Demonstrates {@link InetAddress} IP resolution and host diagnostics.
 */
public class NetworkUtils {

    /**
     * Resolves an IP address from a hostname using {@link InetAddress#getByName(String)}.
     */
    public static InetAddress resolveHost(String host) throws UnknownHostException {
        Objects.requireNonNull(host, "host cannot be null");
        return InetAddress.getByName(host);
    }

    /**
     * Obtains the local machine's host address via {@link InetAddress#getLocalHost()}.
     */
    public static String getLocalHostAddress() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            return "127.0.0.1";
        }
    }

    /**
     * Obtains the local machine's host name.
     */
    public static String getLocalHostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return "localhost";
        }
    }

    /**
     * Checks if a host is reachable within a given timeout using {@link InetAddress#isReachable(int)}.
     */
    public static boolean isHostReachable(String host, int timeoutMs) {
        try {
            InetAddress address = InetAddress.getByName(host);
            return address.isReachable(timeoutMs);
        } catch (IOException e) {
            return false;
        }
    }
}

