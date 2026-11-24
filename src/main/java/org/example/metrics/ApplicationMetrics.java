package org.example.metrics;
import io.micrometer.core.instrument.Counter;

import io.micrometer.prometheusmetrics.PrometheusConfig;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;

public final class ApplicationMetrics {

    private static final PrometheusMeterRegistry REGISTRY =
            new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);

    private static final Counter OPERATIONS =
            Counter.builder("application.operations")
                    .register(REGISTRY);

    private static final Counter SUCCESS =
            Counter.builder("application.operations.success")
                    .register(REGISTRY);

    private static final Counter ERRORS =
            Counter.builder("application.operations.error")
                    .register(REGISTRY);

    private ApplicationMetrics() {
    }

    public static PrometheusMeterRegistry getRegistry() {
        return REGISTRY;
    }

    public static void recordPurchaseSuccess() {
        OPERATIONS.increment();
        SUCCESS.increment();
        TICKETS_SOLD.increment();
    }

    public static void recordPurchaseError() {
        OPERATIONS.increment();
        ERRORS.increment();
    }

    private static final Counter TICKETS_SOLD =
            Counter.builder("tickets.sold")
                    .description("Number of sold tickets")
                    .register(REGISTRY);
}