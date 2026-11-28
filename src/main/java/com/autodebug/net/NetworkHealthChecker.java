package com.autodebug.net;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Section C Part 2: Demonstrates {@link URL} and {@link HttpURLConnection}
 * for network health probing, HTTP status codes, headers, and timeouts.
 */
public class NetworkHealthChecker {

    public record HealthResult(
            boolean reachable,
            int statusCode,
            String responseMessage,
            String contentType,
            long latencyMs
    ) {}

    /**
     * Probes an HTTP endpoint using standard {@link HttpURLConnection}.
     *
     * @param urlString endpoint URL string
     * @param timeoutMs connection and read timeout in milliseconds
     * @return health result with status code and latency
     */
    public static HealthResult checkEndpoint(String urlString, int timeoutMs) {
        Objects.requireNonNull(urlString, "urlString cannot be null");
        long start = System.currentTimeMillis();
        try {
            URL url = URI.create(urlString).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(timeoutMs);
            conn.setReadTimeout(timeoutMs);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("User-Agent", "AutoDebug-HealthChecker/1.0");

            int code = conn.getResponseCode();
            String msg = conn.getResponseMessage();
            String type = conn.getContentType();
            long latency = System.currentTimeMillis() - start;

            conn.disconnect();
            return new HealthResult(true, code, msg, type, latency);
        } catch (IOException e) {
            long latency = System.currentTimeMillis() - start;
            return new HealthResult(false, -1, e.getMessage(), null, latency);
        }
    }

    /**
     * Reads the response body as text from a given HTTP URL.
     */
    public static String fetchText(String urlString, int timeoutMs) throws IOException {
        URL url = URI.create(urlString).toURL();
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(timeoutMs);
        conn.setReadTimeout(timeoutMs);

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString().trim();
        } finally {
            conn.disconnect();
        }
    }
}

