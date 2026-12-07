package org.example.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class ApplicationConfig {

    private final String environment;
    private final int availableTickets;
    private final int maxTicketsPerOrder;

    public ApplicationConfig(String path) {
        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(Path.of(path))) {
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalArgumentException(
                    "Cannot load configuration: " + path, e);
        }

        environment = requireProperty(properties, "app.environment");

        if (!environment.equals("dev") && !environment.equals("test")) {
            throw new IllegalArgumentException("Invalid environment: " + environment);
        }

        availableTickets = readPositiveInt(properties, "tickets.available");
        maxTicketsPerOrder = readPositiveInt(properties, "order.max.tickets");
    }

    private String requireProperty(Properties properties, String key) {
        String value = properties.getProperty(key);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing property: " + key);
        }

        return value.trim();
    }

    private int readPositiveInt(Properties properties, String key) {
        int value;

        try {
            value = Integer.parseInt(requireProperty(properties, key));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number: " + key, e);
        }

        if (value <= 0) {
            throw new IllegalArgumentException(key + " must be positive");
        }

        return value;
    }

    public String getEnvironment() {
        return environment;
    }

    public int getAvailableTickets() {
        return availableTickets;
    }

    public int getMaxTicketsPerOrder() {
        return maxTicketsPerOrder;
    }
}