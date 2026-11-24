package org.example.metrics;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class MetricsServer {

    public static void start() throws IOException {
        HttpServer server = HttpServer.create(
                new InetSocketAddress("localhost", 9091), 0);

        server.createContext("/metrics", exchange -> {
            String metrics = ApplicationMetrics.getRegistry().scrape();
            byte[] response = metrics.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type", "text/plain; version=0.0.4; charset=UTF-8");

            exchange.sendResponseHeaders(200, response.length);

            try (OutputStream output = exchange.getResponseBody()) {
                output.write(response);
            }
        });

        server.start();
        System.out.println("Metrics: http://localhost:9091/metrics");
    }
}