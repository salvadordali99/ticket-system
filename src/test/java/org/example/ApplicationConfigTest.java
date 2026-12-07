package org.example;

import org.example.config.ApplicationConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationConfigTest {

    @TempDir
    Path tempDir;

    private ApplicationConfig loadConfig(String content) throws IOException {
        Path file = tempDir.resolve("config.properties");
        Files.writeString(file, content);
        return new ApplicationConfig(file.toString());
    }

    @Test
    void shouldLoadDevAndTestConfigurations() {
        ApplicationConfig dev = new ApplicationConfig("config/dev.properties");
        ApplicationConfig test = new ApplicationConfig("config/test.properties");

        assertEquals("dev", dev.getEnvironment());
        assertEquals(5, dev.getAvailableTickets());
        assertEquals(2, dev.getMaxTicketsPerOrder());

        assertEquals("test", test.getEnvironment());
        assertEquals(10, test.getAvailableTickets());
        assertEquals(4, test.getMaxTicketsPerOrder());
    }

    @Test
    void shouldRejectNegativeTickets() {
        assertThrows(IllegalArgumentException.class, () -> loadConfig("""
                app.environment=dev
                tickets.available=-5
                order.max.tickets=2
                """));
    }

    @Test
    void shouldRejectZeroOrderLimit() {
        assertThrows(IllegalArgumentException.class, () -> loadConfig("""
                app.environment=dev
                tickets.available=5
                order.max.tickets=0
                """));
    }

    @Test
    void shouldRejectInvalidNumber() {
        assertThrows(IllegalArgumentException.class, () -> loadConfig("""
                app.environment=dev
                tickets.available=abc
                order.max.tickets=2
                """));
    }

    @Test
    void shouldRejectMissingProperty() {
        assertThrows(IllegalArgumentException.class, () -> loadConfig("""
                app.environment=dev
                tickets.available=5
                """));
    }

    @Test
    void shouldRejectInvalidEnvironment() {
        assertThrows(IllegalArgumentException.class, () -> loadConfig("""
                app.environment=unknown
                tickets.available=5
                order.max.tickets=2
                """));
    }

    @Test
    void shouldRejectMissingFile() {
        assertThrows(IllegalArgumentException.class,
                () -> new ApplicationConfig(
                        tempDir.resolve("missing.properties").toString()));
    }
}