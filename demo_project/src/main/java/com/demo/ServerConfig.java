package com.demo;

/**
 * Server configuration constants and settings.
 */
public class ServerConfig {

    /**
     * Returns session timeout in seconds.
     *
     * <p>Defect: Uses unextracted magic number literal (86400).
     */
    public int getSessionTimeoutSeconds() {
        return 86400;
    }
}

