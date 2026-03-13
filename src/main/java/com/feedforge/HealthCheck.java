package com.feedforge;

import java.net.HttpURLConnection;
import java.net.URI;

/**
 * Simple health check utility for Docker HEALTHCHECK.
 * Performs an HTTP GET to localhost:8080/health and exits with
 * code 0 on success or code 1 on failure.
 */
public class HealthCheck {
    public static void main(String[] args) {
        try {
            URI uri = URI.create("http://localhost:8080/health");
            HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(3000);
            int responseCode = conn.getResponseCode();
            conn.disconnect();
            if (responseCode == 200) {
                System.exit(0);
            } else {
                System.exit(1);
            }
        } catch (Exception e) {
            System.exit(1);
        }
    }
}
